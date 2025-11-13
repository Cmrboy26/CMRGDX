package net.cmr.main.testimplementation;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Align;
import net.cmrgdx.events.GameEventHandler;
import net.cmrgdx.events.input.InputHandler;
import net.cmrgdx.screen.SuppliedScreen;
import net.cmrgdx.util.ActorUtils;
import net.cmrgdx.util.StageContainer;
import net.cmrgdx.util.factory.LabelFactory;

public class TestGame extends SuppliedScreen<TestApp> {

    private final float speed = 150;
    private WidgetGroup world;
    private Image player;
    private Image boss;
    private int bossHealth = 30;

    // Create a locally-managed EventHandler that supports delayed, in-game events
    private GameEventHandler eventHandler;

    private static final String GAME_EVENT_PROFILE = "game";
    private boolean paused = false;

    public TestGame() {
        super(TestApp.class, StageContainer.createExtend(640, 360));
    }

    @Override
    public void show() {
        super.show();
        eventHandler = new GameEventHandler("GameEvents");

        Table worldTable = stagec.addAlignedTable(Align.center);
        world = new WidgetGroup();
        worldTable.add(world).size(640, 360).center();

        player = new Image(atlas.createSprite("basketball"));
        player.setPosition(640 / 2, 10, Align.bottom);
        player.setSize(32, 32);
        world.addActor(player);

        boss = new Image(atlas.createSprite("zombie"));
        boss.setPosition(640 / 2, 360 - 30, Align.top);
        boss.setSize(64, 64);
        boss.addAction(Actions.forever(Actions.sequence(
                Actions.moveToAligned(30, 360 - 30, Align.topLeft, 2f, Interpolation.sineOut),
                Actions.moveToAligned(640 - 30, 360 - 30, Align.topRight, 2f, Interpolation.sineOut),
                Actions.moveToAligned(640 / 2, 360 - 30, Align.top, 2f, Interpolation.sineOut)
        )));
        world.addActor(boss);

        // Custom Keybind Creation
        inputHandler.when(InputHandler.keyDown(Input.Keys.A))
                .or(InputHandler.keyDown(Input.Keys.LEFT))
                .run(delta -> {
                    player.setPosition(player.getX() - delta * speed, player.getY());
                });
        inputHandler.when(InputHandler.keyDown(Input.Keys.D))
                .or(InputHandler.keyDown(Input.Keys.RIGHT))
                .run(delta -> {
                    player.setPosition(player.getX() + delta * speed, player.getY());
                });
        inputHandler.when(InputHandler.keyJustDown(Input.Keys.SPACE))
                .or(InputHandler.keyJustDown(Input.Keys.UP)).run(delta -> {
                    if (!paused) {
                        Image projectile = new Image(atlas.createSprite("tennis_ball")) {
                            final Vector2 velocity = new Vector2(0, 200);

                            @Override
                            public void act(float delta) {
                                setPosition(getX() + velocity.x * delta, getY() + velocity.y * delta);
                                if (ActorUtils.overlaps(this, boss)) {
                                    this.remove();
                                    bossHealth--;
                                    eventHandler.fire("boss#damage", GAME_EVENT_PROFILE);
                                }
                                super.act(delta);
                            }
                        };
                        projectile.setSize(16, 16);
                        projectile.setPosition(player.getX(Align.center), player.getY(Align.center), Align.bottom);
                        world.addActor(projectile);
                    }
                });
        inputHandler.when(InputHandler.keyJustDown(Input.Keys.P))
                .run(() -> {
                    paused = !paused;
                    eventHandler.fire("pauseToggle", GAME_EVENT_PROFILE);
                });
        // Delayed game event
        inputHandler.when(InputHandler.keyJustDown(Input.Keys.I))
                .run(() -> {
                    if (!paused) {
                        eventHandler.gameFireLater("boss#shake", 1f, GAME_EVENT_PROFILE);
                    }
                });

        // Combined Keybinds
        inputHandler.when(InputHandler.keyDown(Input.Keys.SHIFT_LEFT))
                .and(InputHandler.keyJustDown(Input.Keys.SPACE))
                .run(() -> {
                    if (!paused) {
                        eventHandler.fire("boss#shake", GAME_EVENT_PROFILE);
                    }
                });

        Table uiTable = stagec.addAlignedTable(Align.top);
        LabelFactory.typingBuilder().text(bundle, "health", "", bossHealth, "").fontSize(3).onMessage("boss#damage", label -> {
            if (bossHealth > 0) {
                label.setText(ActorUtils.textraFontScale(bundle.format("health", "{SHAKE=2;2;0.25}", bossHealth, "{ENDSHAKE}"), 3));
            }
            label.skipToTheEnd();
        }, eventHandler, GAME_EVENT_PROFILE).onMessage("boss#dead", (label) -> {
            label.setText(ActorUtils.textraFontScale(bundle.format("dead"), 3));
        }, eventHandler, GAME_EVENT_PROFILE).insert(uiTable).row();
        LabelFactory.textraBuilder().text(bundle, "paused").fontSize(2).onMessage("pauseToggle", label -> {
            label.setVisible(paused);
        }, eventHandler, GAME_EVENT_PROFILE).insert(uiTable, false).row();

        // Various Events
        eventHandler.onMessage(() -> {
            boss.addAction(Actions.moveBy(0, -50, 0.5f, Interpolation.elasticOut));
        }, "boss#shake", GAME_EVENT_PROFILE);

        // Purposefully called last to ensure boss#damage is called before boss#dead is
        eventHandler.onMessage(() -> {
            if (bossHealth == 0) {
                boss.clearActions();
                boss.addAction(
                    Actions.moveToAligned(640 / 2, 360 - 30, Align.top, 1f, Interpolation.sineOut)
                );

                eventHandler.fire("boss#dead", GAME_EVENT_PROFILE);
            }
        }, "boss#damage", GAME_EVENT_PROFILE);
    }

    @Override
    public void render(float delta) {
        if (paused) {
            delta = 0;
        }

        eventHandler.updateGame(delta, GAME_EVENT_PROFILE);
        super.render(delta);
    }
}
