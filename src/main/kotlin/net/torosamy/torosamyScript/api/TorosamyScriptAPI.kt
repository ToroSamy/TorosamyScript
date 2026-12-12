package net.torosamy.torosamyScript.api

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.config.ConfigFile
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyScript.TorosamyScript
import net.torosamy.torosamyScript.pojo.BlockScript
import net.torosamy.torosamyScript.pojo.CommandGroup
import net.torosamy.torosamyScript.utils.ConfigUtil
import org.bukkit.Bukkit

object TorosamyScriptAPI {
    private val commandGroups = HashMap<String, CommandGroup>()

    val leftBlockScripts = HashMap<String, BlockScript>()
    
    val rightBlockScripts = HashMap<String, BlockScript>()
    
    val walkBlockScripts = HashMap<String, BlockScript>()

    var showClickLocation = false
    
    fun loadCommandGroup() {
        commandGroups.clear()
        
        TorosamyCoreAPI.getConfigs(TorosamyScript.instance, listOf("scripts")).values.forEach {
            it.getKeys(false).forEach { name->
                val section = it.getConfigurationSection(name) ?: return@forEach
                commandGroups[name] = CommandGroup(section)
            }
        }

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(
            ConfigUtil.langConfig.loadCommandGroupMessage.replace("%amount%", commandGroups.size.toString())
        ))
    }
    
    fun getCommandGroup(name: String): CommandGroup? {
        return commandGroups[name]
    }
    
    fun getCommandGroupNames(): List<String> {
        return commandGroups.keys.stream().toList()
    }

    fun loadBlockScripts() {
        loadLeftBlockScripts()
        loadRightBlockScripts()
        loadWalkScripts()
    }

    private fun loadLeftBlockScripts() {
        leftBlockScripts.clear()

        val leftClick = ConfigFile(TorosamyScript.instance, "left-click.yml", listOf("trigger")).config

        leftClick.getKeys(false).forEach {
            val section = leftClick.getConfigurationSection(it) ?: return@forEach
            val location = TorosamyCoreAPI.getLocation(section) ?: return@forEach

            leftBlockScripts[it] = BlockScript(CommandGroup(section), location)
        }
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(
            ConfigUtil.langConfig.loadLeftMessage.replace("%amount%", leftBlockScripts.size.toString())
        ))
    }
    
    private fun loadRightBlockScripts() {
        rightBlockScripts.clear()

        val rightClick = ConfigFile(TorosamyScript.instance, "right-click.yml", listOf("trigger")).config

        rightClick.getKeys(false).forEach {
            val section = rightClick.getConfigurationSection(it) ?: return@forEach
            val location = TorosamyCoreAPI.getLocation(section) ?: return@forEach

            rightBlockScripts[it] = BlockScript(CommandGroup(section), location)
        }

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(
            ConfigUtil.langConfig.loadRightMessage.replace("%amount%", rightBlockScripts.size.toString())
        ))
    }
    
    private fun loadWalkScripts() {
        walkBlockScripts.clear()

        val walk = ConfigFile(TorosamyScript.instance, "walk.yml", listOf("trigger")).config

        walk.getKeys(false).forEach {
            val section = walk.getConfigurationSection(it) ?: return@forEach

            val location = TorosamyCoreAPI.getLocation(section) ?: return@forEach

            walkBlockScripts[it] = BlockScript(CommandGroup(section), location)
        }
        
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(
            ConfigUtil.langConfig.loadWalkMessage.replace("%amount%", walkBlockScripts.size.toString())
        ))
    }
}