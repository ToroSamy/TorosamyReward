package net.torosamy.torosamyReward.commands

import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyReward.api.RewardAPI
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


class AdminCommands {
    @Command(value = "tr reload")
    @Permission("torosamyreward.reload")
    @CommandDescription("重载TorosamyReward配置文件")
    fun reloadConfig(sender: CommandSender) {
        ConfigUtil.reloadConfig()

        RewardAPI.loadTimeCommands()
        RewardAPI.loadRewardBoxes()
        RewardAPI.loadRewardKits()
        RewardAPI.loadActionReward()

        sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.reloadMessage))
    }

    @Command(value = "tr save")
    @Permission("torosamyreward.save")
    @CommandDescription("手动保存数据自选箱和礼包")
    fun save(commandSender: CommandSender) {
        RewardAPI.saveRewardBoxes()
        RewardAPI.saveRewardKits()
    }

    @Command(value = "tr give kit <player> <kit> <amount> [force]")
    @Permission("torosamyreward.give.kit")
    @CommandDescription("给予玩家指定礼包次数")
    fun giveKit(commandSender: CommandSender, @Argument("player") target: Player, @Argument(value = "kit", suggestions = "kit") kitName: String, @Argument("amount") amount: Int, @Argument("force")@Default("false") force: Boolean) {
        val kit = RewardAPI.getKits(kitName)

        if (kit == null) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.kitNotFound))
            return
        }

        if (amount < 1) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError))
            return
        }

        if (!kit.addCounts(target, amount, force)) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.giveCountDeny.replace("%player_name%", target.name)))
            return
        }
        
        commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.giveCountSuccess.replace("%player_name%", target.name)))
    }

    @Command(value = "tr give box <player> <box> <amount> [force]")
    @Permission("torosamyreward.give.box")
    @CommandDescription("给予玩家指定自选箱次数")
    fun giveBox(commandSender: CommandSender, @Argument("player") target: Player, @Argument(value = "box", suggestions = "box") boxName: String, @Argument("amount") amount: Int, @Argument("force")@Default("false") force: Boolean) {
        val box = RewardAPI.getRewardBox(boxName)

        if (box == null) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.boxNotFound))
            return
        }

        if (amount < 1) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.amountError))
            return
        }

        if (!box.addCounts(target, amount, force)) {
            commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.giveCountDeny.replace("%player_name%", target.name)))
            return
        }

        commandSender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.giveCountSuccess.replace("%player_name%", target.name)))
    }

    @Command(value = "tr open <box> <player>")
    @Permission("torosamyreward.admin.open")
    @CommandDescription("打开指定自选箱")
    fun open(commandSender: CommandSender, @Argument("player")player: Player, @Argument(value = "box", suggestions = "box") boxName: String)  {
        val box = RewardAPI.getRewardBox(boxName)

        if (box == null) {
            commandSender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.boxNotFound))
            return
        }

        RewardAPI.openSelectInventory(player, box)
    }

    @Command(value = "tr view <kit>")
    @Permission("torosamyreward.view")
    @CommandDescription("预览礼包")
    fun view(player: Player, @Argument(value = "kit", suggestions = "kit") kitName: String)  {
        val kit = RewardAPI.getKits(kitName)

        if (kit == null) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.kitNotFound))
            return
        }

        kit.view(player)
    }

    @Command(value = "tr view <kit> <player>")
    @Permission("torosamyreward.admin.view")
    @CommandDescription("预览礼包")
    fun view(commandSender: CommandSender, @Argument("player")player: Player, @Argument(value = "kit", suggestions = "kit") kitName: String)  {
        val kit = RewardAPI.getKits(kitName)

        if (kit == null) {
            commandSender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.kitNotFound))
            return
        }

        kit.view(player)
    }

    @Command(value = "tr claim <kit>")
    @Permission("torosamyreward.claim")
    @CommandDescription("领取礼包")
    fun claim(player: Player, @Argument(value = "kit", suggestions = "kit") kitName: String)  {
        val kit = RewardAPI.getKits(kitName)

        if (kit == null) {
            player.sendMessage(MessageUtil.format(ConfigUtil.langConfig.kitNotFound))
            return
        }

        if (!kit.claim(player)) {
            kit.deny(player)
            return
        }
    }

    @Command(value = "tr claim <kit> <player>")
    @Permission("torosamyreward.admin.claim")
    @CommandDescription("领取礼包")
    fun claim(commandSender: CommandSender, @Argument("player")player: Player, @Argument(value = "kit", suggestions = "kit") kitName: String)  {
        val kit = RewardAPI.getKits(kitName)

        if (kit == null) {
            commandSender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.kitNotFound))
            return
        }

        if (!kit.claim(player)) {
            kit.deny(player)
            return
        }
    }


    @Suggestions("box")
    fun suggestBoxes(context: CommandContext<CommandSender>, input: CommandInput): List<String> {
        return RewardAPI.getBoxNames();
    }

    @Suggestions("kit")
    fun suggestKits(context: CommandContext<CommandSender>, input: CommandInput): List<String> {
        return RewardAPI.getKitNames();
    }
}