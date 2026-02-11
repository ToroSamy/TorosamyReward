package net.torosamy.torosamyReward.pojo.box

import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder

class RewardBoxMenuHolder: InventoryHolder {
    companion object {
        public val SELECT_INVENTORY_HOLDER = RewardBoxMenuHolder()
        
        public fun isHolder(inventory: Inventory): Boolean {
            return inventory.holder is RewardBoxMenuHolder
        }
    }
    
    override fun getInventory(): Inventory {
        throw UnsupportedOperationException("This InventoryHolder is only used as a marker.");
    }
    
    
}