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
        TorosamyReward.getInstance().server.pluginManager.registerEvents(actionRewardListener, TorosamyReward.getInstance())
        TorosamyReward.getInstance().server.pluginManager.registerEvents(firstJoinListener, TorosamyReward.getInstance())
        TorosamyReward.getInstance().server.pluginManager.registerEvents(timeCommandListener, TorosamyReward.getInstance())
   }
}