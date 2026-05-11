package rkwilli2.theblackjack88.modules.markov.command;

import net.dv8tion.jda.api.entities.Member;
import rkwilli2.theblackjack88.core.command.Command;
import rkwilli2.theblackjack88.core.command.CommandContext;
import rkwilli2.theblackjack88.core.config.Config;
import rkwilli2.theblackjack88.core.config.ConfigKeys;
import rkwilli2.theblackjack88.core.util.EmbedUtil;
import rkwilli2.theblackjack88.core.util.PermissionUtil;
import rkwilli2.theblackjack88.core.util.UserResolverUtil;
import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.service.MarkovService;

public class MarkovUnblockCommand implements Command {


	private final MarkovService markovService;
	
	public MarkovUnblockCommand(MarkovService markovService) {
		this.markovService = markovService;
	}

	@Override
	public String getName() {
		return "markov-unblock";
	}

	@Override
	public String getSyntax() {
		return getName();
	}

	@Override
	public String getDescription() {
		return "Unblocks you from Markov functionality and allows your messages to be used as training data.";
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
		
		if (PermissionUtil.isDev(context.getMember()) && context.getArgs().length > 0) {
			
			Member target = UserResolverUtil.resolve(
		            context.getGuild(),
		            context.getArgs()[0]
		    );

		    if (target == null) {
		        context.getChannel()
		                .sendMessageEmbeds(
		                        EmbedUtil.error(
		                                "Couldn't find user `"
		                                        + context.getArgs()[0]
		                                        + "`."
		                        ).build()
		                )
		                .queue();
		        return;
		    }
		    
		    markovService
			.getGuildService(context.getGuild().getIdLong())
			.removeBlockedUser(target.getIdLong());
			
		    context.getChannel()
					.sendMessageEmbeds(
							EmbedUtil.simple(
									"__**Markov Updated**__",
									"`"
									+ target.getEffectiveName()
									+ "`'s messages may now be used as training data."
							)
					.build()
				)
				.queue();
			
			return;
		}
		
		markovService
			.getGuildService(context.getGuild().getIdLong())
			.removeBlockedUser(context.getAuthorId());
			
		context.getChannel()
					.sendMessageEmbeds(
							EmbedUtil.simple(
									"__**Markov Updated**__",
									"Your messages may now be used as training data."
							)
					.build()
				)
				.queue();
	}
}
