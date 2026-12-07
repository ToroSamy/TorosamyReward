package net.torosamy.torosamyReward.api

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.config.ConfigFile
import net.torosamy.torosamyCore.menu.MenuHolder
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyReward.TorosamyReward
import net.torosamy.torosamyReward.pojo.*
import net.torosamy.torosamyReward.pojo.box.RewardBox
import net.torosamy.torosamyReward.pojo.kit.RewardKit
import net.torosamy.torosamyReward.utils.ConfigUtil
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import java.io.File

object RewardAPI {
    private val timeCommands = HashMap<String, TimeCommand>()

    private val oreActionRewards = HashMap<String, ActionReward>()
    
    private val cropsActionRewards = HashMap<String, ActionReward>()
    
    private val entityActionRewards = HashMap<String, ActionReward>()

    fun loadRewardKits() {
        MenuHolder.clearMenus(RewardKit::class.java)

        TorosamyCoreAPI.getConfigs(TorosamyReward.plugin, listOf("reward-kit")).values.forEach{
            it ?: return@forEach

            val name = it.getString("name", null) ?: return@forEach

            RewardKit(name, it)
        }

        val message = ConfigUtil.langConfig.loadKitMessage.replace(
            "%amount%",
            MenuHolder.getMenuNames(RewardKit::class.java).size.toString()
        )

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(message))
    }

    fun saveRewardKits() {
        val folder = File(TorosamyReward.plugin.dataFolder, "reward-kit")

        if (!folder.exists() && !folder.mkdirs()) {
            return
        }

        MenuHolder.getMenuNames(RewardKit::class.java).forEach {
            val kit = MenuHolder.getMenu(it, RewardKit::class.java) ?: return@forEach
            kit.save(folder)
        }
    }

    fun loadRewardBoxes() {
        MenuHolder.clearMenus(RewardBox::class.java)

        TorosamyCoreAPI.getConfigs(TorosamyReward.plugin, listOf("reward-box")).values.forEach{
            it ?: return@forEach

            val name = it.getString("name", null) ?: return@forEach

            val counts = it.getInt("counts", 0)

            if (counts !in 1..54) return@forEach

            RewardBox(name, counts, it)
        }

        val message = ConfigUtil.langConfig.loadBoxMessage.replace(
            "%amount%",
            MenuHolder.getMenuNames(RewardBox::class.java).size.toString()
        )

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(message))
    }

    fun saveRewardBoxes() {
        val folder = File(TorosamyReward.plugin.dataFolder, "reward-box")

        if (!folder.exists() && !folder.mkdirs()) {
            return
        }

        MenuHolder.getMenuNames(RewardBox::class.java).forEach {
            val box = MenuHolder.getMenu(it, RewardBox::class.java) ?: return@forEach
            box.save(folder)
        }
    }


    fun loadTimeCommands() {
        timeCommands.values.forEach{
            it.cancel()
        }
        
        timeCommands.clear()
        
        TorosamyCoreAPI.getConfigs(TorosamyReward.plugin, listOf("time-command")).values.forEach{config->
            config.getKeys(false).forEach {
                val section = config.getConfigurationSection(it)
                val timeCommand = TimeCommand.generateInstance(it, section)
                if (timeCommand != null) {
                    timeCommands[it] = timeCommand

                    for (player in Bukkit.getOnlinePlayers()) {
                        timeCommand.start(player)
                    }
                }
            }
        }
        Bukkit.getConsoleSender().sendMessage(MessageUtil.format(ConfigUtil.langConfig.loadTimeCommandMessage.replace("%amount%", timeCommands.size.toString())))
    }

    fun cancelTimeCommands() {
        timeCommands.values.forEach {
            it.cancel()
        }
    }

    fun startTimeCommands(player: Player) {
        timeCommands.values.forEach{
            it.start(player)
        }
    }

    fun cancelTimeCommands(player: Player) {
        timeCommands.values.forEach{
            it.cancel(player.name)
        }
    }

    fun getOreActionReward(name: String): ActionReward? {
        return oreActionRewards[name]
    }

    fun getCropActionReward(name: String): ActionReward? {
        return cropsActionRewards[name]
    }

    fun getEntityActionReward(name: String): ActionReward? {
        return entityActionRewards[name]
    }

    fun loadEntityActionReward() {
        entityActionRewards.clear()

        val configFile = ConfigFile(TorosamyReward.plugin, "action-reward.yml")

        val config = configFile.config ?: return

        val section = config.getConfigurationSection("entity") ?: return

        section.getKeys(false).forEach {
            entityActionRewards[it] = ActionReward(section.getConfigurationSection(it))
        }
    }

    fun loadCropsActionReward() {
        cropsActionRewards.clear()

        val configFile = ConfigFile(TorosamyReward.plugin, "action-reward.yml")

        val config = configFile.config ?: return

        val section = config.getConfigurationSection("crops") ?: return

        section.getKeys(false).forEach {
            cropsActionRewards[it] = ActionReward(section.getConfigurationSection(it))
        }
    }

    fun loadOreActionReward() {
        oreActionRewards.clear()

        val configFile = ConfigFile(TorosamyReward.plugin, "action-reward.yml")

        val config = configFile.config ?: return

        val section = config.getConfigurationSection("ore") ?: return

        section.getKeys(false).forEach {
            oreActionRewards[it] = ActionReward(section.getConfigurationSection(it))
        }
    }
}