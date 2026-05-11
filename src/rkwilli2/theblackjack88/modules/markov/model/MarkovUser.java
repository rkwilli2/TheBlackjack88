package rkwilli2.theblackjack88.modules.markov.model;

/**
 * A markov-enabled guild user
 */
public class MarkovUser {

	private final long userId;
	
	public MarkovUser(long userId) {
		this.userId = userId;
	}
	
	public long getUserId() {
		return userId;
	}
	
}
