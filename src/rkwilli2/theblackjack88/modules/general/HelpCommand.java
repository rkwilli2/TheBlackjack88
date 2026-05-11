package rkwilli2.theblackjack88.modules.general;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import net.dv8tion.jda.api.EmbedBuilder;
import rkwilli2.theblackjack88.core.bot.BotContext;
import rkwilli2.theblackjack88.core.command.Command;
import rkwilli2.theblackjack88.core.command.CommandContext;
import rkwilli2.theblackjack88.core.command.CommandRegistry;
import rkwilli2.theblackjack88.core.config.Config;
import rkwilli2.theblackjack88.core.config.ConfigKeys;
import rkwilli2.theblackjack88.core.util.EmbedUtil;

public class HelpCommand implements Command {

	private final BotContext botContext;
	
	public HelpCommand(BotContext botContext) {
		this.botContext = botContext;
	}
	
	@Override
	public String getName() {
		return "help";
	}

	@Override
	public String getSyntax() {
		return getName()+" [moduleName]";
	}

	@Override
	public String getDescription() {
		return "Summarizes a list of modules OR commands in each module.";
	}

	@Override
	public String getModule() {
		return GeneralModule.NAME;
	}

	@Override
	public void execute(CommandContext context) {
		
		CommandRegistry registry = botContext.getCommandManager().getRegistry();
		Collection<Command> commands = registry.getAll().values();
		
		// Remove duplicates caused by aliases
		Set<Command> uniqueCommands = new HashSet<Command>(commands);
		
		String prefix = Config.getOrDefault(ConfigKeys.PREFIX, ";;");
		
		
		// --------- NO ARGS -> List Modules -----------
		if (context.getArgs().length == 0) {
			
			Set<String> modules = uniqueCommands.stream()
					.map(Command::getModule)
					.collect(Collectors.toCollection(TreeSet::new));
			
			StringBuilder description = new StringBuilder();
			
			for (String module : modules)
				description.append("- **").append(module).append("**\n");
			
			description.append("\nUse `")
				.append(prefix)
				.append("help [module]` to view commands.");
			
			context.getChannel()
				.sendMessageEmbeds(
						EmbedUtil.base()
							.setTitle("Modules")
							.setDescription(description.toString())
							.build()
				)
				.queue();
			return;
		}
		
		// ---------- WITH ARGS -> SHOW COMMANDS IN MODULE ----------------
		String targetModule = context.getArgs()[0].toLowerCase();
		
		List<Command> moduleCommands = uniqueCommands.stream()
				.filter(cmd -> cmd.getModule().equalsIgnoreCase(targetModule))
				.sorted(Comparator.comparing(Command::getName))
				.collect(Collectors.toList());
		
		if (moduleCommands.isEmpty()) {
			context.getChannel().sendMessageEmbeds(
					EmbedUtil.error(
							"No module found with name `" 
							+ targetModule + "`."
					)
					.build()
			)
			.queue();
			return;
		}
		
		EmbedBuilder embed = EmbedUtil.base().setTitle("Commands: " + targetModule);
		StringBuilder value;
		String[] aliases;
		
		for (Command cmd : moduleCommands) {
			
			value = new StringBuilder();
			
			// Syntax
			value.append("`")
				.append(prefix)
				.append(cmd.getSyntax())
				.append("`\n");
			
			// Description
			value.append(cmd.getDescription());
			
			// Aliases
			aliases = cmd.getAliases();
			if (aliases.length > 0) {
				value.append("\n*Aliases:* ");
				value.append(
						Arrays.stream(aliases)
							.map(a -> "`" + prefix + a + "`")
							.collect(Collectors.joining(", "))
				);
			}
			
			embed.addField(cmd.getName(), value.toString(), false);
				
		}
		
		context.getChannel().sendMessageEmbeds(embed.build()).queue();
	}

}
