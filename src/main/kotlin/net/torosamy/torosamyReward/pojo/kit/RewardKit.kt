package net.torosamy.torosamyReward.pojo.kit

import io.papermc.paper.registry.data.dialog.body.DialogBody.item
import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.menu.MenuHolder
import net.torosamy.torosamyReward.api.RewardAPI
import net.torosamy.torosamyReward.pojo.CustomItem
import net.torosamy.torosamyReward.utils.ConfigUtil
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.Inventory
import java.io.File

class RewardKit : MenuHolder {
    private val items = ArrayList<CustomItem>()

    private val players = HashMap<String, Int>()

    private val commands = ArrayList<String>()

    private val failCommands = ArrayList<String>()

    private val denyCommands = HashMap<String, List<String>>()

    private val permission: String

    constructor(name: String, config: ConfigurationSection) :
        super(name, config.getString("display-name", ConfigUtil.langConfig.viewTitle), 54, true, ConfigUtil.mainConfig.fillItemSlots){

        permission = config.getString("permission", null) ?: ""

        commands.addAll(config.getStringList("commands"))

        failCommands.addAll(config.getStringList("fail-commands"))

        config.getConfigurationSection("deny-commands")?.getKeys(false)?.forEach{
            denyCommands[it] = config.getStringList("deny-commands.$it")
        }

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
            items.add(customItem)
            inventory.setItem(customItem.slot, customItem.getItem())
        }

        inventory.setItem(53, ConfigUtil.mainConfig.rewardKitClaimItems)

        register(false)
    }

    // 若权限消失了 但是还有领取次数 依然可以领取
    fun claim(player: Player): Boolean {
        val count = this.players[player.name]

        if (count == null || count < 1) {
            TorosamyCoreAPI.runScripts(player, failCommands, denyCommands)
            return false
        }

        if (!TorosamyCoreAPI.runScripts(player, commands, denyCommands)) {
            TorosamyCoreAPI.runScripts(player, failCommands, denyCommands)
            return false
        }

        this.players[player.name] = count - 1
        
        this.items.forEach {
            it.runCommands(player)
        }

        return true
    }

    // 若过期就无法获取次数 除非 force 获取
    fun addCounts(player: Player, count: Int, force: Boolean): Boolean {
        if (!force && this.permission.isNotEmpty() && !player.hasPermission(this.permission)) {
            return false
        }
        
        players[player.name] = players.getOrDefault(player.name, 0) + count
        
        return true
    }
    

    fun getCounts(playerName: String?): Int {
        return players.getOrDefault(playerName, 0)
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

    override fun handleClick(event: InventoryClickEvent?, player: Player?) {
        if (event == null || player == null) return

        if (event.slot == 53) {
            claim(player)
            player.closeInventory()
            return
        }

        if (event.isRightClick) {
            runRightScript(player, event.slot)
            return
        }

        if (event.isLeftClick) {
            runLeftScript(player, event.slot)
            return
        }
    }
}