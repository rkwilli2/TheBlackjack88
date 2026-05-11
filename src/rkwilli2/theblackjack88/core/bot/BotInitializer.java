package rkwilli2.theblackjack88.core.bot;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.MemberCachePolicy;
import net.dv8tion.jda.api.utils.cache.CacheFlag;
import rkwilli2.theblackjack88.core.command.CommandManager;
import rkwilli2.theblackjack88.core.config.Config;
import rkwilli2.theblackjack88.core.config.ConfigKeys;
import rkwilli2.theblackjack88.core.event.MessageListener;
import rkwilli2.theblackjack88.core.event.ReadyListener;
import rkwilli2.theblackjack88.core.event.VoiceListener;
import rkwilli2.theblackjack88.core.module.ModuleManager;
import rkwilli2.theblackjack88.modules.ModuleContainer;

/**
 * Assemble the Bot via a BotContext
 */
public class BotInitializer {
	
	public BotContext initialize(String configPath) throws Exception {
		
		Config.load(configPath);
		String token = Config.get(ConfigKeys.TOKEN);
		
		CommandManager commandManager = new CommandManager();
		ModuleManager moduleManager = new ModuleManager();
		
		JDA jda = JDABuilder.createDefault(token)
				.enableIntents(
						GatewayIntent.GUILD_MESSAGES,
						GatewayIntent.MESSAGE_CONTENT,
						GatewayIntent.GUILD_MEMBERS)
				.setMemberCachePolicy(MemberCachePolicy.ALL)
				.enableCache(CacheFlag.MEMBER_OVERRIDES)
				.addEventListeners(
					new MessageListener(commandManager),
					new ReadyListener(),
					new VoiceListener()
				)
				.build();		
		jda.awaitReady();
		
		BotContext context = new BotContext(jda, commandManager, moduleManager);
		moduleManager.registerAll(ModuleContainer.getModules(context));
		moduleManager.enableAll(context);
	
		return context;
	}

}
