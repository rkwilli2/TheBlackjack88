package rkwilli2.theblackjack88.modules.markov.command;

import rkwilli2.theblackjack88.core.command.Command;
import rkwilli2.theblackjack88.core.command.CommandContext;
import rkwilli2.theblackjack88.core.config.Config;
import rkwilli2.theblackjack88.core.config.ConfigKeys;
import rkwilli2.theblackjack88.core.util.EmbedUtil;
import rkwilli2.theblackjack88.core.util.PermissionUtil;
import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.service.MarkovService;

public class MarkovNGramCommand implements Command {
	
	private final MarkovService markovService;
	
	public MarkovNGramCommand(MarkovService markovService) {
		this.markovService = markovService;
	}
	
	@Override
	public String getName() {
		return "ngram";
	}
	
	@Override
	public String getSyntax() {
		return getName()+" [" + MarkovModule.MIN_NGRAM_SIZE + "-" + MarkovModule.MAX_NGRAM_SIZE +"]";
	}
	
	@Override
	public String getDescription() {
		return "Sets the Markov chain n-gram size.";
	}
	
	@Override
	public String getModule() {
		return MarkovModule.NAME;
	}
	
	@Override
	public void execute(CommandContext context) {
		
		if (!context.getEvent().isFromGuild())
			return;
		
		if (!markovService.getGuildService(context.getGuildId()).isEnabled()) {
			context.getChannel()
				.sendMessageEmbeds(
					EmbedUtil.error(
							"The Markov module has been disabled on this server."
					)
					.build()
				)
				.queue();
			return;
		}
		
		if (!PermissionUtil.isModerator(context.getMember())
				&& !PermissionUtil.isDev(context.getMember())) {
			context.getChannel()
				.sendMessageEmbeds(
						EmbedUtil.error(
								"You do not have permission to use this command."
						)
						.build()
				)
				.queue();
			return;
		}
		
		if (context.getArgs().length != 1) {
			context.getChannel()
				.sendMessageEmbeds(
						EmbedUtil.error(
								"Usage: " 
								+ Config.getOrDefault(ConfigKeys.PREFIX, ";;")
								+ getName()+" ["
								+ MarkovModule.MIN_NGRAM_SIZE
								+ "-"
								+MarkovModule.MAX_NGRAM_SIZE
								+ "]"
						)
						.build()
				)
				.queue();
			return;
		}
		
		int size = 0;
		
		// Verify the argument is a number
		try {
			size = Integer.parseInt(context.getArgs()[0]);
		} catch (NumberFormatException nfe) {
			context.getChannel()
				.sendMessageEmbeds(
						EmbedUtil.error(
								"N-gram size must be a number between "
								+ MarkovModule.MIN_NGRAM_SIZE 
								+ " and " 
								+ MarkovModule.MAX_NGRAM_SIZE
								+ ".")
						.build()
				)
				.queue();
			return;
		}
		
		// Verify the argument is in range
		if (size < MarkovModule.MIN_NGRAM_SIZE || size > MarkovModule.MAX_NGRAM_SIZE) {
			context.getChannel()
				.sendMessageEmbeds(
						EmbedUtil.error(
								"N-gram size must be a number between "
								+ MarkovModule.MIN_NGRAM_SIZE 
								+ " and " 
								+ MarkovModule.MAX_NGRAM_SIZE
								+ ".")
						.build()
				)
				.queue();
			return;
		}
		
		markovService
			.getGuildService(context.getGuild().getIdLong())
			.setNGramSize(size);
		
		context.getChannel()
			.sendMessageEmbeds(
					EmbedUtil.simple(
							"Markov",
							"Set n-gram size to **" + size + "**.")	
					.build()
			)
			.queue();
	}
}
