package net.torosamy.torosamyScript.listener

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyScript.api.TorosamyScriptAPI
import net.torosamy.torosamyScript.utils.ConfigUtil
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent

class JoinEventListener : Listener {
    @EventHandler
    fun playerOnJoin(event: PlayerJoinEvent) {
        TorosamyScriptAPI.startIntervalScript(event.player)

        if (ConfigUtil.mainConfig.joinEvent.enabled) {
            TorosamyCoreAPI.runScripts(event.player, ConfigUtil.mainConfig.joinEvent.actions)
        }
    }
}