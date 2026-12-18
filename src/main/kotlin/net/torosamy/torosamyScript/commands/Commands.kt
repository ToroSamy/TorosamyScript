package net.torosamy.torosamyScript.commands


import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyScript.TorosamyScript
import net.torosamy.torosamyScript.api.TorosamyScriptAPI
import net.torosamy.torosamyScript.scheduler.TimerTask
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
        TorosamyScriptAPI.loadBlockScripts()
        TorosamyScriptAPI.loadCommandGroup()

        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.reloadMessage))
    }

    @Command(value = "script show-click")
    @Permission("torosamyScript.show-click")
    @CommandDescription("是否显示点击方块的位置")
    fun updateShowClick(sender: CommandSender) {
        TorosamyScriptAPI.showClickLocation = !TorosamyScriptAPI.showClickLocation
        
        sender.sendMessage(TorosamyScriptAPI.showClickLocation.toString())
    }


    @Command(value = "script run <group>")
    @Permission("torosamyScript.run")
    @CommandDescription("运行一个指令组")
    fun runGroup(sender: CommandSender, @Argument(value = "group", suggestions = "group") groupName: String) {
        val commandGroup = TorosamyScriptAPI.getCommandGroup(groupName) ?: return

        commandGroup.runCommands()


        val message = ConfigUtil.langConfig.runGroupSuccess
            .replace("%player_name%", sender.name)
            .replace("%command_group%", groupName)

        sender.sendMessage(MessageUtil.component(message))
    }

    @Command(value = "script run <group> <player> [messaged] [seconds]")
    @Permission("torosamyScript.run")
    @CommandDescription("为在线玩家运行一个指令组")
    fun runGroup(sender: CommandSender, @Argument("player") player: Player, @Argument(value = "group", suggestions = "group") groupName: String, @Argument("seconds") @Default("-1") seconds: Int, @Argument("messaged") @Default("true") messaged: Boolean) {
        val commandGroup = TorosamyScriptAPI.getCommandGroup(groupName) ?: return

        if (seconds > 0) {
            TimerTask(player, commandGroup, seconds).runTaskTimer(TorosamyScript.instance, 0L, 1L)
            if (messaged) {
                val message = ConfigUtil.langConfig.runGroupTimerSuccess
                    .replace("%player_name%", player.name)
                    .replace("%command_group%", groupName)
                    .replace("%s%", seconds.toString())

                sender.sendMessage(MessageUtil.component(message))
            }
            return
        }

        commandGroup.runCommands(player)
        
        if (!messaged) {
            return
        }

        val message = ConfigUtil.langConfig.runGroupSuccess
            .replace("%player_name%", player.name)
            .replace("%command_group%", groupName)

        sender.sendMessage(MessageUtil.component(message))
    }


    @Suggestions("group")
    fun groups(context: CommandContext<CommandSender>, input: CommandInput?): List<String> {
        return TorosamyScriptAPI.getCommandGroupNames()
    }
}