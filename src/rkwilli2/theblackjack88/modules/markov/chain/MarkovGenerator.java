package rkwilli2.theblackjack88.modules.markov.chain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class MarkovGenerator {

	private static final Random RANDOM = new Random();
	
	// Prevent instantiation
	private MarkovGenerator() {}
	
	public static String generate(MarkovChain chain, int maxWords) {
		
		if (chain.isEmpty())
			return null;
		
		List<NGram> starters = chain.getStartingNGrams();
		
		if (starters.isEmpty())
			return null;
		
		NGram current = starters.get(RANDOM.nextInt(starters.size()));
		List<String> generated = new ArrayList<String>(current.getWords());
		
		int n = chain.getNGramSize();
		
		List<String> nextWords;
		List<String> nextGramWords;
		String nextWord;
		
		while(generated.size() < maxWords) {
			
			nextWords = chain.getNextWords(current);
			
			if (nextWords.isEmpty())
				break;
			
			nextWord = nextWords.get(RANDOM.nextInt(nextWords.size()));
			generated.add(nextWord);
			
			nextGramWords = generated.subList(
					generated.size() - n,
					generated.size()
			);
			
			current = new NGram(nextGramWords);
			
			if (endsSentence(nextWord) && generated.size() >= n + 3)
				break;
		}
		
		return String.join(" ", generated);
	}
	
	
	private static boolean endsSentence(String word) {
		return word.endsWith(".")
				|| word.endsWith("!")
				|| word.endsWith("?");
	}
}
