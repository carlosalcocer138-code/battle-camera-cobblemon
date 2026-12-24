package dev.cbc;

import java.util.Objects;

/** Sin dependencias de Minecraft, para poder probarla sola. */
public final class BattleCameraStateMachine {
    public enum State {
        IDLE,
        WAITING_ALLY,           // batalla iniciada, tu Pokémon aún no sale
        INTRO_ALLY_SHOT,
        BATTLE_PULLBACK_VIEW,
        NATIVE_VIEW             // R, Capturar, Huir o Esc: el mod no toca la cámara
    }

    public record Input(Object battleId, boolean introAllowed, boolean allyReady, boolean minimised,
                        boolean menuOpen, double introSeconds) {}

    private static final double MAX_WAIT = 5.0;

    private State state = State.IDLE;
    private Object battleId;
    private double elapsed;

    public State state() {
        return state;
    }

    public State update(Input in, double deltaSeconds) {
        if (in.battleId() == null) {
            battleId = null;
            return enter(State.IDLE);
        }
        if (!Objects.equals(battleId, in.battleId())) {
            battleId = in.battleId();
            enter(in.introAllowed() ? State.WAITING_ALLY : afterIntro(in));
        }

        elapsed += deltaSeconds;

        if (state == State.WAITING_ALLY || state == State.INTRO_ALLY_SHOT) {
            // Cancelación segura: otro menú, o el menú de batalla minimizado
            if (in.menuOpen() || in.minimised()) return enter(afterIntro(in));
            if (state == State.WAITING_ALLY) {
                if (in.allyReady()) return enter(State.INTRO_ALLY_SHOT);
                return elapsed >= MAX_WAIT ? enter(afterIntro(in)) : state;
            }
            return !in.allyReady() || elapsed >= in.introSeconds() ? enter(afterIntro(in)) : state;
        }
        return enter(afterIntro(in));
    }

    private static State afterIntro(Input in) {
        return in.minimised() ? State.NATIVE_VIEW : State.BATTLE_PULLBACK_VIEW;
    }

    private State enter(State next) {
        if (next != state) {
            state = next;
            elapsed = 0;
        }
        return state;
    }
}
