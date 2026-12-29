package net.torosamy.torosamyScript.api

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyScript.TorosamyScript
import net.torosamy.torosamyScript.pojo.Scripts
import net.torosamy.torosamyScript.scheduler.AlignedTask
import net.torosamy.torosamyScript.scheduler.IntervalTask
import net.torosamy.torosamyScript.utils.ConfigUtil
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitTask
import java.util.UUID

object TorosamyScriptAPI {
    private val SCRIPTS = HashMap<String, Scripts>()

    private val INTERVAL_TASKS = HashMap<UUID, MutableList<IntervalTask>>()

    private var alignedTask: BukkitTask? = null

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

        restartIntervalScripts()
        startAlignedTask()
    }

    fun getScript(name: String): Scripts? {
        return SCRIPTS[name]
    }

    fun getScriptNames(): List<String> {
        return SCRIPTS.keys.stream().toList()
    }

    fun walkScript(player: Player, from: Location, to: Location) {
        for (scripts in SCRIPTS.values) {
            if (scripts.walk(from, to)) {
                scripts.run(player)
            }
        }
    }

    fun rightClickScript(player: Player, location: Location): Int {
        var amount = 0
        for (scripts in SCRIPTS.values) {
            if (scripts.rightClick(location)) {
                scripts.run(player)
                amount++
            }
        }
        return amount
    }

    fun leftClickScript(player: Player, location: Location): Int {
        var amount = 0
        for (scripts in SCRIPTS.values) {
            if (scripts.leftClick(location)) {
                scripts.run(player)
                amount++
            }
        }
        return amount
    }

    fun startIntervalScript(player: Player) {
        cancelIntervalScript(player)

        val tasks = ArrayList<IntervalTask>()

        for (scripts in SCRIPTS.values) {
            if (scripts.interval <= 0) {
                continue
            }

            val task = IntervalTask(player, scripts)

            task.runTaskTimer(TorosamyScript.instance, 0L, 20L)

            tasks.add(task)
        }

        if (tasks.isNotEmpty()) {
            INTERVAL_TASKS[player.uniqueId] = tasks
        }
    }

    fun cancelIntervalScript(player: Player) {
        val tasks = INTERVAL_TASKS.remove(player.uniqueId) ?: return
        tasks.forEach {
            it.cancel()
        }
    }

    fun cancelIntervalScript() {
        INTERVAL_TASKS.values.forEach { tasks ->
            tasks.forEach {
                it.cancel()
            }
        }
        INTERVAL_TASKS.clear()
    }

    fun restartIntervalScripts() {
        cancelIntervalScript()

        for (player in Bukkit.getOnlinePlayers()) {
            startIntervalScript(player)
        }
    }



    fun startAlignedTask() {
        stopAlignedTask()

        val alignedScripts = SCRIPTS.values.filter { it.aligned != null }

        if (alignedScripts.isEmpty()) {
            return
        }

        alignedTask = AlignedTask(alignedScripts).runTaskTimer(
            TorosamyScript.instance,
            20L,
            20L
        )
    }

    fun stopAlignedTask() {
        alignedTask?.cancel()
        alignedTask = null
    }
}