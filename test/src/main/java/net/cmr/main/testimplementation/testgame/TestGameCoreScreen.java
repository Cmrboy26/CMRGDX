package net.cmr.main.testimplementation.testgame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.esotericsoftware.kryo.Kryo;
import net.cmrgdx.events.DisposeEvent;
import net.cmrgdx.screen.SuppliedScreen;
import net.cmrgdx.server.ServerGameCore;
import net.cmrgdx.server.ServerGameProcessor;
import net.cmrgdx.server.layers.AESSecurityLayer;
import net.cmrgdx.server.layers.RSASecurityLayer;
import net.cmr.main.testimplementation.TestApp;
import net.cmr.main.testimplementation.TestScreen;
import net.cmrgdx.util.StageContainer;
import net.cmrgdx.util.factory.LabelFactory;
import net.cmrgdx.util.factory.TextButtonFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;

public class TestGameCoreScreen extends SuppliedScreen<TestApp> {

    private ServerGameProcessor gameProcessor;
    private TestGameServer gameServer;
    private boolean startServer;

    // Game Engine
    private long clickCounter = 0;
    private Map<Integer, Vector2> playerPositions;

    public TestGameCoreScreen(boolean startServer) {
        super(TestApp.class, StageContainer.createExtend(640, 360));
        this.startServer = startServer;
        this.playerPositions = new HashMap<>();
    }

    private Kryo createKryo() {
        Kryo sharedSerialization = ServerGameCore.getDefaultKryo();
        sharedSerialization.register(FunValue.class);
        sharedSerialization.register(IncrementCountValue.class);
        sharedSerialization.register(PlayerPosition.class);
        return sharedSerialization;
    }

    @Override
    public void show() {
        super.show();
        InetSocketAddress address = new InetSocketAddress("localhost", 11266);

        if (startServer) {
            // Do NOT!!!!! share Kryo objects between server and client. I wasted a day trying to debug everything because of this
            gameServer = new TestGameServer(createKryo());
            gameServer.startIsolatedThread();
            System.out.println("Server started");
        } else {
            System.out.println("Server already started");
        }

        try {
            gameProcessor = new ServerGameProcessor(createKryo());
            RSASecurityLayer.addRSAAuthenticationProcessor(gameProcessor);
            AESSecurityLayer.addAESAuthenticationProcessor(gameProcessor);
            DisposeEvent.autoDispose(gameProcessor);
            // Do NOT!!!!! share Kryo objects between server. I wasted a day trying to debug everything because of this
            gameProcessor.connect(address);
        } catch (IOException e) {
            cmrgdx.getScreenManager().pushScreen(new TestScreen(), null);
            return;
        }

        /*
            EVENTS INFORMATION:
            - Client -> Server: "incrementCount" - sent when client increments the click counter (updated locally too)
            - Server -> Client: IncrementCountValue - broadcasted to clients when click counter changes, changes click counter display
            - Server -> Client: FunValue - broadcasted to display a randomly generated value from the server
            - Client -> Server: Player Position
            - Server -> Client: (many) Player Position
         */

        Table top = stagec.addAlignedTable(Align.top);
        LabelFactory.textraBuilder().align(Align.center).text("Random Value, updated by locally server: 0").onEvent((label, event) -> {
            label.setText("Random value, updated locally by server: " + event.funValue);
        }, FunValue.class, gameProcessor.getEventHandler()).insert(top).growX().row();
        LabelFactory.textraBuilder().align(Align.center).text("Click counter: 0").onEvent((label, icv) -> {
            clickCounter = icv.getValue();
            label.setText("Click counter: " + clickCounter);
        }, IncrementCountValue.class, gameProcessor.getEventHandler()).insert(top).growX().row();

        Table bottom = stagec.addAlignedTable(Align.bottom);
        TextButtonFactory.textraButtonBuilder().text("Press me!").onClick(inputEvent -> {
            gameProcessor.send("incrementCount");
            gameProcessor.getEventHandler().fire(new IncrementCountValue(++clickCounter));
        }).insert(bottom).growX().row();

        gameProcessor.getEventHandler().subscribe(pp -> {
            playerPositions.computeIfAbsent(pp.playerNumber, v -> new Vector2()).set(pp.playerPosition);
        }, PlayerPosition.class);
    }

    @Override
    public void render(float delta) {
        gameProcessor.update(delta);

        updateMovement(delta);

        if (playerPositions.get(0) != null) {
            Vector2 center = playerPositions.get(0);
            stagec.getViewport().getCamera().position.set(center.x + 25, center.y + 25, 0);
            stagec.getViewport().getCamera().update();
        }

        batch.setProjectionMatrix(stagec.getViewport().getCamera().combined);
        batch.begin();
        for (Vector2 position : playerPositions.values()) {
            batch.draw(atlas.findRegion("zombie"), position.x, position.y, 50, 50);
        }
        batch.end();
        super.render(delta);
    }

    private void updateMovement(float delta) {
        Vector2 currentPosition = playerPositions.getOrDefault(0, new Vector2());
        currentPosition.add((((Gdx.input.isKeyPressed(Input.Keys.D) ? 1 : 0)) - (Gdx.input.isKeyPressed(Input.Keys.A) ? 1 : 0)) * 50 * delta, 0);
        currentPosition.add(0, (((Gdx.input.isKeyPressed(Input.Keys.W) ? 1 : 0)) - (Gdx.input.isKeyPressed(Input.Keys.S) ? 1 : 0)) * 50 * delta);
        playerPositions.put(0, currentPosition);
        gameProcessor.send(new PlayerPosition(currentPosition));
    }
}
