package net.cmrgdx.service;

import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.AssetLoader;
import com.badlogic.gdx.graphics.Texture;
import net.cmrgdx.events.*;
import net.cmrgdx.singleton.Singleton;

import java.util.Optional;
import java.util.function.Consumer;

public class AssetService {

    private static AssetService instance;
    private AssetManager assetManager;
    private boolean loaded = false;

    public static void initialize() {
        instance = Singleton.set(new AssetService());
        instance.assetManager = new CMRAssetManager();
        Texture.setAssetManager(instance.assetManager);
        DisposeEvent.autoDispose(instance.assetManager);
    }

    public static <T, P extends AssetLoaderParameters<T>> void setAssetLoader(Class<T> clazz, AssetLoader<T, P> assetLoader) {
        instance.assetManager.setLoader(clazz, assetLoader);
    }

    public static <T> void queueAssetLoad(String assetPath, Class<T> assetType) {
        if (instance == null) {
            throw new IllegalStateException("Context not found");
        }
        instance.assetManager.load(assetPath, assetType);
    }

    public static <T> void queueAssetLoad(String assetPath, Class<T> assetType, Consumer<T>...onLoad) {
        if (instance == null) {
            throw new IllegalStateException("Context not found");
        }
        instance.assetManager.load(assetPath, assetType);
        if (onLoad != null) {
            onAssetLoad(assetPath, assetType, onLoad);
        }
    }

    public static <T> void queueAssetLoad(String assetPath, Class<T> assetType, AssetLoaderParameters<T> params) {
        queueAssetLoad(assetPath, assetType, params);
    }

    public static <T> void queueAssetLoad(String assetPath, Class<T> assetType, AssetLoaderParameters<T> params, Consumer<T>...onLoad) {
        if (instance == null) {
            throw new IllegalStateException("Context not found");
        }
        instance.assetManager.load(assetPath, assetType, params);
        if (onLoad != null) {
            onAssetLoad(assetPath, assetType, onLoad);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> void onAssetLoad(String assetPath, Class<T> assetType, Consumer<T>...onLoad) {
        Events.subscribe(new CompletableCmrEventListener<GameAssetLoadedEvent>(GameAssetLoadedEvent.class) {
            @Override
            public void apply(GameAssetLoadedEvent event) {
                if (event.assetPath.equals(assetPath) && event.assetType.equals(assetType)) {
                    for (Consumer<T> onLoadAction : onLoad) {
                        onLoadAction.accept((T) event.asset);
                    }
                    setComplete(true);
                }
            }
        }, GameAssetLoadedEvent.class);
    }

    public static boolean isLoaded(String assetPath) {
        return instance.assetManager.isLoaded(assetPath);
    }

    public static <T> Optional<T> getAssetIfLoaded(String assetPath, Class<T> clazz) {
        if (!isLoaded(assetPath)) {
            return Optional.empty();
        }
        return Optional.of(instance.assetManager.get(assetPath, clazz));
    }

    public static boolean update() {
        return update(-1);
    }

    public static boolean update(int millis) {
        if (instance == null) {
            throw new IllegalStateException("Context not found");
        }
        if (instance.loaded) {
            return true;
        }

        boolean finished = false;
        if (millis <= 0) {
            finished = instance.assetManager.update();
        } else {
            finished = instance.assetManager.update(millis);
        }

        if (finished) {
            instance.finishLoad();
        }
        return finished;
    }

    /**
     * Begins loading the queued assets.
     * @param blockLoad if true will block program until all assets are loaded.
     *                  Otherwise, {@link AssetService#update()} needs to be repeatedly
     *                  called to load new assets.
     */
    public void beginLoadInternal(boolean blockLoad) {
        Events.fire(new GameAssetsPreLoadEvent());
        if (blockLoad) {
            assetManager.finishLoading();
            finishLoad();
        }
    }

    private void finishLoad() {
        Events.fire(new GameAssetsLoadedEvent());
        instance.loaded = true;
    }

    /**
     * Utility method to load GameAssets without needing an @Inject annotation
     * @see AssetService#beginLoadInternal
     */
    public static void beginLoad(boolean blockLoad) {
        instance.beginLoadInternal(blockLoad);
    }

    public static float getLoadingPercent() {
        return instance.assetManager.getProgress();
    }

    public static AssetManager getAssetManager() {
        return instance.assetManager;
    }

    /**
     * Event class dispatched when all game assets have been successfully loaded
     */
    public static class GameAssetsLoadedEvent { }

    /**
     * Event class dispatched immediately prior to the {@link AssetService#beginLoad(boolean)}
     * call. Useful for queueing assets to be loaded with {@link AssetService#queueAssetLoad(String, Class)}
     * or adding new asset loaders with {@link AssetService#setAssetLoader(Class, AssetLoader)}.
     */
    public static class GameAssetsPreLoadEvent { }

}
