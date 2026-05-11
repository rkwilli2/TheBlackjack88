package rkwilli2.theblackjack88.modules.markov.command;

import rkwilli2.theblackjack88.core.command.Command;
import rkwilli2.theblackjack88.core.command.CommandContext;
import rkwilli2.theblackjack88.core.config.Config;
import rkwilli2.theblackjack88.core.config.ConfigKeys;
import rkwilli2.theblackjack88.core.util.EmbedUtil;
import rkwilli2.theblackjack88.core.util.PermissionUtil;
import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.service.GuildMarkovService;
import rkwilli2.theblackjack88.modules.markov.service.MarkovService;

public class MarkovDeleteCommand implements Command {

	private final MarkovService markovService;
	
	public MarkovDeleteCommand(MarkovService markovService) {
		this.markovService = markovService;
	}
	
	@Override
	public String getName() {
		return "markov-delete";
	}
	
	@Override
	public String getSyntax() {
		return getName()+" [keyword]";
	}
	
	@Override
	public String getDescription() {
		return "Deletes training data containing a keyword.";
	}
	
	@Override
	public String getModule() {
		return MarkovModule.NAME;
	}
	
	@Override
	public void execute(CommandContext context) {

	    if (!context.getEvent().isFromGuild())
	        return;

	    GuildMarkovService guildService =
	            markovService.getGuildService(context.getGuildId());

	    if (!guildService.isEnabled()) {
	        context.getChannel()
	                .sendMessageEmbeds(
	                        EmbedUtil.error(
	                                "The Markov module has been disabled on this server."
	                        ).build()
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

	    String keyword = context.getArgs()[0];

	    int count = guildService.deleteKeyword(keyword);

	    guildService.rebuildAllChains();

	    context.getChannel()
	            .sendMessageEmbeds(
	                    EmbedUtil.simple(
	                            "__**Markov Updated**__",
	                            "Deleted training data containing keyword: `"
	                                    + keyword
	                                    + "`.\n\n"
	                                    + "Number of Messages Deleted: "
	                                    + count
	                    ).build()
	            )
	            .queue();
	}
	
}
