package rkwilli2.theblackjack88.modules;

import java.util.ArrayList;
import java.util.List;

import rkwilli2.theblackjack88.core.bot.BotContext;
import rkwilli2.theblackjack88.core.module.Module;
import rkwilli2.theblackjack88.modules.general.GeneralModule;
import rkwilli2.theblackjack88.modules.markov.MarkovModule;

/**
 * Contains initialization for ALL modules
 */
public final class ModuleContainer {

	// Prevent initialization
	private ModuleContainer() {}
	
	public static List<Module> getModules(BotContext botContext) {
		ArrayList<Module> moduleList = new ArrayList<Module>();
		
		moduleList.add(	new GeneralModule()		);
		moduleList.add(	new MarkovModule()		);
		
		return moduleList;
	}
	
}
