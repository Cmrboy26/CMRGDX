package net.cmrgdx.app;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.LifecycleListener;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Logger;
import de.eskalon.commons.core.ManagedGame;
import de.eskalon.commons.screen.ManagedScreen;
import de.eskalon.commons.screen.transition.ScreenTransition;
import net.cmrgdx.events.DisposeEvent;
import net.cmrgdx.events.Events;
import net.cmrgdx.service.AssetService;
import net.cmrgdx.service.AudioService;
import net.cmrgdx.singleton.Singleton;

public abstract class CMRGDX extends ManagedGame<ManagedScreen, ScreenTransition> {

    private SpriteBatch batch;
    private AssetLoadListener assetLoadListener;
    private Boolean blockLoad = null;

    public CMRGDX() {
        Singleton.set(this);
    }

    @Override
    public void create() {
        super.create();
        Gdx.app.addLifecycleListener(new LifecycleListener() {
            @Override public void pause() { }
            @Override public void resume() { }
            @Override public void dispose() {
                Events.fire(new DisposeEvent());
                Events.clear();
            }
        });

        Gdx.app.setLogLevel(Application.LOG_DEBUG);
        Events.setLogLevel(Logger.DEBUG);

        batch = Singleton.set(new SpriteBatch());
        DisposeEvent.autoDispose(batch);

        Events.subscribe(e -> {
            onAssetsLoaded();
        }, AssetService.GameAssetsLoadedEvent.class);
        Events.subscribe(e -> {
            beforeAssetsLoad();
        }, AssetService.GameAssetsPreLoadEvent.class);

        AssetService.initialize();
        AudioService.initialize();
        initializeAssets();
        if (blockLoad == null) {
            throw new IllegalStateException("Block load must be set before CMRGDX create() call. " +
                "(Call setBlockUntilAssetsLoaded() in your CMRGDX extension's constructor).");
        }
        AssetService.beginLoad(blockLoad);
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        Events.update();
        if (!blockLoad) {
            if (assetLoadListener != null) {
                assetLoadListener.onUpdate(delta);
            }
            AssetService.update(1000 / 60);
        }
        super.render();
    }

    /**
     * Called when assets have been fully loaded.
     * By default, this method will call the {@link AssetLoadListener#onFinish()} method
     * for the LoadManager set via {@link CMRGDX#setAssetLoadListener}.
     */
    protected void onAssetsLoaded() {
        if (assetLoadListener != null) {
            assetLoadListener.onFinish();
        }
    }

    /**
     * Called before assets begin loading.
     */
    protected void beforeAssetsLoad() {
        if (assetLoadListener != null) {
            assetLoadListener.onBegin();
        }
    }

    /**
     * Load calls via {@link AssetService#queueAssetLoad} and setting necessary loaders
     * via {@link AssetService#setAssetLoader} are to be called here.
     * If direct access to the AssetsManager is needed, refer to
     * {@link AssetService#getAssetManager}.
     */
    protected abstract void initializeAssets();

    /**
     * Must be called before super.create().
     * @param assetLoadListener
     */
    protected void setAssetLoadListener(AssetLoadListener assetLoadListener) {
        this.assetLoadListener = assetLoadListener;
    }

    protected void setBlockUntilAssetsLoaded(boolean blockLoad) {
        this.blockLoad = blockLoad;
    }

    @Override
    public void dispose() {
        super.dispose();
    }

    protected abstract class AssetLoadListener {
        /**
         * Called immediately before assets in {@link AssetService}
         * begin to be loaded.
         */
        protected void onBegin() { }

        /**
         * Called every {@link CMRGDX#render} call as assets
         * are being loaded.
         * @param delta time since last frame
         */
        protected void onUpdate(float delta) { }

        /**
         * Called after every asset has been loaded.
         */
        protected void onFinish() { }
    }
}
