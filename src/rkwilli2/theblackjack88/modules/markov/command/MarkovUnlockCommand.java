package rkwilli2.theblackjack88.modules.markov.command;

import rkwilli2.theblackjack88.core.command.Command;
import rkwilli2.theblackjack88.core.command.CommandContext;
import rkwilli2.theblackjack88.core.util.EmbedUtil;
import rkwilli2.theblackjack88.core.util.PermissionUtil;
import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.service.MarkovService;

public class MarkovUnlockCommand implements Command {

private final MarkovService markovService;
	
	public MarkovUnlockCommand(MarkovService markovService) {
		this.markovService = markovService;
	}
	
	@Override
	public String getName() {
		return "markov-unlock";
	}

	@Override
	public String getSyntax() {
		return getName();
	}

	@Override
	public String getDescription() {
		return "Enables Markov responses in the channel the command is used in. "
				+ "Channels are unlocked by default.";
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
		
		markovService.getGuildService(context.getGuild().getIdLong())
			.unlockChannel(context.getChannel().getIdLong());
		
		context.getChannel()
		.sendMessageEmbeds(
				EmbedUtil.simple(
						"__**Markov Update**__",
						"Unlocked Markov responses in this channel."
				)
				.build()
		)
		.queue();
	}
	
}
