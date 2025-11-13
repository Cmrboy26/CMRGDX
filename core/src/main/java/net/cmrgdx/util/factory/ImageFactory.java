package net.cmrgdx.util.factory;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;

/**
 * Note: if you're creating a drawable from a TextureRegion, make sure that your filter
 * is NOT SET to anything MipMap related unless you know what you're doing. This
 * may cause black textures to be displayed.
 */
public class ImageFactory extends ActorFactory<Image> {

    public static ImageFactory builder() {
        return new ImageFactory();
    }

    public static ImageFactory builder(Drawable drawable) {
        return new ImageFactory().drawable(drawable);
    }

    public static ImageFactory builder(Sprite sprite) {
        return new ImageFactory().drawable(sprite);
    }

    private Scaling scaling = Scaling.stretch;
    private Drawable drawable = null;
    private int align = Align.center;

    public ImageFactory scaling(Scaling scaling) { this.scaling = scaling; return this; }
    public ImageFactory drawable(Drawable drawable) { this.drawable = drawable; return this; }
    public ImageFactory drawable(Sprite sprite) { this.drawable = new TextureRegionDrawable(sprite); return this; }
    public ImageFactory drawable(Skin skin, String drawableName) { this.drawable = skin.getDrawable(drawableName); return this; }
    public ImageFactory align(int align) { this.align = align; return this; }

    @Override
    protected Image create() {
        return new Image(drawable, scaling, align);
    }
}
