package net.cmr.main.testimplementation.examplegame;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Null;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryonet.Connection;
import net.cmr.main.testimplementation.examplegame.entities.*;
import net.cmrgdx.events.CmrEventListener;
import net.cmrgdx.events.DisposeEvent;
import net.cmrgdx.game.GameCore;
import net.cmrgdx.game.GameProcessor;
import net.cmrgdx.game.LocalGameCore;
import net.cmrgdx.game.LocalGameProcessor;
import net.cmrgdx.kryo.UUIDSerializer;
import net.cmrgdx.screen.SuppliedScreen;
import net.cmrgdx.server.CmrConnection;
import net.cmrgdx.server.ServerEvents;
import net.cmrgdx.server.ServerGameCore;
import net.cmrgdx.server.ServerGameProcessor;
import net.cmrgdx.server.layers.AESSecurityLayer;
import net.cmrgdx.server.layers.RSASecurityLayer;
import net.cmr.main.testimplementation.TestApp;
import net.cmrgdx.testimplementation.examplegame.entities.*;
import net.cmrgdx.util.StageContainer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.*;

// TODO: Make a play along WARIOWARE GAME for events. last one standing wins
public class ExampleGameScreen extends SuppliedScreen<TestApp> {

    // Server
    private GameCore<?> core;
    private EntityHandler coreHandler;
    private Map<Connection, UUID> playerMap;

    // Client
    private GameProcessor<?> processor;
    private EntityHandler handler;
    private UUID playerUUID;

    private boolean host;

    public ExampleGameScreen(boolean local, boolean host) {
        super(TestApp.class, StageContainer.createExtend(640, 360));
        this.host = host;

        if (local) {
            this.core = new LocalGameCore(createKryo());
            this.processor = new LocalGameProcessor((LocalGameCore) this.core, createKryo());
            ((LocalGameCore) this.core).initialize((LocalGameProcessor) this.processor);
        } else {
            if (host) {
                this.core = new ServerGameCore(createKryo());
                ((ServerGameCore) this.core).initialize(
                    ServerGameCore.ServerInitializeParams.builder()
                        .tcp(11266)
                        .enableEncryption()
                );
                DisposeEvent.autoDispose((ServerGameCore) this.core);
            }
            this.processor = new ServerGameProcessor(createKryo());
        }

        // Server Processing
        if (host) {
            this.playerMap = new HashMap<>();
            this.coreHandler = new EntityHandler(core.getEventHandler(), true);

            // Whenever an entity changes on the server end, update it to all clients
            this.coreHandler.onEntityEvent(entity -> {
                this.core.send(new EntityEvent(EntityEvent.EntityStatus.ADDED, entity));
            }, EntityEvent.EntityStatus.ADDED);
            this.coreHandler.onEntityEvent(entity -> {
                this.core.send(new EntityEvent(EntityEvent.EntityStatus.REMOVED, entity));
            }, EntityEvent.EntityStatus.REMOVED);
            this.coreHandler.onEntityEvent(entity -> {
                this.core.send(new EntityEvent(EntityEvent.EntityStatus.DIRTY, entity));
            }, EntityEvent.EntityStatus.DIRTY);

            this.core.onPlayerEvent((pie, connection) -> {
                Entity entity = this.coreHandler.getEntity(playerMap.get(connection));
                assert entity instanceof Player;
                Player player = (Player) entity;
                Vector2 input = pie.playerInput.nor();
                // Automatically dirties player object and updates remaining connections
                player.setInput(input.x, input.y);
            }, PlayerInputEvent.class);

            this.core.addUpdateProcessor(new CmrEventListener<Float>() {
                private float timePassed = 0;

                @Override
                public void apply(Float event) {
                    timePassed += event;
                    if (timePassed >= 3) {
                        timePassed = 0;
                        // Spawn a wander entity
                        WanderEntity wanderEntity = new WanderEntity();
                        wanderEntity.setPosition(new Vector2((float) (Math.random() * 640), (float) (Math.random() * 360)));
                        coreHandler.addEntity(wanderEntity);
                    }
                }
            });
        }

        // Client Processing

        this.handler = new EntityHandler(processor.getEventHandler(), false);
        this.processor.getEventHandler().subscribe(entityEvent -> {
            // Entity Event Filter
            Entity entity = entityEvent.getEntity();
            if (entity instanceof Player) {
                Player player = (Player) entity;
                if (player.getUUID().equals(playerUUID)) {
                    // If server is updating current player state, ignore
                    return;
                }
            }

            // EntityEvent received from core
            switch (entityEvent.getEntityStatus()) {
                case ADDED:
                    this.handler.addEntity(entity, this);
                    break;
                case REMOVED:
                    this.handler.removeEntity(entity);
                    break;
                case DIRTY:
                    this.handler.updateEntity(entity, this);
                    break;
            }
        }, EntityEvent.class);
        this.processor.getEventHandler().subscribe(uuid -> {
            playerUUID = uuid;
        }, UUID.class);

        inputHandler.input2D((x, y, delta) -> {
            if (playerUUID != null) {
                Player localPlayer = (Player) handler.getEntity(playerUUID);
                localPlayer.setInput(x, y);
                processor.send(new PlayerInputEvent(new Vector2(x, y)));
            }
        }, true);

        // When a player joins
        if (local) {
            initializePlayer(null);
        } else {
            if (host) {
                ((ServerGameCore) this.core).onPlayerConnectionEvent(cmrConnection -> {
                    initializePlayer(cmrConnection);
                }, ServerEvents.ConnectionEventType.CONNECTED);
                ((ServerGameCore) this.core).onPlayerConnectionEvent(cmrConnection -> {
                    UUID playerUUID = playerMap.get(cmrConnection);
                    Entity player = coreHandler.getEntity(playerUUID);
                    coreHandler.removeEntity(player);
                }, ServerEvents.ConnectionEventType.DISCONNECTED);
            }
        }

        if (!local) {
            try {
                if (host) {
                    ((ServerGameCore) this.core).start(false);
                }
                ((ServerGameProcessor) this.processor).connect(new InetSocketAddress("localhost", 11266));
                RSASecurityLayer.addRSAAuthenticationProcessor((ServerGameProcessor) this.processor);
                AESSecurityLayer.addAESAuthenticationProcessor((ServerGameProcessor) this.processor);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void initializePlayer(@Null CmrConnection cmrConnection) {
        Player player = new Player(Objects.toString(cmrConnection));
        this.coreHandler.addEntity(player);
        // Tell the client that the created player object is the client's player
        this.playerMap.put(cmrConnection, player.getUUID());
        this.core.sendOne(player.getUUID(), cmrConnection);
        for (Entity entity : this.coreHandler.createSnapshot()) {
            this.core.sendOne(new EntityEvent(EntityEvent.EntityStatus.DIRTY, entity), cmrConnection);
        }
    }

    private Kryo createKryo() {
        //Kryo kryo = new Kryo();
        Kryo kryo = ServerGameCore.getDefaultKryo();

        kryo.register(Entity.class);
        kryo.register(UUID.class, new UUIDSerializer());
        kryo.register(Vector2.class);

        kryo.register(EntityEvent.class);
        kryo.register(EntityEvent.EntityStatus.class);

        kryo.register(Player.class);
        kryo.register(PlayerInputEvent.class);

        kryo.register(WanderEntity.class);
        return kryo;
    }

    @Override
    public void show() {
        super.show();
    }

    @Override
    public void render(float delta) {
        if (host) {
            // Server Process
            this.core.update(delta);
            this.coreHandler.update(delta);
        }

        // Client Process
        this.processor.update(delta);
        this.handler.update(delta);

        batch.setProjectionMatrix(stagec.getViewport().getCamera().combined);
        batch.begin();
        handler.render(batch);
        batch.end();
        super.render(delta);
    }
}
