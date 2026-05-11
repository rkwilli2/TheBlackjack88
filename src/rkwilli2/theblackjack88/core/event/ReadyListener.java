package rkwilli2.theblackjack88.core.event;

import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class ReadyListener extends ListenerAdapter {

	@Override
	public void onReady(ReadyEvent event) {
		System.out.println("[Bot] Logged in as " + event.getJDA().getSelfUser().getAsTag());
	}
	
}
