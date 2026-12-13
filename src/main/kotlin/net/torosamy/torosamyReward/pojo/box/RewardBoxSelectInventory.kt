package net.torosamy.torosamyReward.pojo.box

import net.torosamy.torosamyCore.menu.MenuHolder
import net.torosamy.torosamyCore.utils.MessageUtil
import net.torosamy.torosamyReward.utils.ConfigUtil
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.ItemStack

class RewardBoxSelectInventory : MenuHolder {
    val rewardBox: RewardBox

    val selectItems = ArrayList<Int>()
    
    constructor(rewardBox: RewardBox) :
        super(rewardBox.menuName, rewardBox.title, rewardBox.inventory.size, true, ConfigUtil.mainConfig.fillItemSlots){
        this.rewardBox = rewardBox

        val clonedContents = arrayOfNulls<ItemStack>(rewardBox.inventory.size)
        rewardBox.inventory.contents.forEachIndexed { index, item ->
            clonedContents[index] = item?.clone()
        }

        this.inventory.contents = clonedContents

        this.inventory.setItem(53, ConfigUtil.mainConfig.rewardBoxSelectItems.clone())
    }
    

    override fun handleClick(event: InventoryClickEvent, player: Player) {
        if (rewardBox.getCounts(player.name) < 1) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.openCountInsufficient))
            player.closeInventory()
            return
        }

        val slot = event.rawSlot

        if (slot != 53) {
            if (selectItems.contains(slot)) {
                setGlint(slot, false)
                selectItems.remove(slot)
                return
            }

            if (rewardBox.contains(slot)) {
                setGlint(slot, true)
                selectItems.add(slot)
                return
            }

            if (event.isLeftClick) {
                rewardBox.runLeftScript(player, slot)
                return
            }

            if (event.isRightClick) {
                rewardBox.runRightScript(player, slot)
                return
            }
            return
        }


        if(selectItems.size == rewardBox.counts) {
            rewardBox.reward(player, this.selectItems)
            rewardBox.reduceCounts(player.name, 1)
            player.closeInventory()
            return
        }

        val message = ConfigUtil.langConfig.invalidSelectAmount
            .replace("%right_amount%", rewardBox.counts.toString())
            .replace("%error_amount%", selectItems.size.toString())

        player.sendMessage(MessageUtil.component(message))
        player.closeInventory()
        return
    }

    override fun handleCloseGUI(event: InventoryCloseEvent, player: Player) {
        return
    }

    fun setGlint(slot: Int, glint: Boolean) {
        val item = this.inventory.getItem(slot) ?: return
        val meta = item.itemMeta ?: return
        meta.setEnchantmentGlintOverride(glint)
        item.itemMeta = meta
    }
}