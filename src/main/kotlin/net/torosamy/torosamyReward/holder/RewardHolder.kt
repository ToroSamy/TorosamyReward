package net.torosamy.torosamyReward.holder

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import net.torosamy.torosamyReward.TorosamyReward
import net.torosamy.torosamyReward.api.RewardAPI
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
        return TorosamyReward.plugin.description.version
    }

    override fun onRequest(player: OfflinePlayer, params: String): String? {
        val split = params.split("_")

        if (split.size != 2) {
            return "0"
        }
        
        if ("box" == split[0]) {
            val rewardBox = RewardAPI.getRewardBox(split[1]) ?: return "0"

            return rewardBox.getCounts(player.name).toString()
        }

        if ("kit" == split[0]) {
            val kit = RewardAPI.getKits(split[1]) ?: return "0"

            return kit.getCounts(player.name).toString()
        }
        
        return "0"
    }

    override fun onPlaceholderRequest(player: Player, identifier: String): String? {
        return onRequest(player, identifier)
    }

}