package net.torosamy.torosamyScript.scheduler

import net.torosamy.torosamyScript.pojo.Scripts
import org.bukkit.scheduler.BukkitRunnable

class AlignedTask(private val scripts: List<Scripts>) : BukkitRunnable() {
    override fun run() {
        val now = System.currentTimeMillis()

        for (script in scripts) {
            if (!script.needAlignedTrigger(now)) {
                continue
            }

            script.markTriggered(now)

            script.run(null)
        }
    }
}
