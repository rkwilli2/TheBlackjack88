package rkwilli2.theblackjack88.modules.economy.model;

import java.util.HashMap;
import java.util.Map;

public class EconomyUser {

	private final long userId;
	
	private long walletBalance;
	private long bankBalance;
	
	private final Map<String, InventoryEntry> inventory;
	private final Map<CooldownType, Long> cooldown;
	
	public EconomyUser(long userId) {
		this.userId = userId;
		
		this.walletBalance = 0L;
		this.bankBalance = 0L;
		
		this.inventory = new HashMap<String, InventoryEntry>();
		this.cooldown = new HashMap<CooldownType, Long>();
	}
	
	public long getUserId() {
		return userId;
	}
	
	// ---------------------- BALANCES -------------------------
	
	public long getWalletBalance() {
		return walletBalance;
	}
	
	public void setWalletBalance(long walletBalance) {
		this.walletBalance = walletBalance;
	}
	
	public long getBankBalance() {
		return bankBalance;
	}
	
	public void setBankBalance(long bankBalance) {
		this.bankBalance = bankBalance;
	}
	
	public void deposit(long amount) {
		
		if (amount <= 0)
			return;
		
		if (walletBalance < amount)
			return;
		
		walletBalance -= amount;
		bankBalance += amount;
	}
	
	public void withdraw(long amount) {
		
		if (amount <= 0)
			return;
		
		if (bankBalance < amount)
			return;
		
		bankBalance -= amount;
		walletBalance += amount;
	}
	
	public void addWallet(long amount) {
		
		if (amount <= 0)
			return;
		walletBalance += amount;
	}
	
	public boolean removeWallet(long amount) {
		
		if (amount <= 0)
			return false;
		
		if (walletBalance < amount)
			return false;
		
		walletBalance -= amount;
		return true;
		
	}
}
