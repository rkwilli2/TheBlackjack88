package rkwilli2.theblackjack88.core.bot;

import net.dv8tion.jda.api.JDA;
import rkwilli2.theblackjack88.core.command.CommandManager;
import rkwilli2.theblackjack88.core.module.ModuleManager;

/**
 * Serves as a "dependency container" for modules
 */
public class BotContext {

	private final JDA jda;
	private final CommandManager commandManager;
	private final ModuleManager moduleManager;
	
	public BotContext(JDA jda, CommandManager commandManager, ModuleManager moduleManager) {
		this.jda = jda;
		this.commandManager = commandManager;
		this.moduleManager = moduleManager;
	}
	
	public JDA getJDA() {
		return jda;
	}
	
	public CommandManager getCommandManager() {
		return commandManager;
	}
	
	public ModuleManager getModuleManager() {
		return moduleManager;
	}
}
