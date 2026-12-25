package net.torosamy.torosamyScript.api

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyScript.TorosamyScript
import net.torosamy.torosamyScript.pojo.Scripts
import net.torosamy.torosamyScript.scheduler.IntervalTask
import net.torosamy.torosamyScript.utils.ConfigUtil
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.entity.Player

object TorosamyScriptAPI {
    private val SCRIPTS = HashMap<String, Scripts>()

    private val INTERVAL_TASKS = ArrayList<IntervalTask>()

    var showClickLocation = false

    fun loadScripts() {
        SCRIPTS.clear()

        TorosamyCoreAPI.getConfigs(TorosamyScript.instance, listOf("Scripts")).values.forEach {configFile->
            configFile.getKeys(false).forEach { name->
                val scriptSection = configFile.getConfigurationSection(name) ?: return@forEach

                SCRIPTS[name] = Scripts(scriptSection, name)
            }
        }

        val message = ConfigUtil.langConfig.loadScriptsMessage.replace("%amount%", SCRIPTS.size.toString())

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(message))
    }

    fun getScript(name: String): Scripts? {
        return SCRIPTS[name]
    }

//    fun getScripts(type: ScriptType): List<Scripts> {
//        return SCRIPTS.values
//            .filter { it.type(type) }
//            .toList()
//    }

    fun getScriptNames(): List<String> {
        return SCRIPTS.keys.stream().toList()
    }

    fun walkScript(player: Player, to: Location) {
        for (scripts in SCRIPTS.values) {
            if (scripts.walk(to)) {
                scripts.run(player)
            }
        }
    }

    fun rightClickScript(player: Player, location: Location) {
        for (scripts in SCRIPTS.values) {
            if (scripts.rightClick(location)) {
                scripts.run(player)
            }
        }
    }

    fun leftClickScript(player: Player, location: Location) {
        for (scripts in SCRIPTS.values) {
            if (scripts.leftClick(location)) {
                scripts.run(player)
            }
        }
    }

    fun startIntervalScript(player: Player) {
        for (scripts in SCRIPTS.values) {
            if (scripts.interval <= 0) {
                continue
            }

            val task = IntervalTask(player, scripts)

            task.runTaskTimer(TorosamyScript.instance, 0L, 20L)

            INTERVAL_TASKS.add(task)
        }
    }

    fun cancelIntervalScript(player: Player) {
        INTERVAL_TASKS.forEach{
            it.cancel(player)
        }
    }

    fun cancelIntervalScript() {
        INTERVAL_TASKS.forEach {
            it.cancel()
        }
    }
}