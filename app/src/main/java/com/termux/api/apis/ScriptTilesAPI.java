package com.termux.api.apis;

import android.content.Intent;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

import com.termux.shared.logger.Logger;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Quick Settings tiles that run the .sh scripts found in /sdcard/Ss/ in the background
 * through Termux's RUN_COMMAND service (Termux UI is not opened).
 *
 * Tile N shows the N-th .sh file of the folder (sorted by name, case-insensitive).
 * If there is no such file the tile shows "Empty" and is disabled.
 *
 * Needs in ~/.termux/termux.properties:   allow-external-apps=true
 */
public class ScriptTilesAPI {

    private static final String LOG_TAG = "ScriptTilesAPI";

    public static final String SCRIPT_DIR = "/sdcard/Ss";

    private static final String TERMUX_HOME = "/data/data/com.termux/files/home";
    private static final String TERMUX_BASH = "/data/data/com.termux/files/usr/bin/bash";

    private static File[] listScripts() {
        File[] files = new File(SCRIPT_DIR).listFiles(
                f -> f.isFile() && f.getName().toLowerCase().endsWith(".sh"));
        if (files == null) return new File[0];
        Arrays.sort(files, Comparator.comparing(f -> f.getName().toLowerCase()));
        return files;
    }

    private static String label(File f) {
        String n = f.getName();
        return n.substring(0, n.length() - 3); // strip ".sh"
    }

    public abstract static class BaseTile extends TileService {

        private final int slot;

        protected BaseTile(int slot) {
            this.slot = slot;
        }

        private File script() {
            File[] files = listScripts();
            return slot < files.length ? files[slot] : null;
        }

        private void refresh() {
            Tile tile = getQsTile();
            if (tile == null) return;
            File s = script();
            if (s == null) {
                tile.setLabel("Empty");
                tile.setState(Tile.STATE_UNAVAILABLE);
            } else {
                tile.setLabel(label(s));
                tile.setState(Tile.STATE_INACTIVE);
            }
            tile.updateTile();
        }

        @Override
        public void onTileAdded() {
            refresh();
        }

        @Override
        public void onStartListening() {
            refresh();
        }

        @Override
        public void onClick() {
            File s = script();
            if (s == null) {
                refresh();
                return;
            }

            try {
                Intent i = new Intent("com.termux.RUN_COMMAND");
                i.setClassName("com.termux", "com.termux.app.RunCommandService");
                i.putExtra("com.termux.RUN_COMMAND_PATH", TERMUX_BASH);
                i.putExtra("com.termux.RUN_COMMAND_ARGUMENTS", new String[]{s.getAbsolutePath()});
                i.putExtra("com.termux.RUN_COMMAND_WORKDIR", TERMUX_HOME);
                i.putExtra("com.termux.RUN_COMMAND_BACKGROUND", true);
                startForegroundService(i);
                Toast.makeText(this, "Running " + s.getName(), Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Logger.logStackTraceWithMessage(LOG_TAG, "Failed to run " + s.getAbsolutePath(), e);
                Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    public static class Tile1 extends BaseTile { public Tile1() { super(0); } }
    public static class Tile2 extends BaseTile { public Tile2() { super(1); } }
    public static class Tile3 extends BaseTile { public Tile3() { super(2); } }
    public static class Tile4 extends BaseTile { public Tile4() { super(3); } }
    public static class Tile5 extends BaseTile { public Tile5() { super(4); } }
    public static class Tile6 extends BaseTile { public Tile6() { super(5); } }
    public static class Tile7 extends BaseTile { public Tile7() { super(6); } }
    public static class Tile8 extends BaseTile { public Tile8() { super(7); } }
    public static class Tile9 extends BaseTile { public Tile9() { super(8); } }
    public static class Tile10 extends BaseTile { public Tile10() { super(9); } }
}
