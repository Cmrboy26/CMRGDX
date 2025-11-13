package net.cmr.main.testimplementation.examplegame.entities;

import com.badlogic.gdx.graphics.g2d.Batch;
import net.cmrgdx.screen.SuppliedScreen;
import net.cmr.main.testimplementation.TestApp;

public interface Renderable {

    void renderInit(SuppliedScreen<TestApp> gameScreen);
    void render(Batch batch);

}
