package net.torosamy.torosamyReward.pojo.box

import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyReward.api.RewardAPI
import net.torosamy.torosamyReward.utils.ConfigUtil
import org.bukkit.Bukkit
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack

class RewardBox {
    private val name: String

    private val items = HashMap<Int, RewardBoxItem>()

    private val players: HashMap<String, Int> = HashMap()

    private val counts: Int

    private val permission: String

    private val inventory: Inventory
    
    public fun generateConfig(): YamlConfiguration {
        val config = YamlConfiguration()
        
        config.set("name", name)
        config.set("counts", counts)
        config.set("permission", permission)
        items.values.forEach{
            config.set("items." + it.getName(), it.getConfig())
        }
        val list = ArrayList<String>()
        
        players.forEach{(playerName, count)-> 
            list.add("$playerName:$count")
        }
        config.set("players", list)
        return config
    }
    
    
    public fun cloneInventory(): Inventory {
        val newInventory = Bukkit.createInventory(
            RewardBoxMenuHolder.SELECT_INVENTORY_HOLDER,
            54,
            MessageUtil.format(ConfigUtil.langConfig.viewTitle)
        )
        
        val contents: Array<ItemStack?> = inventory.contents

        newInventory.contents = contents
            .map { 
                it?.clone()
            }.toTypedArray()
        
        return newInventory
    }
    
    private constructor(name: String, counts: Int, config: ConfigurationSection) {
        this.name = name
        this.counts = counts
        this.permission = config.getString("permission", null) ?: ""
        
        val inventory: Inventory = RewardAPI.generateEmptyRewardInventory(true)
        
        val itemsSection = config.getConfigurationSection("items")
        
        if (itemsSection != null) {
            for (it in itemsSection.getKeys(false)) {
                val item = RewardBoxItem.generateInstance(
                    it,
                    itemsSection.getConfigurationSection(it)
                ) ?: continue
                
                items[item.getSlot()] = item

                inventory.setItem(item.getSlot(), item.getItem())
            }
        }
        this.inventory = inventory
        
        for (it in config.getStringList("players")) {
            val split = it.split(":".toRegex()).dropLastWhile { 
                it.isEmpty() 
            }.toTypedArray()

            if (split.size < 2) {
                continue
            }

            val playerName = split[0]
            val count = split[1].toInt()
            
            players[playerName] = count
        }
    }

    fun reduceCounts(playerName: String, counts: Int) {
        players[playerName] = players.getOrDefault(playerName, 0) - counts
    }

    fun getItem(slot: Int): RewardBoxItem? {
        return this.items[slot]
    }
    
    fun getCounts(playerName: String?): Int {
        return players.getOrDefault(playerName, 0)
    }

    fun getCounts(): Int {
        return this.counts
    }
    
    fun getName(): String {
        return this.name
    }

    fun addCounts(player: Player, counts: Int, force: Boolean): Boolean {
        if (!force && this.permission.isNotEmpty() && !player.hasPermission(this.permission)) {
            return false
        }
        
        players[player.name] = players.getOrDefault(player.name, 0) + counts
        
        return true
    }


    companion object {
        fun generateInstance(config: ConfigurationSection?): RewardBox? {
            if (config == null) {
                return null
            }

            val name = config.getString("name", null) ?: return null

            val counts = config.getInt("counts", 0)

            if (counts < 1 || counts > 54) return null

            return RewardBox(name, counts, config)
        }
    }
}