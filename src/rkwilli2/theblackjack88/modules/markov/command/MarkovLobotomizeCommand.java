package rkwilli2.theblackjack88.modules.markov.command;

import rkwilli2.theblackjack88.core.command.Command;
import rkwilli2.theblackjack88.core.command.CommandContext;
import rkwilli2.theblackjack88.core.util.EmbedUtil;
import rkwilli2.theblackjack88.core.util.PermissionUtil;
import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.persistence.MarkovRepository;
import rkwilli2.theblackjack88.modules.markov.service.GuildMarkovService;
import rkwilli2.theblackjack88.modules.markov.service.MarkovService;

public class MarkovLobotomizeCommand implements Command {

	private final MarkovService markovService;
	private final MarkovRepository markovRespository;
	
	public MarkovLobotomizeCommand(MarkovService markovService, MarkovRepository markovRepository) {
		this.markovService = markovService;
		this.markovRespository = markovRepository;
	}
	
	@Override
	public String getName() {
		return "lobotomize";
	}

	@Override
	public String getSyntax() {
		return getName();
	}

	@Override
	public String getDescription() {
		return "Permanently deletes all markov-related data stored from this server aside from configurations.";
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
	                                "Only the owner of the server can delete the server's data."
	                        ).build()
	                )
	                .queue();
	        return;
	    }

	    GuildMarkovService guildService =
	            markovService.getGuildService(context.getGuildId());

	    guildService.getData().getCorpus().clear();
	    guildService.getData().getBlockedUsers().clear();
	    guildService.getData().getMarkovUsers().clear();

	    guildService.rebuildAllChains();

	    markovRespository.saveGuild(guildService.getData());

	    System.out.println(
	            "[MarkovModule] Lobotomized Server "
	                    + context.getGuildId()
	    );

	    context.getChannel()
	            .sendMessageEmbeds(
	                    EmbedUtil.simple(
	                            "__**Markov Lobotomized**__",
	                            "Data cleared for server `"
	                                    + context.getGuildId()
	                                    + "`."
	                    ).build()
	            )
	            .queue();
	}

}
