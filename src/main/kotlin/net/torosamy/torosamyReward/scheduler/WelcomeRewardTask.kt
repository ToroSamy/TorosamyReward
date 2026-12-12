package net.torosamy.torosamyReward.scheduler


import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyReward.TorosamyReward
import net.torosamy.torosamyReward.utils.ConfigUtil
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.scheduler.BukkitTask

class WelcomeRewardTask(private val player: Player) : BukkitRunnable() {
    companion object{
        private val refuseRewardList = ArrayList<String>()
        
        private var valid = false
        
        private var task: BukkitTask? = null

        fun isValid(): Boolean {
            return valid
        }
        
        fun canReward(playerName: String): Boolean {
            return refuseRewardList.contains(playerName)
        }
        
        fun reward(player: Player) {
            TorosamyCoreAPI.runScripts(player, ConfigUtil.mainConfig.firstJoin.welcomeReward.actions)
            refuseRewardList.add(player.name)
        }
        
        fun start(player: Player) {
            this.refuseRewardList.add(player.name)
            this.task = WelcomeRewardTask(player)
                .runTaskTimerAsynchronously(TorosamyReward.getInstance(),0,20L)
        }
    }

    private var remainTime: Int = ConfigUtil.mainConfig.firstJoin.welcomeReward.time
    
    fun init() {
        valid = false
        this.cancel()
        refuseRewardList.clear()
    }
    
    override fun run() {
        if (!player.isOnline) {
            init()
            return
        }
        
        if(remainTime > 0) {
            remainTime--
            valid = true
            return
        }

        init()
    }
}