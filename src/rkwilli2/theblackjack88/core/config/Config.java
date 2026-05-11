package rkwilli2.theblackjack88.core.config;

import java.io.IOException;
import java.util.Map;

import rkwilli2.theblackjack88.core.util.ENVLoader;

/**
 * Serves as a wrapper for the .env file
 */
public final class Config {

	private static Map<String, String> env;
	private static boolean loaded = false;
	
	// Prevent instantiation
	private Config() {}
	
	/**
	 * Loads environment variables from file
	 * @param path - file path
	 */
	public static void load(String path) throws IOException {
		ENVLoader loader = new ENVLoader(path);
		env = loader.load();
		loaded = true;
	}
	
	/**
	 * Gets the requested config file. Throws IllegalArgumentException if missing a key
	 * @param key
	 */
	public static String get(String key) {
		ensureLoaded();
		
		String value = env.get(key);
		if (value == null)
			throw new IllegalArgumentException("Missing required config key: " + key);
		return value;
	}
	
	/**
	 * Gets an optional config value with default
	 * @param key
	 * @param defaultValue
	 */
	public static String getOrDefault(String key, String defaultValue) {
		ensureLoaded();
		return env.getOrDefault(key, defaultValue);
	}
	
	/**
	 * Check if a key exists
	 */
	public static boolean has(String key) {
		ensureLoaded();
		return env.containsKey(key);
	}
	
	/**
	 * Guarantee that env has been initialized and has been loaded
	 */
	private static void ensureLoaded() {
		if (!loaded)
			throw new IllegalStateException("Config not loaded. Call Config.load(...) first.");
	}
}
