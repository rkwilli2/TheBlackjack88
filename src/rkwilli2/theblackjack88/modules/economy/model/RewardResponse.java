package rkwilli2.theblackjack88.modules.economy.model;

/**
 * Configurable responses
 */
public class RewardResponse {

	private final String text;
	
	private final long minReward;
	private final long maxReward;
	
	public RewardResponse(String text, long minReward, long maxReward) {
		this.text = text;
		this.minReward = minReward;
		this.maxReward = maxReward;
	}
	
	public String getText() {
		return text;
	}
	
	public long getMinReward() {
		return minReward;
	}
	
	public long getMaxReward() {
		return maxReward;
	}
	
}
