package com.blackeagle1903.powertile;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Quick Settings tile that turns the screen off. */
public class SleepTileService extends TileService {
    @Override
    public void onStartListening() {
        Actions.restoreTimeout(this);
        Tile tile = getQsTile();
        if (tile != null) {
            tile.setState(Tile.STATE_INACTIVE);
            tile.updateTile();
        }
    }

    @Override
    public void onClick() {
        if (!Actions.sleepNow(this)) {
            startActivityAndCollapse(Actions.setupIntent(this));
        }
    }
}
