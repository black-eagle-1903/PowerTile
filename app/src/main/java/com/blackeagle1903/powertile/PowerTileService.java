package com.blackeagle1903.powertile;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Quick Settings tile that opens the system power menu. */
public class PowerTileService extends TileService {
    @Override
    public void onStartListening() {
        Tile tile = getQsTile();
        if (tile != null) {
            tile.setState(Tile.STATE_INACTIVE);
            tile.updateTile();
        }
    }

    @Override
    public void onClick() {
        if (!Actions.showPowerMenu(this)) {
            startActivityAndCollapse(Actions.setupIntent(this));
        }
    }
}
