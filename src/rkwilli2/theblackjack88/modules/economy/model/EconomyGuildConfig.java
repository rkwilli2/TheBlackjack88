package rkwilli2.theblackjack88.modules.economy.model;

public class EconomyGuildConfig {

	private boolean nsfwItemsEnabled;
	
	public EconomyGuildConfig() {
		this.nsfwItemsEnabled = false;
	}
	
	public boolean isNsfwItemsEnabled() {
		return nsfwItemsEnabled;
	}
	
	public void setNsfwItemsEnabled(boolean nsfwItemsEnabled) {
		this.nsfwItemsEnabled = nsfwItemsEnabled;
	}
	
}
