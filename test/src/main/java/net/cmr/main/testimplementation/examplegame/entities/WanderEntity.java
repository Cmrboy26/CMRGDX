package net.cmr.main.testimplementation.examplegame.entities;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.github.tommyettinger.textra.Font;
import net.cmrgdx.screen.SuppliedScreen;
import net.cmr.main.testimplementation.TestApp;

public class WanderEntity extends Entity implements Renderable {

    private transient TextureAtlas.AtlasRegion texture;
    private transient Font font;

    private transient float timeSinceDirectionChange = 0;
    private float speed = 50;

    public WanderEntity() {
        super();
    }

    @Override
    public void renderInit(SuppliedScreen<TestApp> gameScreen) {
        texture = gameScreen.atlas.findRegion("basketball");
        font = gameScreen.skin.get(Font.class);
    }

    @Override
    public void render(Batch batch) {
        font.drawText(batch, "ENEMY!", getReadOnlyPosition().x + 25, getReadOnlyPosition().y + 50);
        batch.draw(texture, getReadOnlyPosition().x, getReadOnlyPosition().y, 50, 50);
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if (isCoreSide()) {
            timeSinceDirectionChange += delta;
            if (timeSinceDirectionChange > 2) {
                timeSinceDirectionChange -= 2;
                double x = 2 * Math.random() - 1;
                double y = 2 * Math.random() - 1;
                Vector2 velocity = new Vector2((float) x, (float) y).scl(speed);
                setVelocity(velocity, true);
            }
        }
    }
}
