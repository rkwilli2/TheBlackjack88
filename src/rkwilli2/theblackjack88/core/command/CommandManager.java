package rkwilli2.theblackjack88.core.command;

import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import rkwilli2.theblackjack88.core.config.Config;
import rkwilli2.theblackjack88.core.config.ConfigKeys;

public class CommandManager {

	private final CommandRegistry registry;
	private final CommandParser parser;
	
	public CommandManager() {
		this.registry = new CommandRegistry();
		this.parser = new CommandParser();
	}
	
	public void register(Command command) {
		registry.register(command);
	}
	
	public void handle(MessageReceivedEvent event) {
		
		// Ignore bots
		if (event.getAuthor().isBot())
			return;
		
		String prefix = Config.getOrDefault(ConfigKeys.PREFIX, ";;");
		String content = event.getMessage().getContentRaw();
		
		CommandParser.ParsedCommand parsed = parser.parse(content, prefix);
		if (parsed == null)
			return;
		
		Command command = registry.get(parsed.getName());
		if (command == null)
			return;
		
		CommandContext context = new CommandContext(
				event,
				parsed.getName(),
				parsed.getArgs()
		);
		
		try {
			command.execute(context);
		} catch (Exception e) {
			e.printStackTrace();
			context.getChannel().sendMessage("An error occured. Fuck you, bitch! - Bojack");
		}
		
	}
	
	public CommandRegistry getRegistry() {
		return registry;
	}
	
}
