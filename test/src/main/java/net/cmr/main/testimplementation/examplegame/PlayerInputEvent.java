package net.cmr.main.testimplementation.examplegame;

import com.badlogic.gdx.math.Vector2;

public class PlayerInputEvent {

    public Vector2 playerInput;

    public PlayerInputEvent(Vector2 playerInput) {
        this.playerInput = playerInput;
    }

    public PlayerInputEvent() { }

    @Override
    public String toString() {
        return "PlayerInputEvent{" +
            "playerInput=" + playerInput +
            '}';
    }
}
