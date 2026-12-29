package net.torosamy.torosamyScript.listener

import net.torosamy.torosamyScript.api.TorosamyScriptAPI
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action.LEFT_CLICK_BLOCK
import org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.inventory.EquipmentSlot

class TriggerScriptListener : Listener {
    @EventHandler
    fun onPlayerInteractEvent(event: PlayerInteractEvent) {
        if (event.hand != EquipmentSlot.HAND) return
        
        val clickedBlock = event.clickedBlock ?: return
        
        val blockLocation = clickedBlock.location
        
        if (TorosamyScriptAPI.showClickLocation && event.player.isOp) {
            Bukkit.getConsoleSender().sendMessage(blockLocation.x.toInt().toString() + ", " +blockLocation.y.toInt() + ", " + blockLocation.z.toInt())
        }

        if (event.action == LEFT_CLICK_BLOCK && TorosamyScriptAPI.leftClickScript(event.player, blockLocation) > 0) {
            event.isCancelled = true
        }


        if (event.action == RIGHT_CLICK_BLOCK && TorosamyScriptAPI.rightClickScript(event.player, blockLocation) > 0) {
            event.isCancelled = true
        }
    }

    @EventHandler
    fun onPlayerMoveEvent(event: PlayerMoveEvent) {
        TorosamyScriptAPI.walkScript(event.player, event.from, event.to)
    }
}