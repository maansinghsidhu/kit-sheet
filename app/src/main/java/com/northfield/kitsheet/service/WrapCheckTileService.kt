package com.northfield.kitsheet.service

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.northfield.kitsheet.R
import com.northfield.kitsheet.data.local.KitSheetPreferences
import com.northfield.kitsheet.widget.KitSheetGlanceWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class WrapCheckTileService : TileService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        serviceScope.launch {
            val prefs = KitSheetPreferences(applicationContext).getSnapshot()
            applyTileState(prefs.isWrapCheckMode)
        }
    }

    override fun onClick() {
        super.onClick()
        serviceScope.launch {
            val isWrapActive = KitSheetPreferences(applicationContext).toggleWrapCheckMode()
            applyTileState(isWrapActive)
            runCatching { KitSheetGlanceWidget.updateAll(applicationContext) }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun applyTileState(isWrapCheckActive: Boolean) {
        val tile = qsTile ?: return
        tile.state = if (isWrapCheckActive) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (isWrapCheckActive) {
                getString(R.string.tile_wrap_active_sub)
            } else {
                getString(R.string.tile_load_in_sub)
            }
        }
        tile.updateTile()
    }
}
