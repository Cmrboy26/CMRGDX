package net.cmr.main.testimplementation;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import de.eskalon.commons.screen.transition.SlidingTransition;
import de.eskalon.commons.screen.transition.impl.SlidingDirection;
import net.cmrgdx.screen.SuppliedScreen;
import net.cmr.main.testimplementation.examplegame.ExampleGameScreen;
import net.cmr.main.testimplementation.testgame.TestGameCoreScreen;
import net.cmrgdx.util.StageContainer;
import net.cmrgdx.util.factory.ImageFactory;
import net.cmrgdx.util.factory.LabelFactory;
import net.cmrgdx.util.factory.TextButtonFactory;

public class TestScreen extends SuppliedScreen<TestApp> {

    public TestScreen() {
        super(TestApp.class, StageContainer.createExtend(640, 360));
    }

    @Override
    public void show() {
        super.show();
        Table centerTable = stagec.addAlignedTable(Align.center);

        ImageFactory.builder(new TextureRegionDrawable(atlas.findRegion("basketball")))
            .insert(centerTable).pad(10).size(100).colspan(2).row();

        LabelFactory.typingBuilder().text(bundle, "title", "{WAIT=0}{SHRINK}", "{WAIT=0.5}{WAVE=.2}", "{ENDWAVE}{ENDSHRINK}").fontSize(3f).align(Align.center).onClick((e) -> {
            System.out.println("Clicked!");
        }).insert(centerTable).growX().colspan(2).row();

        TextButtonFactory.typingButtonBuilder((c) -> {

        }).text(bundle, "play", "{WAIT=0.5}{JUMP=0.5}{HEARTBEAT}{RAINBOW}{WIND}", "{ENDWIND}{ENDRAINBOW}{ENDHEARTBEAT}{ENDJUMP}").fontSize(2f).pad(5).padHor(40).onClick((e) -> {
            cmrgdx.getScreenManager().pushScreen(new TestGame(), new SlidingTransition(batch, SlidingDirection.LEFT, true, 1f, Interpolation.elasticIn));
        }).insert(centerTable).pad(10).colspan(2).row();

        TextButtonFactory.typingButtonBuilder().text(bundle, "playTestCore", "{WAIT=1}{JUMP=0.5}{HEARTBEAT}{RAINBOW}{WIND}", "{ENDWIND}{ENDRAINBOW}{ENDHEARTBEAT}{ENDJUMP}").fontSize(2f).pad(5).padHor(40).onClick((e) -> {
            cmrgdx.getScreenManager().pushScreen(new TestGameCoreScreen(false), new SlidingTransition(batch, SlidingDirection.LEFT, true, 1f, Interpolation.elasticIn));
        }).insert(centerTable).pad(10);

        TextButtonFactory.typingButtonBuilder().text(bundle, "playTestCoreHost", "{WAIT=1}{JUMP=0.5}{HEARTBEAT}{RAINBOW}{WIND}", "{ENDWIND}{ENDRAINBOW}{ENDHEARTBEAT}{ENDJUMP}").fontSize(2f).pad(5).padHor(40).onClick((e) -> {
            cmrgdx.getScreenManager().pushScreen(new TestGameCoreScreen(true), new SlidingTransition(batch, SlidingDirection.LEFT, true, 1f, Interpolation.elasticIn));
        }).insert(centerTable).pad(10).row();

        TextButtonFactory.typingButtonBuilder().text(bundle, "playTestExampleHost", "{WAIT=1.5}{JUMP=0.5}{HEARTBEAT}{RAINBOW}{WIND}", "{ENDWIND}{ENDRAINBOW}{ENDHEARTBEAT}{ENDJUMP}").fontSize(2f).pad(5).padHor(40).onClick((e) -> {
            cmrgdx.getScreenManager().pushScreen(new ExampleGameScreen(true, true), new SlidingTransition(batch, SlidingDirection.LEFT, true, 1f, Interpolation.elasticIn));
        }).insert(centerTable).pad(10).colspan(2).row();

        TextButtonFactory.typingButtonBuilder().text(bundle, "playTestExampleOnlinePlay", "{WAIT=2}{JUMP=0.5}{HEARTBEAT}{RAINBOW}{WIND}", "{ENDWIND}{ENDRAINBOW}{ENDHEARTBEAT}{ENDJUMP}").fontSize(2f).pad(5).padHor(40).onClick((e) -> {
            cmrgdx.getScreenManager().pushScreen(new ExampleGameScreen(false, false), new SlidingTransition(batch, SlidingDirection.LEFT, true, 1f, Interpolation.elasticIn));
        }).insert(centerTable).pad(10);

        TextButtonFactory.typingButtonBuilder().text(bundle, "playTestExampleOnlineHost", "{WAIT=2}{JUMP=0.5}{HEARTBEAT}{RAINBOW}{WIND}", "{ENDWIND}{ENDRAINBOW}{ENDHEARTBEAT}{ENDJUMP}").fontSize(2f).pad(5).padHor(40).onClick((e) -> {
            cmrgdx.getScreenManager().pushScreen(new ExampleGameScreen(false, true), new SlidingTransition(batch, SlidingDirection.LEFT, true, 1f, Interpolation.elasticIn));
        }).insert(centerTable).pad(10).row();

    }

    @Override
    public void render(float delta) {
        super.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
    }

    @Override
    public void dispose() {

    }
}
