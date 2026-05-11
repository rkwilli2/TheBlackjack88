package rkwilli2.theblackjack88.modules.markov.model;

import rkwilli2.theblackjack88.modules.markov.MarkovModule;

/**
 * Configurable guild settings
 */
public class GuildMarkovConfig {
	
	private int ngramSize;
	private int responseRate;
	private int impersonationRate;
	private boolean isEnabled;
	
	public GuildMarkovConfig() {
		this.ngramSize = MarkovModule.DEFAULT_NGRAM_SIZE;
		this.responseRate = MarkovModule.DEFAULT_RESPONSE_RATE;
		this.impersonationRate = MarkovModule.DEFAULT_IMPERSONATION_RATE;
		this.isEnabled = true;
	}
	
	public int getNgramSize() {
		return ngramSize;
	}
	
	public void setNgramSize(int ngramSize) {
		this.ngramSize = ngramSize;
	}
	
	public int getResponseRate() {
		return responseRate;
	}
	
	public void setResponseRate(int responseRate) {
		this.responseRate = responseRate;
	}
	
	public int getImpersonationRate() {
		return impersonationRate;
	}
	
	public void setImpersonationRate(int impersonationRate) {
		this.impersonationRate = impersonationRate;
	}

	public boolean isEnabled() {
		return isEnabled;
	}
	
	public void setEnabled(boolean isEnabled) {
		this.isEnabled = isEnabled;
	}
	
}
