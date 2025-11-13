package net.cmrgdx.util;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import net.cmrgdx.events.DisposeEvent;
import net.cmrgdx.singleton.Singleton;

/**
 * Stores and manages {@link com.badlogic.gdx.scenes.scene2d.Stage} objects,
 * while providing useful utility methods.
 * Will automatically dispose, according to {@link DisposeEvent#autoDispose(Disposable)}.
 */
public class StageContainer implements Disposable {

    private SpriteBatch batch;
    private Stage stage;
    private Viewport viewport;

    public StageContainer(SpriteBatch batch, Viewport viewport) {
        this.viewport = viewport;
        this.batch = batch;
        this.stage = new Stage(viewport);
        DisposeEvent.autoDispose(this);
        Gdx.input.setInputProcessor(stage);
    }

    public static StageContainer createFit(int width, int height) {
        return new StageContainer(Singleton.get(SpriteBatch.class), new FitViewport(width, height));
    }

    public static StageContainer createExtend(int width, int height) {
        return new StageContainer(Singleton.get(SpriteBatch.class), new ExtendViewport(width, height));
    }

    public void render(float delta) {
        stage.act(delta);
        stage.draw();
    }

    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        viewport.update(width, height, true);
    }

    public Table addAlignedTable(int align) {
        Table alignedTable = TableUtils.createAlignedTable(align);
        stage.addActor(alignedTable);
        return alignedTable;
    }

    public void add(Actor actor) {
        stage.addActor(actor);
    }

    public Viewport getViewport() {
        return viewport;
    }

    public Stage getStage() {
        return stage;
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
