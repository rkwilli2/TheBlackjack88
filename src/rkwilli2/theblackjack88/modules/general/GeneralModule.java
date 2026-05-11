package rkwilli2.theblackjack88.modules.general;

import rkwilli2.theblackjack88.core.bot.BotContext;
import rkwilli2.theblackjack88.core.module.AbstractModule;

public class GeneralModule extends AbstractModule {

	public static final String NAME = "general";
	
	public String getName() {
		return NAME;
	}

	@Override
	protected void enable(BotContext context) {
		context.getCommandManager().register(new PingCommand());
		context.getCommandManager().register(new HelpCommand(context));
	}
	
}
