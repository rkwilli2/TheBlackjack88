package rkwilli2.theblackjack88.modules.markov.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Webhook;
import net.dv8tion.jda.api.entities.channel.attribute.IWebhookContainer;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;

public class WebhookService {

	private final Map<Long, Webhook> webhookCache;
	
	public WebhookService() {
		this.webhookCache = new HashMap<Long, Webhook>();
	}
	
	public CompletableFuture<Void> sendAsUser(GuildMessageChannel channel, Member member, String message) {
		
		return getOrCreateWebhook(channel)
				.thenAccept(webhook -> {
					
					String username = member.getEffectiveName() + " (BOT)";
					if (username.length() > 32)		// 32 chars is max nickname length
						username.substring(0, 32);
					
					webhook.sendMessage(message)
						   .setUsername(username)
						   .setAvatarUrl(member.getEffectiveAvatarUrl())
						   .queue();
				});
		
	}
	
	private CompletableFuture<Webhook> getOrCreateWebhook(GuildMessageChannel channel) {
		
		long channelId = channel.getIdLong();
		
		if (webhookCache.containsKey(channelId))
			return CompletableFuture.completedFuture(webhookCache.get(channelId));
		
		CompletableFuture<Webhook> future = new CompletableFuture<Webhook>();
		
		if (channel instanceof IWebhookContainer webhookContainer) {
		    // FIX: Add .queue() to execute the request
		    webhookContainer.retrieveWebhooks().queue(webhooks -> {
		        Webhook existing = findWebhook(webhooks);
		        
		        if (existing != null) {
		            webhookCache.put(channelId, existing);
		            future.complete(existing);
		            return;
		        }
		        
		        // Use the container to create the webhook
		        webhookContainer.createWebhook("MarkovWebhook").queue(created -> {
		            webhookCache.put(channelId, created);
		            future.complete(created);
		        });
		    });
		}
		
		return future;
	}
	
	private Webhook findWebhook(List<Webhook> webhooks) {
		for(Webhook webhook : webhooks)
			if ("MarkovWebhook".equals(webhook.getName()))
				return webhook;
		
		return null;
	}
	
}
