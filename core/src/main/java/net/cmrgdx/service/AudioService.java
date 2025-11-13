package net.cmrgdx.service;

import net.cmrgdx.singleton.Singleton;

public class AudioService {

    private static AudioService instance;
    private AssetService assetService;

    public static void initialize() {
        instance = Singleton.set(new AudioService());
        instance.assetService = Singleton.get(AssetService.class);
        if (instance.assetService == null) {
            throw new IllegalStateException("AudioService must be initialized after AssetService.");
        }
    }

    // TODO: im thinking

}
