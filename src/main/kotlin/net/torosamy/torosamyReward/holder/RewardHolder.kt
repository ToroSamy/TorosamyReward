package net.torosamy.torosamyReward.holder

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import net.torosamy.torosamyCore.menu.MenuHolder
import net.torosamy.torosamyReward.TorosamyReward
import net.torosamy.torosamyReward.api.RewardAPI
import net.torosamy.torosamyReward.pojo.box.RewardBox
import net.torosamy.torosamyReward.pojo.kit.RewardKit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

class RewardHolder : PlaceholderExpansion() {
    override fun getIdentifier(): String {
        return "reward"
    }

    override fun getAuthor(): String {
        return "Torosamy"
    }

    override fun getVersion(): String {
        return TorosamyReward.getInstance().description.version
    }

    override fun onRequest(player: OfflinePlayer, params: String): String? {
        val split = params.split("_")

        if (split.size != 2) {
            return "0"
        }
        
        if ("box" == split[0]) {
            val rewardBox = MenuHolder.getMenu(split[1], RewardBox::class.java) ?: return "0"

            return rewardBox.getCounts(player.name).toString()
        }

        if ("kit" == split[0]) {
            val kit = MenuHolder.getMenu(split[1], RewardKit::class.java) ?: return "0"

            return kit.getCounts(player.name).toString()
        }
        
        return "0"
    }

    override fun onPlaceholderRequest(player: Player, identifier: String): String? {
        return onRequest(player, identifier)
    }

}