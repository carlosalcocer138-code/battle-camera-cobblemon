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

    static Input in(Object id, boolean ally, boolean min, boolean menu) {
        return new Input(id, true, ally, min, menu, 1.0);
    }

    public static void main(String[] args) {
        var m = new BattleCameraStateMachine();
        check(m.update(in("a", false, false, false), 0.1) == State.WAITING_ALLY, "espera aliado");
        check(m.update(in("a", true, false, false), 0.1) == State.INTRO_ALLY_SHOT, "intro");
        for (int i = 0; i < 100; i++) m.update(in("a", true, false, false), 0.005);
        check(m.state() == State.INTRO_ALLY_SHOT, "a 200 fps sigue en intro a los 0.5 s");
        check(m.update(in("a", true, false, false), 0.6) == State.BATTLE_PULLBACK_VIEW, "corte");
        check(m.update(in("a", true, true, false), 0.1) == State.NATIVE_VIEW, "R");
        check(m.update(in("a", true, false, false), 0.1) == State.BATTLE_PULLBACK_VIEW, "R otra vez");
        check(m.update(in(null, false, false, false), 0.1) == State.IDLE, "fin");
        m.update(in("b", true, false, false), 0.1);
        check(m.update(in("b", true, false, true), 0.1) == State.BATTLE_PULLBACK_VIEW, "menu cancela intro");
        m.update(in("c", true, false, false), 0.1);
        check(m.update(in("c", true, true, false), 0.1) == State.NATIVE_VIEW, "R en intro");

        V ally = new V(0, 0, 0), enemy = new V(0, 0, 6);
        V back = CameraMath.pullbackPosition(ally, enemy, 3, 1, 1);
        check(back.z() < -3 && back.x() == -1 && back.y() > 1, "detras y arriba " + back);
        check(Math.abs(CameraMath.lookAt(back, enemy).yaw()) < 45, "no invertida");
        V front = CameraMath.frontPosition(ally, enemy, 3, 0, 0);
        check(Math.abs(front.z() - 3) < 1e-9, "frontal entre ambos");
        check(Math.abs(Math.abs(CameraMath.lookAt(front, ally).yaw()) - 180) < 1e-4, "mira al aliado");
        check(CameraMath.frontPosition(ally, enemy, 20, 0, 0).z() < 6, "no rebasa al rival");
        System.out.println("OK");
    }
}
