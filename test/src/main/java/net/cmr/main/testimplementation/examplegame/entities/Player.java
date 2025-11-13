package net.cmr.main.testimplementation.examplegame.entities;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.github.tommyettinger.textra.Font;
import net.cmrgdx.screen.SuppliedScreen;
import net.cmr.main.testimplementation.TestApp;

public class Player extends Entity implements Renderable {

    private transient TextureAtlas.AtlasRegion texture;
    private transient Font font;

    private float speed = 50;
    private String name;

    public Player(String name) {
        super();
        this.name = name;
    }

    private Player() { super(); }

    public void setInput(float x, float y) {
        setVelocity(new Vector2(x * speed, y * speed), true);
    }

    @Override
    public void renderInit(SuppliedScreen<TestApp> gameScreen) {
        texture = gameScreen.atlas.findRegion("zombie");
        font = gameScreen.skin.get(Font.class);
    }

    @Override
    public void render(Batch batch) {
        font.drawText(batch, name, getReadOnlyPosition().x + 25, getReadOnlyPosition().y + 50);
        batch.draw(texture, getReadOnlyPosition().x, getReadOnlyPosition().y, 50, 50);
    }

}
