package net.cmr.main.testimplementation.testgame;

import com.badlogic.gdx.math.Vector2;

public class PlayerPosition {

    public int playerNumber;
    public Vector2 playerPosition;

    private PlayerPosition() { }

    public PlayerPosition(int playerNumber, Vector2 playerPosition) {
        this.playerNumber = playerNumber;
        this.playerPosition = playerPosition;
    }

    public PlayerPosition(Vector2 playerPosition) {
        this.playerPosition = playerPosition;
        this.playerNumber = -1;
    }

}
