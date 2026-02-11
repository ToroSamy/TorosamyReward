package net.torosamy.torosamyScript.utils


import net.torosamy.torosamyCore.commands.CommandManager
import net.torosamy.torosamyReward.TorosamyReward
import net.torosamy.torosamyReward.commands.AdminCommands

object CommandUtil {
    private val commanderManager: CommandManager = CommandManager(TorosamyReward.plugin)

    public val ADMIN_COMMANDS: AdminCommands = AdminCommands()
    
    fun registerCommand() {
        commanderManager.annotationParser.parse(ADMIN_COMMANDS)
    }
}