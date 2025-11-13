package net.cmr.main.testimplementation;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.I18NBundle;
import com.github.tommyettinger.textra.FWSkinLoader;
import de.eskalon.commons.screen.transition.SlidingTransition;
import de.eskalon.commons.screen.transition.impl.SlidingDirection;
import net.cmrgdx.app.CMRGDX;
import net.cmrgdx.service.AssetService;
import net.cmrgdx.screen.LoadingScreen;
import net.cmrgdx.singleton.Singleton;
import net.cmrgdx.util.factory.ActorFactory;

public class TestApp extends CMRGDX {

    private LoadingScreen loadingScreen;

    @Override
    public void create() {
        setBlockUntilAssetsLoaded(false);

        loadingScreen = new LoadingScreen();
        screenManager.pushScreen(loadingScreen, null);
        loadingScreen.addLoadFinishRunnable(() -> {
            screenManager.pushScreen(new TestScreen(),
                    new SlidingTransition(Singleton.get(SpriteBatch.class), SlidingDirection.DOWN, false, 1f, Interpolation.bounceOut));
        });

        super.create();
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void initializeAssets() {
        // Needed to create TextraTypist actors
        AssetService.getAssetManager().setLoader(Skin.class, new FWSkinLoader(AssetService.getAssetManager().getFileHandleResolver()));

        // Load and handle assets
        AssetService.queueAssetLoad("locale/text", I18NBundle.class, Singleton::set, bundle -> {
            LoadingScreen.setLocale(bundle, "initialLoad", "finishLoad");
        });
        AssetService.queueAssetLoad("ui/skin.json", Skin.class, Singleton::set, skin -> {
            loadingScreen.onSkinLoad(skin);
            ActorFactory.setDefaultFactorySkin(skin);
        });
        AssetService.queueAssetLoad("sprites.atlas", TextureAtlas.class, Singleton::set);
    }
}
