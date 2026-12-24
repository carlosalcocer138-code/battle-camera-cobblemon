package dev.cbc;

import dev.cbc.BattleCameraStateMachine.State;
import dev.cbc.CameraMath.Pose;
import dev.cbc.CameraMath.V;
import dev.cbc.compat.CobblemonAdapter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class CameraController {
    public static final CameraController INSTANCE = new CameraController();

    private final BattleCameraStateMachine machine = new BattleCameraStateMachine();
    private boolean enabled = true;
    private boolean orbitRequested;
    private float orbitYaw, orbitPitch;
    private boolean orbitReady;
    private double orbitRadius;
    private V pan = new V(0, 0, 0);
    private long lastNanos;
    private State lastState = State.IDLE;
    private Pose lastPose, fromPose;
    private double blend;
    private boolean overriding;

    public State state() { return machine.state(); }
    public boolean blocksToggleKey() { return enabled && machine.inIntro(); }
    /** true solo si la órbita está realmente en pantalla; así no se bloquea el input a ciegas. */
    public boolean orbiting() { return overriding && machine.state() == State.FREE_ROAM_R; }
    public boolean overriding() { return overriding; }

    public void toggleEnabled() { enabled = !enabled; }

    public void requestOrbit() {
        if (ModConfig.get().orbitOnCobblemonKey) orbitRequested = true;
    }

    public void rotate(double dx, double dy) {
        orbitYaw += (float) (dx * 0.15);
        orbitPitch = (float) Math.clamp(orbitPitch + dy * 0.15, -10, 80);
    }

    public void zoom(double scroll) {
        ModConfig cfg = ModConfig.get();
        orbitRadius = Math.clamp(orbitRadius - scroll * 0.8, cfg.orbitMinRadius, cfg.orbitMaxRadius);
    }

    /** Se llama una vez por frame desde CameraMixin. null = cámara vanilla. */
    public Pose frame(float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        ModConfig cfg = ModConfig.get();

        long now = System.nanoTime();
        double dt = mc.isPaused() || lastNanos == 0 ? 0 : Math.min((now - lastNanos) / 1e9, 0.1);
        lastNanos = now;

        var snap = enabled ? CobblemonAdapter.read() : null;
        if (snap == null || !snap.minimised()) orbitRequested = false;

        boolean menuOpen = mc.screen != null && !(mc.screen instanceof ChatScreen)
                && !mc.screen.getClass().getName().endsWith(".BattleGUI");

        State state = machine.update(new BattleCameraStateMachine.Input(
                snap == null ? null : snap.battleId(),
                snap != null && (snap.wild() ? cfg.cutInWildBattles : cfg.cutInTrainerBattles),
                snap != null && snap.enemy() != null,
                snap != null && snap.minimised(),
                orbitRequested,
                menuOpen,
                CobblemonAdapter.holdingPokeBall(),
                cfg.introSeconds), dt);

        if (state != State.FREE_ROAM_R) orbitReady = false;

        Pose target = snap == null ? null : target(state, snap, partialTick, dt);

        if (state != lastState) {
            fromPose = lastPose;
            blend = 0;
            lastState = state;
        }
        overriding = target != null;
        if (target == null) {
            lastPose = null;
            return null;
        }
        if (fromPose != null && cfg.transitionSeconds > 0 && blend < 1) {
            blend = Math.min(1, blend + dt / cfg.transitionSeconds);
            target = CameraMath.lerp(fromPose, target, blend);
        }
        lastPose = target;
        return target;
    }

    private Pose target(State state, CobblemonAdapter.Snapshot snap, float pt, double dt) {
        ModConfig cfg = ModConfig.get();
        var enemy = snap.enemy();
        var ally = snap.ally();

        if (state == State.INTRO_ENEMY_SHOT && enemy != null) {
            V look = center(enemy, pt);
            V other = ally != null ? center(ally, pt) : center(Minecraft.getInstance().player, pt);
            double size = size(enemy);
            V pos = CameraMath.frontPosition(look, other, cfg.introDistance * size,
                    cfg.introHeight * size, cfg.introSideAngleDegrees);
            return CameraMath.lookAt(collide(look, pos, enemy), look);
        }

        if (ally == null || enemy == null) return null;
        V a = center(ally, pt);
        V e = center(enemy, pt);

        if (state == State.BATTLE_BEHIND_PLAYER_MON) {
            double size = size(ally);
            V pos = CameraMath.behindPosition(a, e, cfg.behindDistance * size,
                    cfg.behindHeight * size, cfg.shoulderOffset * size);
            V look = a.add(e.sub(a).mul(0.65));
            return CameraMath.lookAt(collide(a, pos, ally), look);
        }

        if (state == State.FREE_ROAM_R) {
            V mid = a.add(e).mul(0.5);
            if (!orbitReady) {
                orbitReady = true;
                // Arranca mirando desde detrás del aliado
                orbitYaw = CameraMath.lookAt(a, e).yaw();
                orbitPitch = 20;
                orbitRadius = Math.clamp(e.sub(a).length(), 4, cfg.orbitMaxRadius);
                pan = new V(0, 0, 0);
            }
            pan(dt, cfg);
            V pivot = mid.add(pan);
            V pos = collide(pivot, CameraMath.orbitPosition(pivot, orbitYaw, orbitPitch, orbitRadius), ally);
            return new Pose(pos, orbitYaw, orbitPitch);
        }
        return null;
    }

    private void pan(double dt, ModConfig cfg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) return;
        double f = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
        double r = (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0);
        double u = (mc.options.keyJump.isDown() ? 1 : 0) - (mc.options.keyShift.isDown() ? 1 : 0);
        double y = Math.toRadians(orbitYaw);
        V forward = new V(-Math.sin(y), 0, Math.cos(y));
        V next = pan.add(forward.mul(f).add(CameraMath.right(forward).mul(r)).add(new V(0, u, 0))
                .mul(cfg.orbitPanSpeed * dt));
        if (next.length() <= cfg.orbitMaxPan) pan = next;
    }

    /** Igual que la tercera persona vanilla: varios rayos para que el plano cercano no atraviese muros. */
    private static V collide(V from, V to, Entity context) {
        V delta = to.sub(from);
        double length = delta.length();
        if (length < 1e-4) return to;
        double best = length;
        Vec3 start = new Vec3(from.x(), from.y(), from.z());
        for (int i = 0; i < 8; i++) {
            Vec3 jitter = new Vec3((i & 1) * 2 - 1, (i >> 1 & 1) * 2 - 1, (i >> 2 & 1) * 2 - 1).scale(0.1);
            HitResult hit = context.level().clip(new ClipContext(start.add(jitter),
                    new Vec3(to.x(), to.y(), to.z()).add(jitter),
                    ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, context));
            if (hit.getType() != HitResult.Type.MISS) {
                best = Math.min(best, hit.getLocation().distanceTo(start));
            }
        }
        return best >= length ? to : from.add(delta.mul(Math.max(0.2, best - 0.15) / length));
    }

    private static V center(Entity entity, float pt) {
        Vec3 p = entity.getPosition(pt);
        return new V(p.x, p.y + entity.getBbHeight() * 0.6, p.z);
    }

    /** Escala los offsets para que un Onix no llene la pantalla. */
    private static double size(Entity entity) {
        return Math.clamp(Math.max(entity.getBbHeight(), entity.getBbWidth()), 0.8, 4.0);
    }
}
