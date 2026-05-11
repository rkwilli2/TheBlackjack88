package rkwilli2.theblackjack88.core.event;

import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import rkwilli2.theblackjack88.core.command.CommandManager;

public class MessageListener extends ListenerAdapter {

	private final CommandManager commandManager;
	
	public MessageListener(CommandManager commandManager) {
		this.commandManager = commandManager;
	}
	
	@Override
	public void onMessageReceived(MessageReceivedEvent event) {
		// TODO process markov if needed
		// System.out.println("Message received: " + event.getMessage().getContentRaw());
		commandManager.handle(event);
	}
	
}
