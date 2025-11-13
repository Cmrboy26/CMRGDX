package net.cmrgdx.util.factory;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.I18NBundle;
import com.badlogic.gdx.utils.Null;
import com.github.tommyettinger.textra.TextraButton;
import com.github.tommyettinger.textra.TypingAdapter;
import com.github.tommyettinger.textra.TypingButton;
import com.github.tommyettinger.textra.TypingLabel;
import net.cmrgdx.util.ActorUtils;

import java.util.function.Consumer;

public class TextButtonFactory<B extends Button> extends ButtonFactory<B> {

    public static TextButtonFactory<TextButton> textBuilder() {
        return new TextButtonFactory<>(TextButton::new);
    }

    public static TextButtonFactory<TextraButton> textraButtonBuilder() {
        return new TextButtonFactory<>(TextraButton::new);
    }

    /**
     * @see <a href=https://github.com/tommyettinger/textratypist/wiki/Tokens>TextraTypist Tokens List</a>
     */
    public static TextButtonFactory<TypingButton> typingButtonBuilder() {
        return new TextButtonFactory<>(TypingButton::new);
    }

    /**
     * @see <a href=https://github.com/tommyettinger/textratypist/wiki/Tokens>TextraTypist Tokens List</a>
     */
    public static TextButtonFactory<TypingButton> typingButtonBuilder(TypingAdapter listener) {
        return new TextButtonFactory<>((t, s, n) -> {
            TypingButton typingButton = new TypingButton(t, s, n);
            ((TypingLabel) typingButton.getTextraLabel()).setTypingListener(listener);
            return typingButton;
        });
    }

    /**
     * @see <a href=https://github.com/tommyettinger/textratypist/wiki/Tokens>TextraTypist Tokens List</a>
     */
    public static TextButtonFactory<TypingButton> typingButtonBuilder(Consumer<Long> onCharacter) {
        return typingButtonBuilder(new TypingAdapter() {
            @Override
            public void onChar(long ch) {
                // TODO: Make this take in a character instead
                onCharacter.accept(ch);
            }
        });
    }

    public TextButtonFactory(TextButtonSupplier<B> buttonSupplier) {
        this.buttonSupplier = buttonSupplier;
    }

    private final TextButtonSupplier<B> buttonSupplier;
    private String text = null;
    private float fontSize = 1f;

    public TextButtonFactory<B> text(String text) { this.text = text; return this; }
    /**
     * If using TextraTypist effects, it may be best to
     * format effects like [-Effect] instead of {Effect}
     */
    public TextButtonFactory<B> text(I18NBundle bundle, String key, Object...args) { this.text = bundle.format(key, args); return this; }
    public TextButtonFactory<B> fontSize(float fontSize) { this.fontSize = fontSize; return this; }

    @Override
    public B createMinimalButton() {
        B actor = buttonSupplier.apply(text, skin, styleName);
        if (!(actor instanceof TextButton || actor instanceof TextraButton)) {
            throw new IllegalArgumentException("Label factory supplier yields actor that's non-Label or non-TextraTypist like.");
        }
        ActorUtils.setFontScale(actor, fontSize, text);
        return actor;
    }

    @FunctionalInterface
    public interface TextButtonSupplier<B> {
        B apply(String text, Skin skin, String styleName);
    }

}
