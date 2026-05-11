package rkwilli2.theblackjack88.core.command;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

/**
 * Wraps JDA Event + parsed data so commands don't deal with raw
 * 	events constantly.
 */
public class CommandContext {

	private final MessageReceivedEvent event;
	private final String[] args;
	private final String commandName;
	
	public CommandContext(MessageReceivedEvent event, String commandName, String[] args) {
		this.event = event;
		this.commandName = commandName;
		this.args = args;
	}
	
	public MessageReceivedEvent getEvent() {
		return event;
	}
	
	public String[] getArgs() {
		return args;
	}
	
	public String getCommandName() {
		return commandName;
	}
	
	public MessageChannel getChannel() {
		return event.getChannel();
	}
	
	public Member getMember() {
		return event.getMember();
	}
	
	public Message getMessage() {
		return event.getMessage();
	}
	
	public Guild getGuild() {
		return event.getGuild();
	}
	
	public long getGuildId() {
		return event.getGuild().getIdLong();
	}
	
	public long getAuthorId() {
		return event.getAuthor().getIdLong();
	}

}
