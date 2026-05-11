package rkwilli2.theblackjack88.core.command;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores and resolves commands (including aliases)
 */
public class CommandRegistry {

	private final Map<String, Command> commands;
	
	public CommandRegistry() {
		commands = new HashMap<String, Command>();
	}
	
	public void register(Command command) {
		commands.put(command.getName().toLowerCase(), command);
		
		for(String alias : command.getAliases())
			commands.put(alias.toLowerCase(), command);
	}
	
	public Command get(String name) {
		return commands.get(name.toLowerCase());
	}
	
	public Map<String, Command> getAll() {
		return commands;
	}
}
