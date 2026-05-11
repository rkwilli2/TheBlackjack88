package rkwilli2.theblackjack88.modules.markov.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.chain.MarkovChain;
import rkwilli2.theblackjack88.modules.markov.chain.MarkovGenerator;
import rkwilli2.theblackjack88.modules.markov.chain.MarkovTrainer;
import rkwilli2.theblackjack88.modules.markov.model.GuildMarkovData;
import rkwilli2.theblackjack88.modules.markov.model.MarkovMessage;

public class GuildMarkovService {

	private static final int MAX_MESSAGE_LENGTH = 15;
	
	private static final Random RANDOM = new Random();
	
	private final GuildMarkovData data;
	
	public GuildMarkovService(GuildMarkovData data) {
		this.data = data;
	}
	
	public GuildMarkovData getData() {
		return data;
	}
	
	// --------------- MESSAGE COLLECTION ---------------
	
	public void collectMessage(long authorId, String content) {
		
		if (!isValidTrainingMessage(content))
			return;
		
		MarkovMessage message = new MarkovMessage(authorId, content);
		data.getCorpus().add(message);
		
		// Train server chain
		MarkovTrainer.train(data.getServerChain(), content);
		
		// Train user chain if marked
		if (data.getMarkovUsers().contains(authorId)) {
			MarkovChain userChain = data.getOrCreateUserChain(authorId);
			MarkovTrainer.train(userChain, content);
		}
		
	}
	
	// -------------------- GENERATION ------------------
	
	public String generateServerMessage() {
		return MarkovGenerator.generate(
				data.getServerChain(),
				MAX_MESSAGE_LENGTH
		);
	}
	
	public String generateUserMessage(long userId)  {
		MarkovChain chain = data.getUserChains().get(userId);
		if (chain == null || chain.isEmpty())
			return null;
		
		return MarkovGenerator.generate(chain, MAX_MESSAGE_LENGTH);
	}
	
	public boolean shouldRespond() {
		long rate = data.getConfig().getResponseRate();
		return RANDOM.nextLong(rate) == 0;
	}
	
	// ---------------- MARKOV USERS -----------------------
	
	public void addMarkovUser(long userId) {
		if (data.getMarkovUsers().size() >= MarkovModule.MAX_IMPERSONATIONS)
			return;
		
		data.getMarkovUsers().add(userId);
		data.getOrCreateUserChain(userId);
		rebuildUserChain(userId);
	}
	
	public void removeMarkovUser(long userId) {
		data.getMarkovUsers().remove(userId);
		data.getUserChains().remove(userId);
	}
	
	public boolean isMarkovUser(long userId) {
		return data.getMarkovUsers().contains(userId);
	}
	
	public List<Long> getMarkovUsers() {
		ArrayList<Long> list = new ArrayList<Long>(data.getMarkovUsers());
		while (list.remove(null)) {}
		return list;
	}
	
	// ------------------ BLOCKED USERS --------------------
	
	public void addBlockedUser(long userId) {
		data.getMarkovUsers().remove(userId);
		data.getUserChains().remove(userId);
		data.getBlockedUsers().add(userId);
		
		// Permanently delete their messages from the chain
		data.getCorpus().removeIf(msg ->
				msg.getAuthorId() == userId
		);
		
		// Rebuild the server chain
		data.getServerChain().clear();
		
		for(MarkovMessage msg : data.getCorpus()) {
			if (userId == msg.getAuthorId() ) {
				MarkovTrainer.train(
						data.getServerChain(),
						msg.getContent()
				);
			}
		}
	}
	
	public void removeBlockedUser(long userId) {
		data.getBlockedUsers().remove(userId);
	}
	
	
	public boolean isBlockedUser(long userId) {
		return data.getBlockedUsers().contains(userId);
	}
	
	public List<Long> getBlockedUsers() {
		return new ArrayList<Long>(data.getBlockedUsers());
	}
	
	// -------------------- CHANNEL LOCKED -------------------
	
	public void lockChannel(long channelId) {
		data.getLockedChannels().add(channelId);
	}
	
	public void unlockChannel(long channelId) {
		data.getLockedChannels().remove(channelId);
	}
	
	public boolean isChannelLocked(long channelId) {
		return data.getLockedChannels().contains(channelId);
	}
	
	// --------------------- CONFIG -------------------------
	
	public int getNGramSize() {
		return data.getConfig().getNgramSize();
	}
	
	public int getResponseRate() {
		return data.getConfig().getResponseRate();
	}
	
	public int getImpersonationRate() {
		return data.getConfig().getImpersonationRate();
	}
	
	public void setNGramSize(int size) {
		data.getConfig().setNgramSize(size);
		rebuildAllChains();
	}
	
	public void setResponseRate(int rate) {
		data.getConfig().setResponseRate(rate);
	}
	
	public void setImpersonationRate(int rate) {
		data.getConfig().setImpersonationRate(rate);
	}
	
	public boolean isEnabled() {
		return data.getConfig().isEnabled();
	}
	
	public void setEnabled(boolean isEnabled) {
		data.getConfig().setEnabled(isEnabled);
	}
	
	// ---------------- KEYWORD DELETE ----------------------
	
	public int deleteKeyword(String keyword) {
	    String lower = keyword.toLowerCase();
	    int initialSize = data.getCorpus().size();
	    
	    data.getCorpus().removeIf(message -> 
	        message.getContent().toLowerCase().contains(lower));
	    
	    int count = initialSize - data.getCorpus().size();
	    
	    rebuildAllChains();
	    return count;
	}

	
	// ---------------- REBUILDING -----------------------
	
	public void rebuildAllChains() {
		
		int n = data.getConfig().getNgramSize();
		
		data.getServerChain().clear();
		data.getUserChains().clear();
		
		for (long userId : data.getMarkovUsers())
			data.getUserChains().put(userId, new MarkovChain(n));
		
		for (MarkovMessage msg : data.getCorpus()) {
			
			// Retrain server chain
			if (!data.getBlockedUsers().contains(msg.getAuthorId()) ) {
				MarkovTrainer.train(
						data.getServerChain(),
						msg.getContent()
				);
			}
			
			// Retrain user chain
			if (data.getMarkovUsers().contains(msg.getAuthorId())) {
				MarkovTrainer.train(
						data.getOrCreateUserChain(msg.getAuthorId()),
						msg.getContent()
				);
			}
			
		}
	}
	
	private void rebuildUserChain(long userId) {
		MarkovChain chain = data.getOrCreateUserChain(userId);
		chain.clear();
		
		for (MarkovMessage msg : data.getCorpus())
			if (msg.getAuthorId() == userId)
				MarkovTrainer.train(chain, msg.getContent());
	}
	
	// --------------------- VALIDATION --------------------
	
	private boolean isValidTrainingMessage(String content) {
		
		if (content == null || content.isBlank())
			return false;
		
		if (content.length() > 500)
			return false;
		
		if (content.matches("https?://\\S+"))
			return false;
		
		return true;
	}
}
