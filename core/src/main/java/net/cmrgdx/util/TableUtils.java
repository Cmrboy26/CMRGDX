package net.cmrgdx.util;

import com.badlogic.gdx.scenes.scene2d.ui.Table;

public class TableUtils {

    public static Table createAlignedTable(int align) {
        Table table = new Table();
        table.setFillParent(true);
        table.align(align);
        return table;
    }

}

