package net.cmr.main.testimplementation.testgame;

import com.badlogic.gdx.math.Vector2;
import com.esotericsoftware.kryo.Kryo;
import net.cmrgdx.events.DisposeEvent;
import net.cmrgdx.server.ServerGameCore;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class TestGameServer implements Runnable {

    private ServerGameCore gameCore;
    private Thread isolatedThread;

    // Game "Engine"
    private long clickCount = 4;
    private Map<Integer, Vector2> playerPositions;

    public TestGameServer(Kryo sharedSerialization) {
        // Server Setup
        gameCore = new ServerGameCore(sharedSerialization);

        DisposeEvent.autoDispose(gameCore);
        gameCore.initialize(ServerGameCore.ServerInitializeParams.builder()
            .tcp(11266)
            .enableEncryption());

        try {
            gameCore.start(false);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Game Setup
        playerPositions = new HashMap<>();

        // Send a "FunValue" object every time the test server is updated
        gameCore.addUpdateProcessor((Float d) -> {
            FunValue funValue = new FunValue();
            funValue.funValue = (int) (Math.random() * 100);
            gameCore.sendAll(funValue);

            for (Integer playerNumber : playerPositions.keySet()) {
                gameCore.sendAll(new PlayerPosition(playerNumber, playerPositions.get(playerNumber)));
            }
        });

        gameCore.onMessage(() -> {
            clickCount++;
            gameCore.sendAll(new IncrementCountValue(clickCount));
        }, "incrementCount");

        gameCore.onRawConnectionEvent((pp, c) -> {
            playerPositions.put(c.getID(), pp.playerPosition);
        }, PlayerPosition.class);

        gameCore.syncOnEstablish(connection -> {
            for (Integer playerNumber : playerPositions.keySet()) {
                gameCore.sendOne(new PlayerPosition(playerNumber, playerPositions.get(playerNumber)), connection);
            }
            gameCore.sendOne(new IncrementCountValue(clickCount), connection);
        });

    }

    public void startIsolatedThread() {
        if (isolatedThread != null) {
            throw new IllegalStateException("Server thread already started");
        }
        isolatedThread = new Thread(this);
        isolatedThread.setDaemon(true);
        isolatedThread.start();
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        while (gameCore.isRunning()) {
            // Sleep added to reduce floating point errors when running
            // at fast speeds.
            try { Thread.sleep(1); }
            catch (InterruptedException e) { }

            long currentTime = System.nanoTime();
            float deltaTime = (currentTime - lastTime) / 1e9f;

            gameCore.update(deltaTime);
            lastTime = currentTime;
        }
    }
}
