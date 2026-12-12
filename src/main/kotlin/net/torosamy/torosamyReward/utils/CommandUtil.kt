package net.torosamy.torosamyScript.utils


import net.torosamy.torosamyCore.commands.CommandManager
import net.torosamy.torosamyReward.TorosamyReward
import net.torosamy.torosamyReward.commands.AdminCommands
import net.torosamy.torosamyReward.commands.BoxCommands
import net.torosamy.torosamyReward.commands.KitCommands

object CommandUtil {
    private val commanderManager: CommandManager = CommandManager(TorosamyReward.getInstance())

    val ADMIN_COMMANDS: AdminCommands = AdminCommands()
    val BOX_COMMANDS: BoxCommands = BoxCommands()
    val KIT_COMMANDS: KitCommands = KitCommands()

    fun registerCommand() {
        commanderManager.annotationParser.parse(ADMIN_COMMANDS)
        commanderManager.annotationParser.parse(BOX_COMMANDS)
        commanderManager.annotationParser.parse(KIT_COMMANDS)
    }
}