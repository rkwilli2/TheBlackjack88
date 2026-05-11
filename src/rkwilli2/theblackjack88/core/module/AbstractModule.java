package rkwilli2.theblackjack88.core.module;

import rkwilli2.theblackjack88.core.bot.BotContext;

/**
 * Boilerplate Module
 */
public abstract class AbstractModule implements Module {

	protected BotContext context;
	
	@Override
	public void onEnable(BotContext context) {
		this.context = context;
		enable(this.context);
	}
	
	protected abstract void enable(BotContext context);
	
	@Override
	public void onDisable() {
		disable();
	}
	
	/**
	 * Optional override
	 */
	protected void disable() {
		
	}
}
