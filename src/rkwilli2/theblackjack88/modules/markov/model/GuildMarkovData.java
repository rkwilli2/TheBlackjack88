package rkwilli2.theblackjack88.modules.markov.model;

import java.util.*;

import rkwilli2.theblackjack88.modules.markov.chain.MarkovChain;

/**
 * Primary guild-state ocntainer. Each guild should have exactly one of these
 */
public class GuildMarkovData {

	private final long guildId;
	
	private final GuildMarkovConfig config;
	
	private final MarkovChain serverChain;
	
	private final Map<Long, MarkovChain> userChains;
	
	private final Set<Long> markovUsers;
	private final Set<Long> lockedChannels;
	private final Set<Long> blockedUsers;
	
	private final List<MarkovMessage> corpus;
	
	public GuildMarkovData(long guildId, int ngramSize) {
		this.guildId = guildId;
		
		this.config = new GuildMarkovConfig();
		this.config.setNgramSize(ngramSize);
		
		this.serverChain = new MarkovChain(ngramSize);
		
		this.userChains = new HashMap<Long, MarkovChain>();
		
		this.markovUsers = new HashSet<Long>();
		this.lockedChannels = new HashSet<Long>();
		this.blockedUsers = new HashSet<Long>();
		
		this.corpus = new ArrayList<MarkovMessage>();
	}
	
	public long getGuildId() {
		return guildId;
	}
	
	public GuildMarkovConfig getConfig() {
		return config;
	}
	
	public MarkovChain getServerChain() {
		return serverChain;
	}
	
	public Map<Long, MarkovChain> getUserChains() {
		return userChains;
	}
	
	public Set<Long> getMarkovUsers() {
		return markovUsers;
	}
	
	public Set<Long> getLockedChannels() {
		return lockedChannels;
	}
	
	public Set<Long> getBlockedUsers() {
		return blockedUsers;
	}
	
	public List<MarkovMessage> getCorpus() {
		return corpus;
	}
	
	public MarkovChain getOrCreateUserChain(long userId) {
		return userChains.computeIfAbsent(
				userId,
				id -> new MarkovChain(config.getNgramSize())
		);
				
	}
}
