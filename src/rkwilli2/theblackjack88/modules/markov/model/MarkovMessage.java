package rkwilli2.theblackjack88.modules.markov.model;

/**
 * A stored training message
 */
public class MarkovMessage {

	private final long authorId;
	private final String content;
	
	public MarkovMessage(long authorId, String content) {
		this.authorId = authorId;
		this.content = content;
	}
	
	public long getAuthorId() {
		return authorId;
	}
	
	public String getContent() {
		return content;
	}
	
}
