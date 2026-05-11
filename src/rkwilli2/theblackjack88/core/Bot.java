package rkwilli2.theblackjack88.core;

import rkwilli2.theblackjack88.core.bot.BotContext;
import rkwilli2.theblackjack88.core.bot.BotInitializer;

/**
 * Top-level controller
 */
public class Bot {

	private BotContext context;
	
	public void start(String configPath) {
		try {
			BotInitializer initializer = new BotInitializer();
			context = initializer.initialize(configPath);
			
			System.out.println("[Bot] Startup complete.");
		} catch(Exception e) {
			System.err.println("[Bot] Failed to start.");
			e.printStackTrace();
		}
	}
	
	public void shutdown() {
		if (context != null && context.getJDA() != null) {
			context.getJDA().shutdown();
			context.getModuleManager().disableAll();
			System.out.println("[Bot] Shutdown complete.");
		}
	}
	
	public BotContext getContext() {
		return context;
	}
	
}
