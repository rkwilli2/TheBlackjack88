package rkwilli2.theblackjack88.modules.markov.command;

import rkwilli2.theblackjack88.core.command.Command;
import rkwilli2.theblackjack88.core.command.CommandContext;
import rkwilli2.theblackjack88.core.config.Config;
import rkwilli2.theblackjack88.core.config.ConfigKeys;
import rkwilli2.theblackjack88.core.util.EmbedUtil;
import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.service.MarkovService;

public class MarkovInfoCommand implements Command {

	private final MarkovService markovService;
	
	public MarkovInfoCommand(MarkovService markovService) {
		this.markovService = markovService;
	}
	
	@Override
	public String getName() {
		return "markov-info";
	}

	@Override
	public String getSyntax() {
		return getName();
	}

	@Override
	public String getDescription() {
		return "Wanna know how the server is getting Kov'd? Use me!";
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
		
		int ngramSize = markovService.getGuildService(
											context.getGuild()
											.getIdLong()
								).getNGramSize();
		
		int rate = markovService.getGuildService(
											context.getGuild()
											.getIdLong()
								).getResponseRate();
		
		int impersonationRate = markovService.getGuildService(
											context.getGuild()
											.getIdLong()
								).getImpersonationRate();
		
		int numImpersonations = markovService.getGuildService(
											context.getGuild()
											.getIdLong()
								).getMarkovUsers().size();
		
		context.getChannel()
		.sendMessageEmbeds(
				EmbedUtil.simple(
						"__How is YOUR SERVER getting Kov'd?__",
						"**N-Gram Size:** "
						+ ngramSize
						+ "\n**Response Rate:** ~1 in "
						+ rate
						+ " messages are Kov'd"
						+ "\n**Impersonation Rate:** ~1 in "
						+ impersonationRate
						+ " kov'd messages are impersonations"
						+ "\n**Number of Markov'd Users:** "
						+ numImpersonations
				)
				.addField(
						"__How I Work__"
						, "Every message less than 500 characters that a users sends is observed by the bot. "
						+ "If the message starts with `"
								+ Config.getOrDefault(ConfigKeys.PREFIX, ";;")
						+ "`, then it will not be saved. "
						+ "Each message is used as training data in a Markov chain. "
						+ "All servers have a separate chain, and no data is shared between servers. "
						+ "The markov-block command will permanently erase all your training data in a server's chain and not collect your messages until unblocked. "
						+ "**You must do this in each server you share with the bot if you want to not have any data collected.**"
						+ "\n\nIf a user is on the Markov'd Users list, their contributed training data alone is used on a new chain and **the bot may respond using your profile picture and nickname** with `(BOT)` in the nickname and no role colors. "
						+ "You can remove yourself from this list anytime using markov remove, but only those with permissions can add to this list. "
						+ "**Removing yourself from the list does not block you from the bot.**"
						+ "\n\nIf a keyword is deleted, then ALL messages containing that keyword will be permanently deleted."
						, false)
				.build()
		)
		.queue();
		
	}

}
