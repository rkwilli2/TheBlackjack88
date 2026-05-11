package rkwilli2.theblackjack88.modules.markov.chain;

import java.util.*;

public class MarkovChain {

	private final int ngramSize;
	
	private final Map<NGram, List<String>> transitions;
	private final List<NGram> startingNGrams;
	
	public MarkovChain(int ngramSize) {
		this.ngramSize = ngramSize;
		this.transitions = new HashMap<NGram, List<String>>();
		this.startingNGrams = new ArrayList<NGram>();
	}
	
	public int getNGramSize() {
		return this.ngramSize;
	}
	
	public void addTransition(NGram ngram, String nextWord) {
		transitions
			.computeIfAbsent(ngram, k -> new ArrayList<String>())
			.add(nextWord);
	}
	
	public void addStratingNGram(NGram ngram) {
		startingNGrams.add(ngram);
	}
	
	public List<String> getNextWords(NGram ngram) {
		return transitions.getOrDefault(ngram, Collections.emptyList());
	}
	
	public List<NGram> getStartingNGrams() {
		return startingNGrams;
	}
	
	public boolean isEmpty() {
		return transitions.isEmpty() || startingNGrams.isEmpty();
	}
	
	public void clear() {
		transitions.clear();
		startingNGrams.clear();
	}
	
}
