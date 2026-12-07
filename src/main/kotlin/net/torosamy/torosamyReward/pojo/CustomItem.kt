package net.torosamy.torosamyReward.pojo

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.item.meta.EnchantmentGlint
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

class CustomItem {
    private val commands = ArrayList<String>()
    private val denyCommands = HashMap<String, List<String>>()
    private val item: ItemStack
    val name: String
    val slot: Int

    constructor(config: ConfigurationSection, name: String) {
        this.commands.addAll(config.getStringList("commands"))

        val item = TorosamyCoreAPI.generateItem(config)

        val meta = item.itemMeta
        meta.setEnchantmentGlintOverride(false)
        item.itemMeta = meta

        this.item = item

        this.slot = config.getInt("slot")
        this.name = name

        val section = config.getConfigurationSection("denyCommands") ?: return
        section.getKeys(false).forEach { key ->
            this.denyCommands[key] = section.getStringList(key)
        }
    }

    fun getItem(): ItemStack {
        return item.clone()
    }

    fun runCommands(player: Player) {
        TorosamyCoreAPI.runScripts(player, commands, denyCommands)
    }
}