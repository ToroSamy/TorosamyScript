package net.torosamy.torosamyScript.pojo

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.entity.Player
import kotlin.collections.set

open class CommandGroup {
    private val commands = ArrayList<String>()

    private val denyCommands = HashMap<String, List<String>>()

    private val holders = HashMap<String, String>()
    
    constructor(config: ConfigurationSection) {
        commands.addAll(config.getStringList("commands"))
        config.getConfigurationSection("denyCommands")?.getKeys(false)?.forEach {
            denyCommands[it] = config.getStringList("denyCommands.$it")
        }
        config.getConfigurationSection("holders")?.getKeys(false)?.forEach {
            val value = config.getString("holders.$it", null) ?: return@forEach
            holders[it] = value
        }
    }
    fun runCommands() {
        TorosamyCoreAPI.runScripts(null, commands, denyCommands, holders)
    }

    fun runCommands(player: Player) {
        TorosamyCoreAPI.runScripts(player, commands, denyCommands, holders)
    }
}