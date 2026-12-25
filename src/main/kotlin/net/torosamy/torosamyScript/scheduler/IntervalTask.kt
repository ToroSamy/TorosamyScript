package net.torosamy.torosamyScript.scheduler

import net.torosamy.torosamyScript.pojo.Scripts
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitRunnable

class IntervalTask : BukkitRunnable {
    private var countdown: Int = 0

    private val cycleDuration: Int

    private val scripts: Scripts

    private val player: Player

    constructor(player: Player, scripts: Scripts, cycleDuration: Int) {
        this.player = player
        this.scripts = scripts
        this.cycleDuration = cycleDuration
    }

    constructor(player: Player, scripts: Scripts): this(player, scripts, scripts.interval) {
    }

    override fun run() {
        if (!player.isOnline || cycleDuration <= 0) {
            this.cancel()
            return
        }

        if (cycleDuration > countdown) {
            countdown ++
            return
        }

        countdown = 0

        scripts.run(player)
    }
}