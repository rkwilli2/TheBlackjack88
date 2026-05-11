package rkwilli2.theblackjack88.modules.markov.command;

import java.util.List;
import java.util.Random;

import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import rkwilli2.theblackjack88.core.command.Command;
import rkwilli2.theblackjack88.core.command.CommandContext;
import rkwilli2.theblackjack88.core.util.EmbedUtil;
import rkwilli2.theblackjack88.core.util.UserResolverUtil;
import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.service.GuildMarkovService;
import rkwilli2.theblackjack88.modules.markov.service.MarkovService;
import rkwilli2.theblackjack88.modules.markov.service.WebhookService;

public class MarkovKovCommand implements Command {

	private final MarkovService markovService;
	private final WebhookService webhookService;
	private final Random RANDOM;
	
	public MarkovKovCommand(MarkovService markovService, WebhookService webhookService) {
		this.markovService = markovService;
		this.webhookService = webhookService;
		this.RANDOM = new Random();
	}

	@Override
	public String getName() {
		return "kov";
	}

	@Override
	public String getSyntax() {
		return getName() + " [optional: user]";
	}

	@Override
	public String getDescription() {
		return "Forcibly makes the bot respond as a Kov'd user. Responds regularly if not possible.";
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

	    if (!(context.getChannel() instanceof GuildMessageChannel channel)) {
	        return;
	    }

	    List<Long> users = guildService.getMarkovUsers();

	    if (users.isEmpty()) {
	        attemptServerMarkov(context.getEvent(), guildService);
	        return;
	    }

	    if (context.getArgs().length == 0) {
	        attemptUserMarkov(context.getEvent(), guildService);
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
	                                "This user could not be found."
	                        ).build()
	                )
	                .queue();
	        return;
	    }

	    String msg = guildService.generateUserMessage(target.getIdLong());

	    if (msg == null || msg.isBlank()) {
	        attemptServerMarkov(context.getEvent(), guildService);
	        return;
	    }

	    webhookService.sendAsUser(channel, target, msg);
	}
	
	// -------------- SERVER CHAIN RESPONSE -------------
		private void attemptServerMarkov(MessageReceivedEvent event, GuildMarkovService guildService) {
			String generated = guildService.generateServerMessage();
			
			if (generated == null || generated.isBlank())
				return;
			
			event.getChannel().sendMessage(generated).queue();	
		}
		
		// -------------- USER CHAIN RESPONSE ----------------
		private void attemptUserMarkov(MessageReceivedEvent event, GuildMarkovService guildService) {
			List<Long> users = guildService.getMarkovUsers();
			
			if (users.isEmpty()) {
				attemptServerMarkov(event, guildService);
				return;
			}
			
			long userId = users.get(RANDOM.nextInt(users.size()));
			
			String generated = guildService.generateUserMessage(userId);
			
			if (generated == null || generated.isBlank()) {
				attemptServerMarkov(event, guildService);
				return;
			}
			
			Member member = event.getGuild().getMemberById(userId);
			
			if (member == null) {
				attemptServerMarkov(event, guildService);
				return;
			}
			
			GuildMessageChannel channel = event.getChannel().asGuildMessageChannel();
			webhookService.sendAsUser(channel, member, generated);

		}
	
}
