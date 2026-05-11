package rkwilli2.theblackjack88.modules.economy.model;

/**
 * An item stack
 */
public class InventoryEntry {
	
	private final String itemId;
	private int amount;

	public InventoryEntry(String itemId, int amount) {
		this.itemId = itemId;
		this.amount = amount;
	}
	
	public String getItem() {
		return itemId;
	}
	
	public int getAmount() {
		return amount;
	}
	
	public void addAmount(int amount) {
		this.amount += amount;
	}
	
	public void removeAmount(int amount) {
		this.amount -= amount;
		
		if (this.amount < 0)
			this.amount = 0;
	}
	
}
