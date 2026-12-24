import dev.cbc.BattleCameraStateMachine;
import dev.cbc.BattleCameraStateMachine.Input;
import dev.cbc.BattleCameraStateMachine.State;
import dev.cbc.CameraMath;
import dev.cbc.CameraMath.V;

/** Prueba sin Minecraft de la máquina de estados y los vectores (ver README). */
public class CoreCheck {
    static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }

    static Input in(Object id, boolean enemy, boolean min, boolean orbit, boolean menu, boolean ball) {
        return new Input(id, true, enemy, min, orbit, menu, ball, 1.0);
    }

    public static void main(String[] args) {
        var m = new BattleCameraStateMachine();
        check(m.update(in("a", false, false, false, false, false), 0.1) == State.WAITING_ENEMY, "espera rival");
        check(m.update(in("a", true, false, false, false, false), 0.1) == State.INTRO_ENEMY_SHOT, "intro");
        for (int i = 0; i < 100; i++) m.update(in("a", true, false, false, false, false), 0.005);
        check(m.state() == State.INTRO_ENEMY_SHOT, "a 200 fps sigue en intro a los 0.5 s");
        check(m.update(in("a", true, false, false, false, false), 0.6) == State.BATTLE_BEHIND_PLAYER_MON, "corte");
        check(m.update(in("a", true, true, true, false, false), 0.1) == State.FREE_ROAM_R, "R");
        check(m.update(in("a", true, true, true, false, true), 0.1) == State.PLAYER_VIEW, "apuntar ball");
        check(m.update(in("a", true, true, false, false, false), 0.1) == State.PLAYER_VIEW, "huir/capturar");
        check(m.update(in(null, false, false, false, false, false), 0.1) == State.IDLE, "fin");
        m.update(in("b", true, false, false, false, false), 0.1);
        check(m.update(in("b", true, false, false, true, false), 0.1) == State.BATTLE_BEHIND_PLAYER_MON,
                "menu cancela intro");

        V ally = new V(0, 0, 0), enemy = new V(0, 0, 6);
        V behind = CameraMath.behindPosition(ally, enemy, 3, 1, 1);
        check(behind.z() == -3 && behind.x() == -1 && behind.y() == 1, "detras, hombro derecho " + behind);
        V front = CameraMath.frontPosition(enemy, ally, 3, 0, 0);
        check(Math.abs(front.z() - 3) < 1e-9, "frontal entre ambos");
        check(Math.abs(Math.abs(CameraMath.lookAt(front, enemy).yaw())) < 1e-4, "mira al rival");
        V orbit = CameraMath.orbitPosition(enemy, 0, 0, 4);
        check(Math.abs(orbit.z() - 2) < 1e-9, "orbita");
        System.out.println("OK");
    }
}
