package net.torosamy.torosamyScript.pojo

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyScript.TorosamyScript
import org.bukkit.Location
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.entity.Player
import kotlin.math.abs

class Scripts {
    private val commands = ArrayList<String>()

    private val denyCommands = HashMap<String, List<String>>()

    private val holders = HashMap<String, String>()

    val name: String

    val aligned: AlignedType?

    private val rightClickLocation: Location?

    private val leftClickLocation: Location?

    private val walkLocation: Location?

    val interval: Int

    private var lastTriggeredTime: Long = System.currentTimeMillis()

    constructor(config: ConfigurationSection, name: String) {
        this.name = name

        commands.addAll(config.getStringList("commands"))
        interval = config.getInt("interval", -1)

        rightClickLocation = TorosamyCoreAPI.getLocation(config.getConfigurationSection("rightClickLocation"))
        leftClickLocation = TorosamyCoreAPI.getLocation(config.getConfigurationSection("leftClickLocation"))
        walkLocation = TorosamyCoreAPI.getLocation(config.getConfigurationSection("walkLocation"))

        config.getConfigurationSection("denyCommands")?.getKeys(false)?.forEach {
            denyCommands[it] = config.getStringList("denyCommands.$it")
        }
        config.getConfigurationSection("holders")?.getKeys(false)?.forEach {
            val value = config.getString("holders.$it", null) ?: return@forEach
            holders[it] = value
        }

        val alignedName = config.getString("aligned", null)

        aligned = alignedName?.let { value ->
            try {
                AlignedType.valueOf(value)
            } catch (_: IllegalArgumentException) {
                TorosamyScript.instance.logger.warning("脚本 $name 的 aligned 配置项 $value 无效，已忽略")
                null
            }
        }
    }

    fun needAlignedTrigger(now: Long): Boolean {
        val alignedType = aligned ?: return false
        return lastTriggeredTime < alignedType.currentPeriodStart(now)
    }

    fun markTriggered(now: Long) {
        lastTriggeredTime = now
    }

    fun run() {
        TorosamyCoreAPI.runScripts(null, commands, denyCommands, holders)
    }

    fun run(player: Player) {
        TorosamyCoreAPI.runScripts(player, commands, denyCommands, holders)
    }

    fun walk(location: Location) : Boolean {
        if (walkLocation == null || walkLocation.world == null || location.world == null) return false

        if (location.world.name != walkLocation.world.name) {
            return false
        }

        if (abs(location.x - walkLocation.x) > 0.15) {
            return false
        }

        if (abs(location.z - walkLocation.z) > 0.15) {
            return false
        }

        return true
    }

    fun leftClick(location: Location) : Boolean {
        return click(true, location)
    }

    fun rightClick(location: Location) : Boolean {
        return click(false, location)
    }

    private fun click(isLeft: Boolean, targetLocation: Location) : Boolean {
        val location = if (isLeft) leftClickLocation else rightClickLocation

        if (location == null || location.world == null) return false

        if (targetLocation.world == null) return false

        if (targetLocation.world.name != location.world.name) {
            return false
        }

        if (targetLocation.x.toInt() != location.x.toInt()) {
            return false
        }

        if (targetLocation.y.toInt() != location.y.toInt()) {
            return false
        }

        if (targetLocation.z.toInt() != location.z.toInt()) {
            return false
        }
        return true
    }
}