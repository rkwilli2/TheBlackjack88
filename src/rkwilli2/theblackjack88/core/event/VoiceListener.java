package rkwilli2.theblackjack88.core.event;

import net.dv8tion.jda.api.events.guild.voice.GuildVoiceUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class VoiceListener extends ListenerAdapter {

	@Override
	public void onGuildVoiceUpdate(GuildVoiceUpdateEvent event) {
		// TODO
		// - Auto-disconnect when bot is alone in VC
		// - Track user voice state changes
	}
	
}
