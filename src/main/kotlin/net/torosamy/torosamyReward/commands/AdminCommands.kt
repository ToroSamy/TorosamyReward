package net.torosamy.torosamyReward.commands

import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyReward.api.RewardAPI
import net.torosamy.torosamyReward.api.RewardAPI.loadCropsActionReward
import net.torosamy.torosamyReward.api.RewardAPI.loadEntityActionReward
import net.torosamy.torosamyReward.api.RewardAPI.loadOreActionReward
import net.torosamy.torosamyReward.utils.ConfigUtil
import org.bukkit.command.CommandSender
import org.incendo.cloud.annotations.Command
import org.incendo.cloud.annotations.CommandDescription
import org.incendo.cloud.annotations.Permission


class AdminCommands {
    @Command(value = "reward reload")
    @Permission("torosamyreward.reload")
    @CommandDescription("重载TorosamyReward配置文件")
    fun reloadConfig(sender: CommandSender) {
        ConfigUtil.reloadConfig()

        RewardAPI.loadTimeCommands()
        RewardAPI.loadRewardBoxes()
        RewardAPI.loadRewardKits()
        loadCropsActionReward()
        loadOreActionReward()
        loadEntityActionReward()

        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.reloadMessage))
    }

    @Command(value = "reward save")
    @Permission("torosamyreward.save")
    @CommandDescription("手动保存数据自选箱和礼包")
    fun save(commandSender: CommandSender) {
        RewardAPI.saveRewardBoxes()
        RewardAPI.saveRewardKits()
    }
}