package rkwilli2.theblackjack88.modules.markov.service;

/**
 * Helper for filtering/normalizing discord messages
 */
public final class MessageCollectionService {
	
	// Prevent instantiation
	private MessageCollectionService() {}

	public static String normalize(String content) {
		return content.replaceAll("\\s+", " ").trim();
	}
}
