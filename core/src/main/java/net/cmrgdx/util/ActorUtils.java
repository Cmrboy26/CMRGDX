package net.cmrgdx.util;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Layout;
import com.badlogic.gdx.utils.Null;
import com.github.tommyettinger.textra.TextraButton;
import com.github.tommyettinger.textra.TextraLabel;

public class ActorUtils {

    public static Label label(String text, Skin skin, float fontSize, int align, String...styleName) {
        Label label;
        if (styleName == null || styleName.length == 0) {
            label = new Label(text, skin);
        } else {
            label = new Label(text, skin, styleName[0]);
        }
        label.setFontScale(fontSize);
        label.setAlignment(align);
        return label;
    }

    public static TextButton button(String text, Skin skin, float fontSize, @Null String styleName, Runnable onClick) {
        TextButton button;
        if (styleName != null) {
            button = new TextButton(text, skin, styleName);
        } else {
            button = new TextButton(text, skin);
        }

        button.getLabel().setFontScale(fontSize);
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                onClick.run();
            }
        });
        return button;
    }

    public static boolean overlaps(Actor actor1, Actor actor2) {
        Rectangle rect1 = new Rectangle(actor1.getX(), actor1.getY(), actor1.getWidth(), actor1.getHeight());
        Rectangle rect2 = new Rectangle(actor2.getX(), actor2.getY(), actor2.getWidth(), actor2.getHeight());
        return rect1.overlaps(rect2);
    }

    /**
     * Inserts the actor into a container and enables transform,
     * which allows objects like the {@link Label} to be resizable
     * with actions.
     * @param actor actor to containerize
     * @param resize whether or not to set the size of the container
     *               to the preferred size of {@link Layout} actors. If the actor
     *               does not implement {@link Layout}, then the size
     *               of the container will be set to the size of the
     *               actor.
     * @return a container housing the actor.
     * @param <T> actor type
     */
    public static <T extends Actor> Container<T> containerize(T actor, boolean resize) {
        Container<T> container = new Container<>(actor);
        container.setTransform(true);
        if (resize) {
            if (actor instanceof Layout) {
                Layout layout = (Layout) actor;
                container.setSize(layout.getPrefWidth(), layout.getPrefHeight());
            } else {
                container.setSize(actor.getWidth(), actor.getHeight());
            }
        }
        return container;
    }

    public static String textraFontScale(String text, float fontScale) {
        if (fontScale == 1) {
            return text;
        }
        return String.format("[%%%s]%s", fontScale * 100, text);
    }

    public static void setFontScale(Actor actor, float fontScale, String text) {
        if (fontScale == 1) {
            return;
        }
        if (actor instanceof Label) {
            Label label = (Label) actor;
            label.setFontScale(fontScale);
        } else if (actor instanceof TextraLabel) {
            TextraLabel label = (TextraLabel) actor;
            String newText = String.format("[%%%s]%s", fontScale * 100, text);
            label.setText(newText);
        } else if (actor instanceof TextButton) {
            TextButton button = (TextButton) actor;
            button.getLabel().setFontScale(fontScale);
        } else if (actor instanceof TextraButton) {
            TextraButton button = (TextraButton) actor;
            String newText = String.format("[%%%s]%s", fontScale * 100, text);
            button.setText(newText);
        }
    }

}
