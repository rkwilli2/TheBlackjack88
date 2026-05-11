package rkwilli2.theblackjack88.modules.economy.model;

public class EconomyItem {

	private final String id;
	private final String name;
	private final String description;
	
	private final long price;
	private final boolean consumable;
	private final boolean nsfw;
	
	
	public EconomyItem(
			String id,
			String name,
			String description,
			long price,
			boolean consumable,
			boolean nsfw) {
		
		this.id = id;
		this.name = name;
		this.description = description;
		this.price = price;
		this.consumable = consumable;
		this.nsfw = nsfw;
		
	}
	
	
	public String getId() {
		return id;
	}
	
	public String getName() {
		return name;
	}
	
	public String getDescription() {
		return description;
	}
	
	public long getPrice() {
		return price;
	}
	
	public boolean isConsumable() {
		return consumable;
	}
	
	public boolean isNsfw() {
		return nsfw;
	}
	
}
