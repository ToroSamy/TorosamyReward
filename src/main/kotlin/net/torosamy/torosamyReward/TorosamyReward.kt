package net.torosamy.torosamyReward

import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyReward.api.RewardAPI
import net.torosamy.torosamyReward.api.RewardAPI.loadCropsActionReward
import net.torosamy.torosamyReward.api.RewardAPI.loadEntityActionReward
import net.torosamy.torosamyReward.api.RewardAPI.loadOreActionReward
import net.torosamy.torosamyReward.holder.RewardHolder
import net.torosamy.torosamyReward.utils.ConfigUtil
import net.torosamy.torosamyReward.utils.ListenerUtil
import net.torosamy.torosamyScript.utils.CommandUtil
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin

class TorosamyReward : JavaPlugin() {
    companion object{
        private lateinit var plugin: TorosamyReward
        private val placeholder = RewardHolder()
        fun getInstance(): TorosamyReward = plugin
    }

    override fun onEnable() {
        plugin = this
    
        ConfigUtil.initConfig()
        ConfigUtil.reloadConfig()
        CommandUtil.registerCommand()
        ListenerUtil.registerListener()

        RewardAPI.loadTimeCommands()
        RewardAPI.loadRewardBoxes()
        RewardAPI.loadRewardKits()

        loadCropsActionReward()
        loadOreActionReward()
        loadEntityActionReward()
        placeholder.register()

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a插件 &eTorosamyReward &a成功开启喵~"))
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a作者 &eTorosamy|yweiyang"))
    }

    override fun onDisable() {
        RewardAPI.saveRewardBoxes()
        RewardAPI.saveRewardKits()

        placeholder.unregister()

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c插件 &eTorosamyReward &c成功关闭喵~"))
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c作者 &eTorosamy|yweiyang"))
    }
}
