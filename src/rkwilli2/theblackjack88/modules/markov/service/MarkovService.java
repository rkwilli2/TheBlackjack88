package rkwilli2.theblackjack88.modules.markov.service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import rkwilli2.theblackjack88.modules.markov.model.GuildMarkovData;
import rkwilli2.theblackjack88.modules.markov.persistence.MarkovRepository;

/**
 * Global manager for guild services
 */
public class MarkovService {

	private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm:ss a");
	
	private final Map<Long, GuildMarkovService> guildServices;
	
	private final MarkovRepository repository;
	
	public MarkovService(MarkovRepository repository) {
		this.guildServices = new HashMap<Long, GuildMarkovService>();
		this.repository = repository;
	}
	
	public GuildMarkovService getGuildService(long guildId) {
		return guildServices.computeIfAbsent(
				guildId,
				id -> new GuildMarkovService(repository.loadGuild(id))
		);
	}
	
	public void saveAll() {
		
		Collection<GuildMarkovService> services = guildServices.values();
		
		for (GuildMarkovService service : services)
			repository.saveGuild(service.getData());
		
		
		System.out.println("[MarkovModule] Autosaved at " + LocalTime.now().format(formatter));
	}
	
}
