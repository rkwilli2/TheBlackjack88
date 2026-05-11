package rkwilli2.theblackjack88.modules.markov.command;

import rkwilli2.theblackjack88.core.command.Command;
import rkwilli2.theblackjack88.core.command.CommandContext;
import rkwilli2.theblackjack88.core.config.Config;
import rkwilli2.theblackjack88.core.config.ConfigKeys;
import rkwilli2.theblackjack88.core.util.EmbedUtil;
import rkwilli2.theblackjack88.core.util.PermissionUtil;
import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.service.MarkovService;

public class MarkovImpersonationRateCommand implements Command {

	private final MarkovService markovService;

	public MarkovImpersonationRateCommand(MarkovService markovService) {
		this.markovService = markovService;
	}

	@Override
	public String getName() {
		return "markov-impersonation-rate";
	}

	@Override
	public String getSyntax() {
		return getName() +" [integer from 1-" + MarkovModule.MAX_IMPERSONATION_RATE + "]";
	}

	@Override
	public String getDescription() {
		return "Sets the rate at which the bot responds to ~1 in [INPUT] messages.";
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
								+ getSyntax()
					)
					.build()
			)
			.queue();
			
			return;
		}

		int rate = 0;

		// Verify the argument is an integer
		try {
			rate = Integer.parseInt(context.getArgs()[0]);
		} catch (NumberFormatException nfe) {
			context.getChannel()
			.sendMessageEmbeds(
					EmbedUtil.error(
								"Rate can be no smaller than 1 in "
								+ MarkovModule.MAX_IMPERSONATION_RATE 
								+ "."
					)
					.build()
			)
			.queue();
			
			return;
		}

		if (rate < 1 || rate > MarkovModule.MAX_IMPERSONATION_RATE) {

		    context.getChannel()
		            .sendMessageEmbeds(
		                    EmbedUtil.error(
		                            "Rate must be between 1 and "
		                                    + MarkovModule.MAX_IMPERSONATION_RATE
		                                    + "."
		                    ).build()
		            )
		            .queue();

		    return;
		}

		markovService
		.getGuildService(context.getGuild().getIdLong())
		.setImpersonationRate(rate);

		context.getChannel()
		.sendMessageEmbeds(
				EmbedUtil.simple(
						"**__Markov Update__**",
						"Set rate to **1 in " + rate + "**.")	
				.build()
				)
		.queue();
	}

}
