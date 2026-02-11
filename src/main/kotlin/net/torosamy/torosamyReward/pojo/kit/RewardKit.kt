package net.torosamy.torosamyReward.pojo.kit

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyReward.api.RewardAPI
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory

class RewardKit {
    private val name: String

    private val displayName: String

    private val items = ArrayList<RewardKitItem>()

    private val players = HashMap<String, Int>()

    private val viewInventory: Inventory
    
    private val claimCommand = ArrayList<String>()
    
    private val claimFailCommand = ArrayList<String>()
    
    private val claimDenyCommand = HashMap<String, List<String>>()
    
    private val permission: String

    private constructor(name: String, permission: String, displayName: String?, viewInventory: Inventory, items: List<RewardKitItem>, players: Map<String, Int>, claimCommand: List<String>, claimFailCommand: List<String>, claimDenyCommand: HashMap<String, List<String>>) {
        this.name = name
        this.permission = permission
        this.viewInventory = viewInventory
        this.claimCommand.addAll(claimCommand)
        this.claimFailCommand.addAll(claimFailCommand)
        this.claimDenyCommand.putAll(claimDenyCommand)
        this.players.putAll(players)
        this.items.addAll(items)

        if (displayName == null) {
            this.displayName = this.name
            return 
        }

        this.displayName = displayName
    }
    
    public fun view(player: Player) {
        player.openInventory(this.viewInventory)
    }
    
    public fun claim(player: Player): Boolean {
        val count = this.players[player.name]
        
        if (count == null || count < 1) {
            return false
        }

        this.players[player.name] = count - 1
        
        this.items.forEach {
            it.runCommands(player)
        }
        
        TorosamyCoreAPI.runCommands(player, claimCommand, claimDenyCommand)
        
        return true
    }
    
    public fun deny(player: Player) {
        TorosamyCoreAPI.runCommands(player, claimFailCommand, claimDenyCommand)
    }
    
    public fun addCounts(player: Player, count: Int, force: Boolean): Boolean {
        if (!force && this.permission.isNotEmpty() && !player.hasPermission(this.permission)) {
            return false
        }
        
        players[player.name] = players.getOrDefault(player.name, 0) + count
        
        return true
    }
    
    public fun getName(): String {
        return this.name
    }

    fun getCounts(playerName: String?): Int {
        return players.getOrDefault(playerName, 0)
    }
    
    public fun generateConfig(): YamlConfiguration {
        val config = YamlConfiguration()

        config.set("name", name)
        config.set("display-name", displayName)
        config.set("permission", permission)
 
        items.forEach{
            config.set("items." + it.getName(), it.getConfig())
        }
        val list = ArrayList<String>()

        
        players.forEach{(playerName, count)->
            list.add("$playerName:$count")
        }
        config.set("players", list)
        
        
        this.claimDenyCommand.forEach {
            config.set("claim-deny-command." + it.key, it.value)
        }
        
        config.set("claim-command", this.claimCommand)
        
        config.set("claim-fail-command", this.claimFailCommand)
        
        return config
    }
    
    companion object {
        fun generateInstance(config: ConfigurationSection?): RewardKit? {
            if (config == null) {
                return null
            }

            val name = config.getString("name", null) ?: return null

            val permission = config.getString("permission", null) ?: ""

            val displayName = config.getString("display-name", name)

            val itemSection = config.getConfigurationSection("items") ?:
                return RewardKit(name, permission, displayName, RewardAPI.generateEmptyRewardInventory(false), emptyList(), emptyMap(), emptyList(), emptyList(), HashMap())

            val viewInventory = RewardAPI.generateEmptyRewardInventory(false)

            val items = ArrayList<RewardKitItem>()

            for (it in itemSection.getKeys(false)) {
                val item = RewardKitItem.generateInstance(it, itemSection.getConfigurationSection(it)) ?: continue
                
                items.add(item)
                
                viewInventory.setItem(item.getSlot(), item.getItem())
            }
            
            val players = HashMap<String, Int>()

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

            val denyCommands = HashMap<String, List<String>>()

            val section = config.getConfigurationSection("claim-deny-command")

            section?.getKeys(false)?.forEach{
                denyCommands[it] = section.getStringList(it)
            }
            
            return RewardKit(name, permission, displayName, viewInventory, items, players, config.getStringList("claim-command"), config.getStringList("claim-fail-command"), denyCommands)
        }
        
        
    }
}