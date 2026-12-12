package net.torosamy.torosamyReward.pojo.box

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.menu.MenuHolder
import net.torosamy.torosamyReward.pojo.CustomItem
import net.torosamy.torosamyReward.utils.ConfigUtil
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import java.io.File

class RewardBox : MenuHolder{
    private val items = HashMap<Int, CustomItem>()

    private val players: HashMap<String, Int> = HashMap()

    val counts: Int

    val permission: String

    constructor(name: String, counts: Int, config: ConfigurationSection) :
        super(name, config.getString("display-name", ConfigUtil.langConfig.viewTitle), 54, true, ConfigUtil.mainConfig.fillItemSlots) {
        this.counts = counts
        this.permission = config.getString("permission", null) ?: ""

        for (it in config.getStringList("players")) {
            val split = it.split(":".toRegex()).dropLastWhile {
                it.isEmpty()
            }.toTypedArray()

            if (split.size < 2) {
                continue
            }

            players[split[0]] = split[1].toInt()
        }

        val itemListSection = config.getConfigurationSection("items") ?: return

        for (it in itemListSection.getKeys(false)) {
            val itemSection = itemListSection.getConfigurationSection(it) ?: continue

            if(itemSection.getBoolean("ignore", false)) {
                val item = TorosamyCoreAPI.generateItem(itemSection)
                addItem(item, itemSection)
                continue
            }

            val customItem = CustomItem(itemSection, it)

            items[customItem.slot] = customItem

            inventory.setItem(customItem.slot, customItem.getItem())
        }
        register(false)
    }

    fun save(folder: File) {
        val file = File(folder, "$menuName.yml")

        val config = YamlConfiguration.loadConfiguration(file)

        val list = ArrayList<String>()

        players.forEach{(playerName, count)->
            list.add("$playerName:$count")
        }

        config.set("players", list)
        config.save(file)
    }


    fun reduceCounts(playerName: String, counts: Int) {
        players[playerName] = players.getOrDefault(playerName, 0) - counts
    }

    fun getCounts(playerName: String?): Int {
        return players.getOrDefault(playerName, 0)
    }


    fun addCounts(player: Player, counts: Int, force: Boolean): Boolean {
        if (!force && this.permission.isNotEmpty() && !player.hasPermission(this.permission)) {
            return false
        }
        
        players[player.name] = players.getOrDefault(player.name, 0) + counts
        
        return true
    }

    fun contains(slot: Int): Boolean {
        return items.containsKey(slot)
    }

    // 如果没权限 但有剩余的次数 依然可以领取
    fun reward(player: Player, selectItems: ArrayList<Int>) {
        for (slot in selectItems) {
            val customItem = items[slot] ?: continue
            customItem.runCommands(player)
        }
    }

    override fun handleClick(event: InventoryClickEvent, player: Player) {
        return
    }

    override fun handleCloseGUI(event: InventoryCloseEvent, player: Player) {
        return
    }

}