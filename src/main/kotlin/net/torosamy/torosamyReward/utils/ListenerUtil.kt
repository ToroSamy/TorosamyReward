package net.torosamy.torosamyReward.utils


import net.torosamy.torosamyReward.TorosamyReward
import net.torosamy.torosamyReward.listener.ActionRewardListener
import net.torosamy.torosamyReward.listener.FirstJoinListener
import net.torosamy.torosamyReward.listener.TimeCommandListener


object ListenerUtil {
    val firstJoinListener = FirstJoinListener()
    val timeCommandListener = TimeCommandListener()
    val actionRewardListener = ActionRewardListener()

    fun registerListener() {
        TorosamyReward.plugin.server.pluginManager.registerEvents(actionRewardListener, TorosamyReward.plugin)
        TorosamyReward.plugin.server.pluginManager.registerEvents(firstJoinListener, TorosamyReward.plugin)
        TorosamyReward.plugin.server.pluginManager.registerEvents(timeCommandListener, TorosamyReward.plugin)
   }
}