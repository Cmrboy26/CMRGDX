package net.cmrgdx.service;

public class GameAssetLoadedEvent<T> {

    public final String assetPath;
    public final Class<T> assetType;
    public final T asset;

    public GameAssetLoadedEvent(String assetPath, Class<T> assetType, T asset) {
        this.assetPath = assetPath;
        this.assetType = assetType;
        this.asset = asset;
    }

    @Override
    public String toString() {
        return "GameAssetLoaded[\""+assetPath+"\", "+assetType.getName()+"]";
    }
}
