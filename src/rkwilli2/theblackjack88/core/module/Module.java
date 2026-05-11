package rkwilli2.theblackjack88.core.module;

import rkwilli2.theblackjack88.core.bot.BotContext;

public interface Module {

	String getName();
	
	void onEnable(BotContext context);
	void onDisable();
	
}
