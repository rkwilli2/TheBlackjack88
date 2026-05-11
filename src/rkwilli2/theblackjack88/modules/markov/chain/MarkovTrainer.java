package rkwilli2.theblackjack88.modules.markov.chain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class MarkovTrainer {

	// Prevent instantiation
	private MarkovTrainer() {}
	
	public static void train(MarkovChain chain, String message) {
		
		if (message == null || message.isBlank())
			return;
		
		String cleaned = sanitize(message);
		
		if (cleaned.isBlank())
			return;
		
		String[] split = cleaned.split("\\s+");
		int n = chain.getNGramSize();
		
		if (split.length < n+1)
			return;
		
		List<String> words = Arrays.asList(split);
		
		// First n-gram is a valid sentence starter
		NGram starting = new NGram(words.subList(0, n));
		chain.addStratingNGram(starting);
		
		List<String> gramWords;
		NGram gram;
		String nextWord;
		
		for(int i = 0; i <= words.size() - n - 1; i++) {
			gramWords = new ArrayList<String>(words.subList(i, i+n));
			gram = new NGram(gramWords);
			nextWord = words.get(i+n);
			
			chain.addTransition(gram, nextWord);
		}
	}
	
	private static String sanitize(String input) {
		return input
					//.replaceAll("http?://\\S+", "")		// Remove links
					.replaceAll("<@!?\\d+>", "")		// Remove pings
					.replaceAll("@everyone", "")
					.replaceAll("@here", "")
					.replaceAll("\\s+", " ")			// Remove extra whitespace internally
					.trim();							// Remove outside whitepsace
	}
}
