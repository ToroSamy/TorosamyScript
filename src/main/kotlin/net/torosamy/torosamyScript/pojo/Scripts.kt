package net.torosamy.torosamyScript.pojo

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.script.ScriptOption
import net.torosamy.torosamyScript.TorosamyScript
import net.torosamy.torosamyScript.utils.ConfigUtil
import org.bukkit.Location
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.entity.Player
import kotlin.math.abs

class Scripts : ScriptOption{
    companion object {
        private const val DEFAULT_WALK_TOLERANCE = 0.35

        private const val EPSILON = 1e-9
    }
    private val rightClickLocation: Location?

    private val leftClickLocation: Location?

    private val walkLocation: Location?

    private var lastTriggeredTime: Long = System.currentTimeMillis()

    val interval: Int

    val aligned: AlignedType?

    constructor(config: ConfigurationSection, name: String) : super(config, name) {
        interval = config.getInt("interval", -1)

        rightClickLocation = TorosamyCoreAPI.getLocation(config.getConfigurationSection("rightClickLocation"))
        leftClickLocation = TorosamyCoreAPI.getLocation(config.getConfigurationSection("leftClickLocation"))
        walkLocation = TorosamyCoreAPI.getLocation(config.getConfigurationSection("walkLocation"))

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


    fun walk(from: Location, to: Location) : Boolean {
        val target = walkLocation ?: return false
        val world = target.world ?: return false

        if (from.world?.name != world.name || to.world?.name != world.name) {
            return false
        }

        // 已经在区域内移动时不重复触发，离开后重新进入才会再次触发
        if (isInWalkArea(from)) {
            return false
        }

        if (isInWalkArea(to)) {
            return true
        }

        // 高速移动时单 tick 的位移可能直接跨过整个区域
        return crossesWalkArea(from, to)
    }

    private fun isInWalkArea(location: Location) : Boolean {
        val target = walkLocation ?: return false
        val world = target.world ?: return false

        if (location.world?.name != world.name) {
            return false
        }

        val tolerance = walkTolerance()

        return abs(location.x - target.x) <= tolerance && abs(location.z - target.z) <= tolerance
    }

    private fun crossesWalkArea(from: Location, to: Location) : Boolean {
        val target = walkLocation ?: return false
        val tolerance = walkTolerance()

        val minX = target.x - tolerance
        val maxX = target.x + tolerance
        val minZ = target.z - tolerance
        val maxZ = target.z + tolerance

        var tMin = 0.0
        var tMax = 1.0

        val dx = to.x - from.x
        if (abs(dx) < EPSILON) {
            if (from.x < minX || from.x > maxX) return false
        } else {
            val t1 = (minX - from.x) / dx
            val t2 = (maxX - from.x) / dx
            tMin = maxOf(tMin, minOf(t1, t2))
            tMax = minOf(tMax, maxOf(t1, t2))
            if (tMin > tMax) return false
        }

        val dz = to.z - from.z
        if (abs(dz) < EPSILON) {
            if (from.z < minZ || from.z > maxZ) return false
        } else {
            val t1 = (minZ - from.z) / dz
            val t2 = (maxZ - from.z) / dz
            tMin = maxOf(tMin, minOf(t1, t2))
            tMax = minOf(tMax, maxOf(t1, t2))
            if (tMin > tMax) return false
        }

        return true
    }

    private fun walkTolerance() : Double {
        return ConfigUtil.mainConfig.walkScriptTolerance?.takeIf { it >= 0.0 } ?: DEFAULT_WALK_TOLERANCE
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