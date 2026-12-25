package net.torosamy.torosamyScript.scheduler

import net.torosamy.torosamyScript.pojo.Scripts
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitRunnable

class DurationTask: BukkitRunnable {
    private val player: Player
    private val scripts: Scripts
    private val seconds: Int
    private var remaining: Int

    constructor(player: Player, scripts: Scripts, seconds: Int) {
        this.player = player
        this.scripts = scripts
        this.seconds = seconds
        this.remaining = this.seconds
    }

    override fun run() {
        if (!player.isOnline || remaining <= 0) {
            cancel()
            return
        }

        scripts.run(player)
        remaining--

        if (remaining <= 0) {
            cancel()
        }
    }
}
