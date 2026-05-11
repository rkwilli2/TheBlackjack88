package rkwilli2.theblackjack88.modules.markov.command;

import rkwilli2.theblackjack88.core.command.Command;
import rkwilli2.theblackjack88.core.command.CommandContext;
import rkwilli2.theblackjack88.core.util.EmbedUtil;
import rkwilli2.theblackjack88.core.util.PermissionUtil;
import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.service.MarkovService;

public class MarkovToggleCommand implements Command {
	
	private final MarkovService markovService;

	public MarkovToggleCommand(MarkovService markovService) {
		this.markovService = markovService;
	}

	@Override
	public String getName() {
		return "markov-toggle";
	}

	@Override
	public String getSyntax() {
		return getName();
	}

	@Override
	public String getDescription() {
		return "Toggles the functionality of the module (collecting messages, sending kov'd messages, etc.).";
	}

	@Override
	public String getModule() {
		return MarkovModule.NAME;
	}

	@Override
	public void execute(CommandContext context) {

		if (!context.getEvent().isFromGuild())
			return;

		if (!PermissionUtil.isOwner(context.getMember())
				&& !PermissionUtil.isDev(context.getMember())) {
			
			context.getChannel()
			.sendMessageEmbeds(
					EmbedUtil.error(
							"Only the owner of the server can toggle the Markov module."
					)
					.build()
			)
			.queue();
			return;
		}
		
		boolean isEnabled = markovService.getGuildService(context.getGuildId()).isEnabled();
		markovService.getGuildService(context.getGuildId()).setEnabled(!isEnabled);
		
		context.getChannel()
		.sendMessageEmbeds(
				EmbedUtil.simple(
						"__**Markov Toggled**__",
						"Markov Module Enabled set to `" + !isEnabled + "`."
				)
				.build()
		)
		.queue();
		
	}
}
