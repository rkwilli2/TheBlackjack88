package rkwilli2.theblackjack88.modules.markov.listener;

import java.util.List;
import java.util.Random;

import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message.MentionType;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import rkwilli2.theblackjack88.core.config.Config;
import rkwilli2.theblackjack88.core.config.ConfigKeys;
import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.service.GuildMarkovService;
import rkwilli2.theblackjack88.modules.markov.service.MarkovService;
import rkwilli2.theblackjack88.modules.markov.service.MessageCollectionService;
import rkwilli2.theblackjack88.modules.markov.service.WebhookService;

public class MarkovMessageListener extends ListenerAdapter {
	
	private static final Random RANDOM = new Random();
	
	private final MarkovService markovService;
	private final WebhookService webhookService;
	
	public MarkovMessageListener(MarkovService markovService, WebhookService webhookService) {
		this.markovService = markovService;
		this.webhookService = webhookService;
	}

	@Override
	public void onMessageReceived(MessageReceivedEvent event) {
		
		// Ignore bots/webhooks
		if (event.getAuthor().isBot())
			return;
		
		// Ignore DMs
		if (!event.isFromGuild())
			return;
		
		String content = event.getMessage().getContentRaw();
		
		String prefix = Config.getOrDefault(ConfigKeys.PREFIX, ";;");
		
		// Ignore messages starting with the prefix as training data
		boolean isCommand = content.startsWith(prefix);
		
		long guildId = event.getGuild().getIdLong();
		GuildMarkovService guildService = markovService.getGuildService(guildId);
		
		// Respect enabled/disabled markov functionality
		if (!guildService.isEnabled())
			return;
		
		// Collect training data & respect blocked users
		if (!(isCommand || guildService.getBlockedUsers().contains(event.getAuthor().getIdLong()))) {
			
			guildService.collectMessage(
					event.getAuthor().getIdLong(),
					MessageCollectionService.normalize(content)
			);
		}
		
		// Respect locked channels
		long channelId = event.getChannel().getIdLong();
		
		if (guildService.isChannelLocked(channelId))
			return;
		
		// Trigger conditions
		boolean mentionsBot = event.getMessage()
				.getMentions()
				.isMentioned(
						event.getJDA().getSelfUser(),
						MentionType.USER
				);
		
		boolean shouldRespond = mentionsBot && !isCommand;
		
		if (!shouldRespond)
			shouldRespond = !isCommand & guildService.shouldRespond();
		
		if (!shouldRespond)
			return;
		
		// chance to impersonate
		boolean useUserChain = RANDOM.nextInt(MarkovModule.DEFAULT_IMPERSONATION_RATE) == 0;
		
		if (useUserChain)
			attemptUserMarkov(event, guildService);
		else
			attemptServerMarkov(event, guildService);
		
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
