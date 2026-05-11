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

public class MarkovBlockCommand implements Command {

	private final MarkovService markovService;
	
	public MarkovBlockCommand(MarkovService markovService) {
		this.markovService = markovService;
	}

	@Override
	public String getName() {
		return "markov-block";
	}

	@Override
	public String getSyntax() {
		return getName() + " [optional: @user]";
	}

	@Override
	public String getDescription() {
		return "***Permanently deletes training data*** for a specific user and "
				+ "ignores their messages until they are unblocked.";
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
	                        ).build()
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
	                        ).build()
	                )
	                .queue();
	        return;
	    }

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

	    if (!PermissionUtil.isModerator(context.getMember())
	            && !PermissionUtil.isDev(context.getMember())
	            && target.getIdLong() != context.getAuthorId()) {

	        context.getChannel()
	                .sendMessageEmbeds(
	                        EmbedUtil.error(
	                                "You do not have permission to use this command."
	                        ).build()
	                )
	                .queue();
	        return;
	    }

	    markovService
	            .getGuildService(context.getGuildId())
	            .addBlockedUser(target.getIdLong());

	    markovService
	            .getGuildService(context.getGuildId())
	            .rebuildAllChains();
	    
	    context.getChannel()
        .sendMessageEmbeds(
                EmbedUtil.simple(
                		"__**Markov Update**__",
                        "Permanently deleted `"
                        + target.getUser().getEffectiveName()
                        + "`'s training data from the server."
                        + "This user's messages will not be collected until they use `"
                        + Config.getOrDefault(ConfigKeys.PREFIX, ";;")
                        + "markov-unblock`."
                ).build()
        )
        .queue();

	}
	
}
