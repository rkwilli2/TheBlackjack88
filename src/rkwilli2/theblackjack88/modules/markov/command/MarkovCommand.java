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
import rkwilli2.theblackjack88.modules.markov.service.GuildMarkovService;
import rkwilli2.theblackjack88.modules.markov.service.MarkovService;

public class MarkovCommand implements Command {

	private final MarkovService markovService;
	
	public MarkovCommand(MarkovService markovService) {
		this.markovService = markovService;
	}
	
	@Override
	public String getName() {
		return "markov";
	}
	
	@Override
	public String getSyntax() {
		return getName()+" [add/remove/list] [optional: @user]";
	}
	
	@Override
	public String getDescription() {
		return "Adds/removes to the Markov'd User list, or simply see who's on it.";
	}
	
	@Override
	public String getModule() {
		return MarkovModule.NAME;
	}
	
	@Override
	public void execute(CommandContext context) {
		
		if (!context.getEvent().isFromGuild())
			return;
		
		GuildMarkovService guildService = markovService.getGuildService(context.getGuildId());
		
		// Respect disabled service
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
		
		// Must have an argument
		if (context.getArgs().length < 1) {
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
		
		// List command
		String action = context.getArgs()[0].toLowerCase();
	    if (action.equals("list")) {
	    	StringBuilder list = new StringBuilder();
	    	for (int i = 0; i < guildService.getMarkovUsers().size(); i++) {

	    	    long userId = guildService.getMarkovUsers().get(i);
	    	    Member member = null;

	    	    try {
	    	        member = context.getGuild()
	    	                .retrieveMemberById(userId)
	    	                .complete();

	    	    } catch (Exception ignored) {}

	    	    if (member == null) 
	    	        list.append(userId);
	    	    else
	    	        list.append(member.getUser().getName());

	    	    if (i < guildService.getMarkovUsers().size() - 1) 
	    	        list.append(",\n");
	    	}

	    	if (list.isEmpty()) {
	    	    list.append("No Markov'd users.");
	    	}

	        context.getChannel()
	                .sendMessageEmbeds(
	                        EmbedUtil.simple(
	                                "__**Markov Users**__",
	                                list.toString()
	                        ).build()
	                )
	                .queue();

	        return;
	    }
	    
	    // It must be remove/add now, check for 2nd argument
	    if (context.getArgs().length < 2) {
	        context.getChannel()
	                .sendMessageEmbeds(
	                        EmbedUtil.error(
	                                "You must specify a user."
	                        ).build()
	                )
	                .queue();
	        return;
	    }
	    
	    // Resolve the user
	    Member target = UserResolverUtil.resolve(
	            context.getGuild(),
	            context.getArgs()[1]
	    );
	    
	    // Couldn't find the user
	    if (target == null) {
	        context.getChannel()
	                .sendMessageEmbeds(
	                        EmbedUtil.error(
	                                "Could not find user `"
	                                        + context.getArgs()[1]
	                                        + "`."
	                        ).build()
	                )
	                .queue();
	        return;
	    }
	    
	    switch (action) {
	    
	    	case "add":
	    		
	    		// Must be a mod or dev to add a user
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
	    		
	    		// Check # of currently impersonated users
	    		if (guildService.getMarkovUsers().size() >= MarkovModule.MAX_IMPERSONATIONS) {
	                context.getChannel()
	                        .sendMessageEmbeds(
	                                EmbedUtil.error(
	                                        "Cannot have more than "
	                                                + MarkovModule.MAX_IMPERSONATIONS
	                                                + " Markov'd users."
	                                ).build()
	                        )
	                        .queue();
	                return;
	            }
	    		
	    		// Cannot markov a blocked user
	    		if (guildService.getBlockedUsers().contains(target.getIdLong())) {
	                context.getChannel()
	                        .sendMessageEmbeds(
	                                EmbedUtil.error(
	                                        "Cannot Markov a blocked user."
	                                ).build()
	                        )
	                        .queue();
	                return;
	            }
	    		
	    		// Now it's all good
	    		guildService.addMarkovUser(target.getIdLong());
	            context.getChannel()
	                    .sendMessageEmbeds(
	                            EmbedUtil.simple(
	                                    "__**Markov Updated**__",
	                                    "Added **"
	                                            + target.getEffectiveName()
	                                            + "** as a Markov'd user."
	                            ).build()
	                    )
	                    .queue();

	            break;
	    
	            
	    	case "remove":
	    		
	    		// Check if the user is mod, is dev, or user is trying to remove themself
	    		if (!PermissionUtil.isModerator(context.getMember())
	                    && !PermissionUtil.isDev(context.getMember())
	                    && target.getIdLong() != context.getAuthorId()) {

	                context.getChannel()
	                        .sendMessageEmbeds(
	                                EmbedUtil.error(
	                                        "You do not have permission to remove this user."
	                                ).build()
	                        )
	                        .queue();
	                return;
	            }
	    		
	    		// Should be good to remove
	    		guildService.removeMarkovUser(target.getIdLong());
	            guildService.rebuildAllChains();

	            context.getChannel()
	                    .sendMessageEmbeds(
	                            EmbedUtil.simple(
	                                    "__**Markov Updated**__",
	                                    "Removed **"
	                                            + target.getEffectiveName()
	                                            + "** as a Markov'd user."
	                            ).build()
	                    )
	                    .queue();

	            break;
	            
	        // Action doesn't exist
	    	default:
	        	
	    		context.getChannel()
                .sendMessageEmbeds(
                        EmbedUtil.error(
                                "Usage: "
                                        + Config.getOrDefault(ConfigKeys.PREFIX, ";;")
                                        + getSyntax()
                        ).build()
                )
                .queue();
	    }
	}
}
