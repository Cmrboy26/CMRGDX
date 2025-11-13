package net.cmrgdx.util.factory;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.I18NBundle;
import com.github.tommyettinger.textra.TextraLabel;
import com.github.tommyettinger.textra.TypingAdapter;
import com.github.tommyettinger.textra.TypingLabel;
import net.cmrgdx.util.ActorUtils;

public class LabelFactory<L extends Actor> extends ActorFactory<L> {

    public static LabelFactory<Label> builder() {
        return new LabelFactory<>(Label::new);
    }
    public static LabelFactory<TextraLabel> textraBuilder() {
        return new LabelFactory<>(TextraLabel::new);
    }
    public static LabelFactory<TypingLabel> typingBuilder(TypingAdapter listener) {
        return new LabelFactory<>((t, s, n) -> {
            TypingLabel typingLabel = new TypingLabel(t, s, n);
            typingLabel.setTypingListener(listener);
            return typingLabel;
        });
    }

    /**
     * @see <a href=https://github.com/tommyettinger/textratypist/wiki/Tokens>TextraTypist Tokens List</a>
     */
    public static LabelFactory<TypingLabel> typingBuilder() {
        return new LabelFactory<>(TypingLabel::new);
    }

    private final LabelSupplier<L> labelSupplier;
    private Skin skin = null;
    private String styleName = "default";
    private String text = null;
    private float fontScale = 1;
    private int align = Align.left;
    private boolean wrap = false;

    private LabelFactory(LabelSupplier<L> labelSupplier) {
        this.labelSupplier = labelSupplier;
        skin = ActorFactory.defaultSkin;
    }

    public LabelFactory<L> skin(Skin skin) { this.skin = skin; return this; }
    public LabelFactory<L> style(String styleName) { this.styleName = styleName; return this; }
    public LabelFactory<L> text(String text) { this.text = text; return this; }

    /**
     * If using TextraTypist effects, it may be best to
     * format effects like [-Effect] instead of {Effect}
     */
    public LabelFactory<L> text(I18NBundle bundle, String key, Object...args) { this.text = bundle.format(key, args); return this; }

    /**
     * NOTE: With textra/typing labels, the font scale will RESET if you change the
     * internal text. If you intend to change text later, refer to
     * {@link ActorUtils#textraFontScale(String, float)}.
     */
    public LabelFactory<L> fontSize(float fontScale) { this.fontScale = fontScale; return this; }
    public LabelFactory<L> align(int align) { this.align = align; return this; }
    public LabelFactory<L> wrap(boolean wrap) { this.wrap = wrap; return this; }

    @Override
    protected L create() {
        L actor = labelSupplier.apply(text, skin, styleName);
        if (!(actor instanceof Label || actor instanceof TextraLabel)) {
            throw new IllegalArgumentException("Label factory supplier yields actor that's non-Label or non-TextraTypist like.");
        }
        if (actor instanceof Label) {
            Label label = (Label) actor;
            label.setAlignment(align);
            label.setWrap(wrap);
        } else {
            TextraLabel textraLabel = (TextraLabel) actor;
            textraLabel.setAlignment(align);
            textraLabel.setWrap(wrap);
        }
        ActorUtils.setFontScale(actor, fontScale, text);
        return actor;
    }

    @FunctionalInterface
    public interface LabelSupplier<L> {
        L apply(String text, Skin skin, String styleName);
    }

}
