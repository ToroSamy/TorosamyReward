package net.torosamy.torosamyReward.commands

import net.torosamy.torosamyCore.menu.MenuHolder
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyReward.api.RewardAPI
import net.torosamy.torosamyReward.pojo.kit.RewardKit
import net.torosamy.torosamyReward.utils.ConfigUtil
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.incendo.cloud.annotations.Argument
import org.incendo.cloud.annotations.Command
import org.incendo.cloud.annotations.CommandDescription
import org.incendo.cloud.annotations.Default
import org.incendo.cloud.annotations.Permission
import org.incendo.cloud.annotations.suggestion.Suggestions
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.context.CommandInput

class KitCommands {
    @Command(value = "kit view <kit>")
    @Permission("torosamyreward.view.kit")
    @CommandDescription("预览指定礼包")
    fun viewKit(player: Player, @Argument(value = "kit", suggestions = "kit") kitName: String)  {
        viewKit(player, player, kitName)
    }

    @Command(value = "kit view <kit> <player>")
    @Permission("torosamyreward.admin")
    @CommandDescription("预览礼包")
    fun viewKit(commandSender: CommandSender, @Argument("player")player: Player, @Argument(value = "kit", suggestions = "kit") kitName: String)  {
        val kit = MenuHolder.getMenu(kitName, RewardKit::class.java)

        if (kit == null) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.kitNotFound))
            return
        }

        player.openInventory(kit.inventory)
    }


    @Command(value = "kit give <player> <kit> <amount> [force]")
    @Permission("torosamyreward.admin")
    @CommandDescription("给予玩家指定礼包次数")
    fun giveKit(commandSender: CommandSender, @Argument("player") target: Player, @Argument(value = "kit", suggestions = "kit") kitName: String, @Argument("amount") amount: Int, @Argument("force")@Default("false") force: Boolean) {
        val kit = MenuHolder.getMenu(kitName, RewardKit::class.java)

        if (kit == null) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.kitNotFound))
            return
        }

        if (amount < 1) {
            commandSender.sendMessage(MessageUtil.component(MessageUtil.invalidAmount()))
            return
        }

        if (!kit.addCounts(target, amount, force)) {
            val message = ConfigUtil.langConfig.giveCountDeny
                .replace("%player_name%", target.name)
                .replace("%reward%", kitName)
                .replace("%amount%", amount.toString())
                .replace("%now_amount%", kit.getCounts(target.name).toString())
            commandSender.sendMessage(MessageUtil.component(message))
            return
        }

        val message = ConfigUtil.langConfig.giveCountSuccess
            .replace("%player_name%", target.name)
            .replace("%reward%", kitName)
            .replace("%amount%", amount.toString())
            .replace("%now_amount%", kit.getCounts(target.name).toString())

        commandSender.sendMessage(MessageUtil.component(message))
    }


    @Command(value = "kit claim <kit>")
    @Permission("torosamyreward.claim")
    @CommandDescription("领取礼包")
    fun claim(player: Player, @Argument(value = "kit", suggestions = "kit") kitName: String)  {
        claim(player, player, kitName)
    }

    @Command(value = "kit claim <kit> <player>")
    @Permission("torosamyreward.admin")
    @CommandDescription("领取礼包")
    fun claim(commandSender: CommandSender, @Argument("player")player: Player, @Argument(value = "kit", suggestions = "kit") kitName: String)  {
        val kit = MenuHolder.getMenu(kitName, RewardKit::class.java)

        if (kit == null) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.kitNotFound))
            return
        }

        if (!kit.claim(player)) {
            return
        }
    }



    @Suggestions("kit")
    fun suggestKits(context: CommandContext<CommandSender>, input: CommandInput): List<String> {
        return MenuHolder.getMenuNames(RewardKit::class.java);
    }
}