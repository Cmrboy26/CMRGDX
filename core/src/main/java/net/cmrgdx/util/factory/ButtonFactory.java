package net.cmrgdx.util.factory;

import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Null;
import com.github.tommyettinger.textra.TextraButton;
import com.github.tommyettinger.textra.TypingButton;
import com.github.tommyettinger.textra.TypingLabel;


public class ButtonFactory<B extends Button> extends ActorFactory<B> {

    public static ButtonFactory<Button> builder() {
        return new ButtonFactory<>();
    }

    public static ButtonFactory<ImageButton> imageBuilder() {
        return new ButtonFactory<ImageButton>() {
            @Override
            public Button createMinimalButton() {
                return new ImageButton(skin, styleName);
            }
        };
    }

    public static ButtonFactory<ImageButton> imageBuilder(@Null Drawable imageUp, @Null Drawable imageDown, @Null Drawable imageChecked) {
        return new ButtonFactory<ImageButton>() {
            @Override
            public Button createMinimalButton() {
                return new ImageButton(imageUp, imageDown, imageChecked);
            }
        };
    }

    protected Skin skin;
    protected String styleName = "default";

    private boolean disabled = false;
    private boolean checked = false;
    private ButtonGroup<B> group;
    private int align = Align.center;
    private float padLeft = 0, padRight = 0, padTop = 0, padBottom = 0;

    public ButtonFactory() {
        skin = ActorFactory.defaultSkin;
    }

    public ButtonFactory<B> skin(Skin skin) { this.skin = skin; return this; }
    public ButtonFactory<B> style(String styleName) { this.styleName = styleName; return this; }

    public ButtonFactory<B> disabled(boolean disabled) { this.disabled = disabled; return this; }
    public ButtonFactory<B> group(ButtonGroup<B> group) { this.group = group; return this; }
    public ButtonFactory<B> checked(boolean checked) { this.checked = checked; return this; }
    public ButtonFactory<B> align(int align) { this.align = align; return this; }
    public ButtonFactory<B> pad(float top, float left, float bottom, float right) {
        padTop += top;
        padLeft += left;
        padBottom += bottom;
        padRight += right;
        return this;
    }
    public ButtonFactory<B> pad(float amount) {
        padTop += amount;
        padLeft += amount;
        padBottom += amount;
        padRight += amount;
        return this;
    }
    public ButtonFactory<B> padVer(float amount) {
        padTop += amount;
        padBottom += amount;
        return this;
    }
    public ButtonFactory<B> padHor(float amount) {
        padLeft += amount;
        padRight += amount;
        return this;
    }

    /**
     * Must return the type specified in ButtonFactory generic.
     * @return
     */
    public Button createMinimalButton() {
        return new Button(skin, styleName);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected B create() {
        B button = (B) createMinimalButton();
        button.align(align);
        button.setChecked(checked);
        button.setDisabled(disabled);
        button.pad(padTop, padLeft, padBottom, padRight);
        if (group != null) {
            group.add(button);
        }
        return button;
    }
}
