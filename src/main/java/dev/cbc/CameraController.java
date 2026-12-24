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

/** Solo decide desde dónde se mira. No toca input, movimiento ni permisos del jugador. */
public final class CameraController {
    public static final CameraController INSTANCE = new CameraController();

    private final BattleCameraStateMachine machine = new BattleCameraStateMachine();
    private boolean enabled = true;
    private boolean overriding;
    private long lastNanos;
    /** Último encuadre amplio: se mantiene mientras falta una entidad (cambios, debilitados). */
    private Pose heldPose;
    private Object heldBattle;

    public boolean overriding() { return overriding; }

    public void toggleEnabled() { enabled = !enabled; }

    /** Se llama una vez por frame desde CameraMixin. null = cámara vanilla. */
    public Pose frame(float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        ModConfig cfg = ModConfig.get();

        long now = System.nanoTime();
        double dt = mc.isPaused() || lastNanos == 0 ? 0 : Math.min((now - lastNanos) / 1e9, 0.1);
        lastNanos = now;

        var snap = enabled ? CobblemonAdapter.read() : null;

        boolean menuOpen = mc.screen != null && !(mc.screen instanceof ChatScreen)
                && !mc.screen.getClass().getName().endsWith(".BattleGUI");

        State state = machine.update(new BattleCameraStateMachine.Input(
                snap == null ? null : snap.battleId(),
                snap != null && (snap.wild() ? cfg.cutInWildBattles : cfg.cutInTrainerBattles),
                snap != null && snap.ally() != null,
                snap != null && snap.minimised(),
                menuOpen,
                cfg.introSeconds), dt);

        if (snap == null || !snap.battleId().equals(heldBattle)) {
            heldPose = null;
            heldBattle = snap == null ? null : snap.battleId();
        }

        Pose pose = null;
        if (state == State.INTRO_ALLY_SHOT) {
            pose = allyShot(snap, partialTick, cfg);
        } else if (state == State.BATTLE_PULLBACK_VIEW) {
            if (snap.ally() != null && snap.enemy() != null) heldPose = pullback(snap, partialTick, cfg);
            pose = heldPose;
        }
        overriding = pose != null;
        return pose;
    }

    private static Pose allyShot(CobblemonAdapter.Snapshot snap, float pt, ModConfig cfg) {
        var ally = snap.ally();
        V subject = center(ally, pt);
        Entity opponent = snap.enemy() != null ? snap.enemy() : Minecraft.getInstance().player;
        V other = center(opponent, pt);
        // Sin rival todavía: el jugador suele estar detrás del aliado, así que se invierte la referencia
        if (snap.enemy() == null) other = subject.add(subject.sub(other));
        double size = size(ally);
        V pos = CameraMath.frontPosition(subject, other, cfg.introDistance * size,
                cfg.introHeight * size, cfg.introSideAngleDegrees);
        return CameraMath.lookAt(collide(subject, pos, ally), subject);
    }

    private static Pose pullback(CobblemonAdapter.Snapshot snap, float pt, ModConfig cfg) {
        var ally = snap.ally();
        V a = center(ally, pt);
        V e = center(snap.enemy(), pt);
        V look = a.add(e).mul(0.5);
        double size = Math.max(size(ally), size(snap.enemy()));

        // Si un muro obliga a pegarse, se prueba más arriba antes de aceptar un plano cerrado
        V best = null;
        double bestRoom = -1;
        for (double lift : new double[] {0, 1.5, 3}) {
            V wanted = CameraMath.pullbackPosition(a, e, cfg.pullbackDistance * size,
                    cfg.pullbackHeight * size + lift, cfg.shoulderOffset * size);
            V allowed = collide(look, wanted, ally);
            double room = allowed.sub(look).length();
            if (room > bestRoom + 0.5) {
                best = allowed;
                bestRoom = room;
            }
        }
        return CameraMath.lookAt(best, look);
    }

    /** Varios rayos para que el plano cercano no atraviese muros. */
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
