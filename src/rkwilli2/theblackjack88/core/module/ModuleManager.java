package rkwilli2.theblackjack88.core.module;

import java.util.ArrayList;
import java.util.List;

import rkwilli2.theblackjack88.core.bot.BotContext;

public class ModuleManager {

	private final List<Module> modules;
	
	public ModuleManager() {
		this.modules = new ArrayList<Module>();
	}
	
	public void register(Module module) {
		modules.add(module);
	}
	
	public void registerAll(List<Module> modules) {
		for (Module module : modules)
			register(module);
	}
	
	public void enableAll(BotContext context) {
		
		for (Module module : modules) {
			try {
				module.onEnable(context);
				System.out.println("[ModuleManager] Enabled module: " + module.getName());
			} catch(Exception e) {
				System.err.println("[ModuleManager] Failed to enable module: " + module.getName());
				e.printStackTrace();
			}
		}
		
	}
	
	public void disableAll() {
		for (Module module : modules) {
			try {
				module.onDisable();
				System.out.println("[ModuleManager] Disabled module: " + module.getName());
			} catch(Exception e) {
				System.err.println("[ModuleManager] Failed to disable module: " + module.getName());
			}
		}
	}
	
	public List<Module> getModules() {
		return modules;
	}
	
}
