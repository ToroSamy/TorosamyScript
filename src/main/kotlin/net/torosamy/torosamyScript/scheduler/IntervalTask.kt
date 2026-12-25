package net.torosamy.torosamyScript.scheduler

import net.torosamy.torosamyScript.pojo.Scripts
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitRunnable

class IntervalTask : BukkitRunnable {
    private var countdown: Int = 0

    private val cycleDuration: Int

    private val scripts: Scripts

    private val player: Player

    private val once: Boolean

    constructor(player: Player, scripts: Scripts) :
        this(player, scripts, scripts.interval, false) {
    }

    constructor(player: Player, scripts: Scripts, cycleDuration: Int, once: Boolean) {
        this.player = player
        this.scripts = scripts
        this.cycleDuration = cycleDuration
        this.once = once
    }

    override fun run() {
        if (cycleDuration <= 0) {
            this.cancel()
            return
        }

        if (cycleDuration > countdown) {
            countdown ++
            return
        }

        countdown = 0

        scripts.run(player)

        if (once) {
            cancel()
        }
    }

    fun cancel(player: Player) {
        if (player.name == this.player.name) {
            cancel()
        }
    }
}