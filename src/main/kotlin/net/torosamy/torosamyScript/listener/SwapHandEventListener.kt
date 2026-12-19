package net.torosamy.torosamyScript.listener

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyScript.utils.ConfigUtil
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerSwapHandItemsEvent

class SwapHandEventListener : Listener {
    @EventHandler
    fun playerOnQuit(event: PlayerSwapHandItemsEvent) {
        if (!ConfigUtil.mainConfig.swapHandEvent.enabled) return

        TorosamyCoreAPI.runScripts(event.player, ConfigUtil.mainConfig.swapHandEvent.actions)
    }
}