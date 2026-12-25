package net.torosamy.torosamyReward.commands

import net.torosamy.torosamyCore.menu.MenuHolder
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyReward.pojo.box.RewardBox
import net.torosamy.torosamyReward.pojo.box.RewardBoxSelectInventory
import net.torosamy.torosamyReward.utils.ConfigUtil
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.incendo.cloud.annotations.*
import org.incendo.cloud.annotations.suggestion.Suggestions
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.context.CommandInput

class BoxCommands {
    @Command(value = "box view <box>")
    @Permission("torosamyreward.view.box")
    @CommandDescription("预览指定自选箱")
    fun viewBox(player: Player, @Argument(value = "box", suggestions = "box") boxName: String)  {
        viewBox(player, player, boxName)
    }

    @Command(value = "box view <box> <player>")
    @Permission("torosamyreward.admin")
    @CommandDescription("预览指定自选箱")
    fun viewBox(commandSender: CommandSender, @Argument("player")player: Player, @Argument(value = "box", suggestions = "box") boxName: String)  {
        val box = MenuHolder.getMenu(boxName, RewardBox::class.java)

        if (box == null) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.boxNotFound))
            return
        }

        val boxSelectInventory = RewardBoxSelectInventory(box)
        player.openInventory(boxSelectInventory.inventory)
    }


    @Command(value = "box give <player> <box> <amount> [force]")
    @Permission("torosamyreward.admin")
    @CommandDescription("给予玩家指定自选箱次数")
    fun giveBox(commandSender: CommandSender, @Argument("player") target: Player, @Argument(value = "box", suggestions = "box") boxName: String, @Argument("amount") amount: Int, @Argument("force")@Default("false") force: Boolean) {
        val box = MenuHolder.getMenu(boxName, RewardBox::class.java)

        if (box == null) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.boxNotFound))
            return
        }

        if (amount < 1) {
            commandSender.sendMessage(MessageUtil.component(MessageUtil.invalidAmount()))
            return
        }

        if (!box.addCounts(target, amount, force)) {
            val message = ConfigUtil.langConfig.giveCountDeny
                .replace("%player_name%", target.name)
                .replace("%reward%", boxName)
                .replace("%amount%", amount.toString())
                .replace("%now_amount%", box.getCounts(target.name).toString())

            commandSender.sendMessage(MessageUtil.component(message))
            return
        }

        val message = ConfigUtil.langConfig.giveCountSuccess
            .replace("%player_name%", target.name)
            .replace("%reward%", boxName)
            .replace("%amount%", amount.toString())
            .replace("%now_amount%", box.getCounts(target.name).toString())

        commandSender.sendMessage(MessageUtil.component(message))
    }

    @Suggestions("box")
    fun suggestBoxes(context: CommandContext<CommandSender>, input: CommandInput): List<String> {
        return MenuHolder.getMenuNames(RewardBox::class.java);
    }
}