package dev.cbc;

import java.util.Objects;

/** Sin dependencias de Minecraft, para poder probarla sola. */
public final class BattleCameraStateMachine {
    public enum State {
        IDLE,
        WAITING_ENEMY,              // batalla iniciada, la entidad rival aún no llega
        INTRO_ENEMY_SHOT,
        BATTLE_BEHIND_PLAYER_MON,
        FREE_ROAM_R,
        PLAYER_VIEW                 // Capturar, Huir o Esc: cámara normal
    }

    public record Input(Object battleId, boolean introAllowed, boolean enemyReady, boolean minimised,
                        boolean orbitRequested, boolean menuOpen, boolean holdingBall, double introSeconds) {}

    private static final double MAX_WAIT = 5.0;

    private State state = State.IDLE;
    private Object battleId;
    private double elapsed;

    public State state() {
        return state;
    }

    public boolean inIntro() {
        return state == State.INTRO_ENEMY_SHOT || state == State.WAITING_ENEMY;
    }

    public State update(Input in, double deltaSeconds) {
        if (in.battleId() == null) {
            battleId = null;
            return enter(State.IDLE);
        }
        if (!Objects.equals(battleId, in.battleId())) {
            battleId = in.battleId();
            enter(in.introAllowed() ? State.WAITING_ENEMY : afterIntro(in));
        }

        elapsed += deltaSeconds;

        if (inIntro()) {
            // Cancelación segura: otro menú, o el jugador ya eligió Capturar/Huir
            if (in.menuOpen() || in.minimised()) return enter(afterIntro(in));
            if (state == State.WAITING_ENEMY) {
                if (in.enemyReady()) return enter(State.INTRO_ENEMY_SHOT);
                if (elapsed >= MAX_WAIT) return enter(afterIntro(in));
                return state;
            }
            if (!in.enemyReady() || elapsed >= in.introSeconds()) return enter(afterIntro(in));
            return state;
        }
        return enter(afterIntro(in));
    }

    private State afterIntro(Input in) {
        if (!in.minimised()) return State.BATTLE_BEHIND_PLAYER_MON;
        // Con una Poké Ball en la mano se devuelve la primera persona para apuntar
        return in.orbitRequested() && !in.holdingBall() ? State.FREE_ROAM_R : State.PLAYER_VIEW;
    }

    private State enter(State next) {
        if (next != state) {
            state = next;
            elapsed = 0;
        }
        return state;
    }
}
