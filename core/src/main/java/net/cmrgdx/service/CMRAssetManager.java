package net.cmrgdx.service;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.utils.Logger;
import net.cmrgdx.events.Events;

/**
 * Extension of the {@link AssetManager} where when
 * an asset is loaded, {@link Events#fire} is called
 * with a {@link GameAssetLoadedEvent} storing
 * the specified asset.
 */
public class CMRAssetManager extends AssetManager {

    public CMRAssetManager() {
        setLogger(new Logger("CMRAssetManager", Logger.ERROR));
    }

    @Override
    protected <T> void addAsset(String fileName, Class<T> type, T asset) {
        super.addAsset(fileName, type, asset);
        Events.fire(new GameAssetLoadedEvent<>(fileName, type, asset));
    }
}
