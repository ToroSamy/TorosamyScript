package net.torosamy.torosamyScript.commands


import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyScript.TorosamyScript
import net.torosamy.torosamyScript.api.TorosamyScriptAPI
import net.torosamy.torosamyScript.scheduler.DurationTask
import net.torosamy.torosamyScript.utils.ConfigUtil
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.incendo.cloud.annotations.*
import org.incendo.cloud.annotations.suggestion.Suggestions
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.context.CommandInput

class Commands {
    @Command(value = "script reload")
    @Permission("torosamyScript.reload")
    @CommandDescription("重载TorosamyScript配置文件")
    fun reloadConfig(sender: CommandSender) {
        ConfigUtil.reloadConfig()
        TorosamyScriptAPI.loadScripts()

        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.reloadMessage))
    }

    @Command(value = "script debug")
    @Permission("torosamyScript.debug")
    @CommandDescription("是否显示点击方块的位置")
    fun updateShowClick(sender: CommandSender) {
        TorosamyScriptAPI.showClickLocation = !TorosamyScriptAPI.showClickLocation
        
        sender.sendMessage(TorosamyScriptAPI.showClickLocation.toString())
    }


    @Command(value = "script run <script>")
    @Permission("torosamyScript.run")
    @CommandDescription("运行一组脚本")
    fun runGroup(sender: CommandSender, @Argument(value = "script", suggestions = "script") scriptName: String) {
        val script = TorosamyScriptAPI.getScript(scriptName) ?: return

        script.run(null)

        val message = ConfigUtil.langConfig.runGroupSuccess
            .replace("%player_name%", sender.name)
            .replace("%script_name%", scriptName)

        sender.sendMessage(MessageUtil.component(message))
    }

    @Command(value = "script run <script> <player> [messaged] [seconds] [delay]")
    @Permission("torosamyScript.run")
    @CommandDescription("在 delay 秒后为玩家运行持续 seconds 秒的脚本")
    fun runGroup(sender: CommandSender,
                 @Argument("player") player: Player,
                 @Argument(value = "script", suggestions = "script") scriptName: String,
                 @Argument("seconds") @Default("1") seconds: Int,
                 @Argument("messaged") @Default("true") messaged: Boolean,
                 @Argument("delay") @Default("0") delay: Int) {
        val script = TorosamyScriptAPI.getScript(scriptName) ?: return

        val delayTicks = if (delay < 1) 0L else delay * 20L

        val task = DurationTask(player, script, seconds)
        task.runTaskTimer(TorosamyScript.instance, delayTicks, 20L)

        if (!messaged) {
            return
        }

        val message = ConfigUtil.langConfig.runGroupTimerSuccess
            .replace("%player_name%", player.name)
            .replace("%script_name%", scriptName)
            .replace("%s%", seconds.toString())
        sender.sendMessage(MessageUtil.component(message))
    }


    @Suggestions("script")
    fun scrips(context: CommandContext<CommandSender>, input: CommandInput?): List<String> {
        return TorosamyScriptAPI.getScriptNames()
    }
}