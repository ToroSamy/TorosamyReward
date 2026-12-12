package net.torosamy.torosamyReward.pojo

import net.torosamy.torosamyReward.TorosamyReward
import net.torosamy.torosamyReward.scheduler.TimeCommandTask
import org.bukkit.Bukkit
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player

class TimeCommand {
    val name: String
    val seconds: Int
    val denyCommands = HashMap<String, List<String>>()
    val holders = HashMap<String, String>()
    val commands = ArrayList<String>()
    val tasks: HashMap<String, TimeCommandTask> = HashMap()
    
    constructor(config: ConfigurationSection, name: String) {
        this.name = name
        this.seconds = config.getInt("seconds", 0)
        this.commands.addAll(config.getStringList("commands"))

        config.getConfigurationSection("denyCommands")?.getKeys(false)?.forEach {
            this.denyCommands[it] = config.getStringList("denyCommands.$it")
        }

        config.getConfigurationSection("holders")?.getKeys(false)?.forEach {
            val value = config.getString("holders.$it") ?: return@forEach
            this.holders[it] = value
        }

        for (player in Bukkit.getOnlinePlayers()) {
            start(player)
        }
    }
    
    fun start(player: Player) {
        if (!player.isOnline) {
            return
        }
        
        cancel(player.name)
        
        val task = TimeCommandTask(player, this)
        task.runTaskTimer(TorosamyReward.getInstance(),0L,20L)
        tasks[player.name] = task
    }
    
    fun cancel() {
        tasks.values.forEach{
            it.cancel()
        }
        tasks.clear()
    }
    
    fun cancel(playerName: String) {
        val task = tasks[playerName] ?: return
        task.cancel()
        tasks.remove(playerName)
    }
}