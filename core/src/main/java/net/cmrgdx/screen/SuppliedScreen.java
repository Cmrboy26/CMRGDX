package net.cmrgdx.screen;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.I18NBundle;
import com.github.tommyettinger.textra.FWSkin;
import de.eskalon.commons.screen.ManagedScreen;
import net.cmrgdx.app.CMRGDX;
import net.cmrgdx.events.DisposeEvent;
import net.cmrgdx.events.input.InputHandler;
import net.cmrgdx.service.AssetService;
import net.cmrgdx.singleton.Singleton;
import net.cmrgdx.util.StageContainer;

/**
 * Screen adapter that automatically fills commonly-used
 * variables (like {@link com.badlogic.gdx.scenes.scene2d.ui.Skin},
 * {@link com.badlogic.gdx.graphics.g2d.SpriteBatch},
 * {@link com.badlogic.gdx.utils.I18NBundle})
 * into instance variables by retrieving from
 * {@link net.cmrgdx.singleton.Singleton#get(Class)}.
 *
 * Note: variables must be set before creating this object,
 * otherwise they will be null.
 *
 * @param <G> extension of {@link CMRGDX}
 */
public abstract class SuppliedScreen<G extends CMRGDX> extends ManagedScreen {

    public StageContainer stagec;
    public G cmrgdx;
    public Skin skin;
    public SpriteBatch batch;
    public AssetService assetService;
    public TextureAtlas atlas;
    public I18NBundle bundle;
    public InputHandler inputHandler;
    // TODO: Add settings here

    @SuppressWarnings("unchecked")
    public SuppliedScreen(Class<G> cmrgdxClass, StageContainer stagec) {
        this.stagec = stagec;
        cmrgdx = Singleton.get(cmrgdxClass);
        // Reuse the global SpriteBatch if one has been registered in Singleton.
        // Creating multiple SpriteBatch instances and using them interchangeably
        // (for Stage rendering vs manual draws) can corrupt GL state and cause
        // textures to render incorrectly (black). Prefer the shared batch.
        batch = Singleton.get(com.badlogic.gdx.graphics.g2d.SpriteBatch.class);
        if (batch == null) {
            batch = new com.badlogic.gdx.graphics.g2d.SpriteBatch();
            DisposeEvent.autoDispose(batch);
        }
        skin = Singleton.get(FWSkin.class);
        if (skin == null) {
            skin = Singleton.get(Skin.class);
        }
        atlas = Singleton.get(TextureAtlas.class);
        assetService = Singleton.get(AssetService.class);
        bundle = Singleton.get(I18NBundle.class);
        inputHandler = InputHandler.create();
    }

    @Override
    public void render(float delta) {
        stagec.getViewport().apply(true);
        batch.enableBlending();
        batch.setProjectionMatrix(stagec.getViewport().getCamera().combined);
        batch.begin();
        inputHandler.update(delta);
        stagec.render(delta);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        stagec.resize(width, height);
    }

    @Override
    public void dispose() { }
}
