package net.cmrgdx.screen;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.I18NBundle;
import com.badlogic.gdx.utils.ObjectSet;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import de.eskalon.commons.screen.ManagedScreen;
import net.cmrgdx.events.DisposeEvent;
import net.cmrgdx.events.Events;
import net.cmrgdx.service.AssetService;
import net.cmrgdx.service.GameAssetLoadedEvent;
import net.cmrgdx.singleton.Singleton;
import net.cmrgdx.util.TableUtils;

public class LoadingScreen extends ManagedScreen {

    public static String initialLoadMessage = "Loading...";
    public static String completedLoadMessage = "Loaded!";

    private ShapeRenderer loadingBarRenderer;
    private Stage stage;
    private int width = 640;
    private int height = 360;
    private Viewport viewport;
    private boolean finishReady = false;
    private boolean assetsLoaded = false;
    protected float timeElapsed = 0;
    private ObjectSet<Runnable> onFinishRunnableList = new ObjectSet<>();

    public LoadingScreen(Skin skin) {
        this();
        onSkinLoad(skin);
    }

    public LoadingScreen() {
        loadingBarRenderer = new ShapeRenderer();
        DisposeEvent.autoDispose(loadingBarRenderer);
        loadingBarRenderer.setAutoShapeType(true);
        viewport = new FitViewport(width, height);
    }

    public void onSkinLoad(Skin skin) {
        SpriteBatch batch = new SpriteBatch();
        stage = new Stage(viewport, batch);
        DisposeEvent.autoDispose(stage);

        Table loadTable = TableUtils.createAlignedTable(Align.top);
        stage.addActor(loadTable);

        Label status = new Label(initialLoadMessage, skin);
        Events.subscribe(e -> {
            status.setText(translateAssetLoad(e));
        }, GameAssetLoadedEvent.class);
        Events.subscribe(e -> {
            status.setText(completedLoadMessage);
            assetsLoaded = true;
        }, AssetService.GameAssetsLoadedEvent.class);
        loadTable.add(status).padTop(5);
    }

    @Override
    public void show() {
        super.show();
    }

    @Override
    public void render(float delta) {
        timeElapsed += delta;
        if (assetsLoaded && (finishReady |= isFinishReady()) && onFinishRunnableList != null) {
            for (Runnable finishRunnable : onFinishRunnableList) {
                finishRunnable.run();
            }
            onFinishRunnableList = null;
        }

        viewport.apply(true);
        if (stage != null) {
            stage.act(delta);
            stage.draw();
        }

        loadingBarRenderer.setProjectionMatrix(viewport.getCamera().combined);
        if (displayBar()) {
            loadingBarRenderer.begin();

            loadingBarRenderer.set(ShapeRenderer.ShapeType.Line);
            loadingBarRenderer.rect(width / 8f, height / 16f,
                    width * (3/4f), height / 16f);
            loadingBarRenderer.set(ShapeRenderer.ShapeType.Filled);
            loadingBarRenderer.rect(width / 8f, height / 16f,
                    AssetService.getLoadingPercent() * width * (3/4f), height / 16f);

            loadingBarRenderer.end();
        }

    }

    @Override
    public void resize(int width, int height) {
        if (width != 0 && height != 0) {
            viewport.update(width, height, true);
        }
    }

    @Override
    public void dispose() { }

    public static void setLocale(I18NBundle bundle, String initialLoadKey, String completedLoadKey) {
        LoadingScreen.initialLoadMessage = bundle.get(initialLoadKey);
        LoadingScreen.completedLoadMessage = bundle.get(completedLoadKey);
    }

    public void addLoadFinishRunnable(Runnable onFinish) {
        if (onFinishRunnableList != null) {
            onFinishRunnableList.add(onFinish);
        }
    }

    protected String translateAssetLoad(GameAssetLoadedEvent<?> assetLoadedEvent) {
        return assetLoadedEvent.assetPath;
    }

    protected boolean displayBar() {
        return true;
    }

    protected boolean isFinishReady() {
        return timeElapsed > 1;
    }

}
