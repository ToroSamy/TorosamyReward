package net.torosamy.torosamyReward.scheduler

import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyReward.pojo.TimeCommand
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitRunnable

class TimeCommandTask : BukkitRunnable {
    private var countdown: Int = 0
    
    private val timeCommand: TimeCommand
    
    private val player: Player
    
    constructor(player: Player, timeCommand: TimeCommand) {
        this.player = player
        this.timeCommand = timeCommand
    }
    
    override fun run() {
        if (timeCommand.seconds < 1) {
            cancel()
            return
        }

        if (countdown != timeCommand.seconds) {
            countdown ++
            return
        }

        countdown = 0
        
        TorosamyCoreAPI.runScripts(player, timeCommand.commands, timeCommand.denyCommands, timeCommand.holders)
    }
}