package rkwilli2.theblackjack88.modules.markov.chain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class NGram {

	private final List<String> words;
	
	public NGram(List<String> words) {
		this.words = Collections.unmodifiableList(new ArrayList<String>(words));
	}
	
	public List<String> getWords() {
		return words;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		
		if (!(obj instanceof NGram other))
			return false;
		
		return words.equals(other.words);
	}
	
	@Override
	public int hashCode() {
		return Objects.hash(words);
	}
	
	@Override
	public String toString() {
		return String.join(" ", words);
	}
	
}
