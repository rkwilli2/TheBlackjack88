package rkwilli2.theblackjack88.modules.markov.command;

import rkwilli2.theblackjack88.core.command.Command;
import rkwilli2.theblackjack88.core.command.CommandContext;
import rkwilli2.theblackjack88.core.util.EmbedUtil;
import rkwilli2.theblackjack88.core.util.PermissionUtil;
import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.service.MarkovService;

public class MarkovLockCommand implements Command {

	private final MarkovService markovService;
	
	public MarkovLockCommand(MarkovService markovService) {
		this.markovService = markovService;
	}
	
	@Override
	public String getName() {
		return "markov-lock";
	}

	@Override
	public String getSyntax() {
		return getName();
	}

	@Override
	public String getDescription() {
		return "Disables Markov responses in the channel the command is used in.";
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
			.lockChannel(context.getChannel().getIdLong());
		
		context.getChannel()
		.sendMessageEmbeds(
				EmbedUtil.simple(
						"__**Markov Update**__",
						"I can no longer send Markov responses in this channel."
				)
				.build()
		)
		.queue();
	}

}
