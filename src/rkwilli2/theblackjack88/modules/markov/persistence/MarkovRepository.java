package rkwilli2.theblackjack88.modules.markov.persistence;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.chain.MarkovTrainer;
import rkwilli2.theblackjack88.modules.markov.model.GuildMarkovConfig;
import rkwilli2.theblackjack88.modules.markov.model.GuildMarkovData;
import rkwilli2.theblackjack88.modules.markov.model.MarkovMessage;

public class MarkovRepository {
	
	private static final String MARKOV_USER_PATH = "markov_users.txt";
	private static final String LOCKED_CHANNELS_PATH = "locked_channels.txt";
	private static final String BLOCKED_USERS_PATH = "blocked_users.txt";

	private static final Path ROOT = Paths.get(
			"resources",
			"markov",
			"guilds"
	);
	
	public GuildMarkovData loadGuild(long guildId) {
		
		Path guildPath = ROOT.resolve(String.valueOf(guildId));
		
		try {
			
			GuildMarkovConfig config = GuildConfigRepository.load(guildPath);
			GuildMarkovData data = new GuildMarkovData(guildId, config.getNgramSize());
			
			data.getConfig().setResponseRate(config.getResponseRate());
			
			loadMarkovUsers(guildPath,data.getMarkovUsers());
			loadLockedChannels(guildPath, data.getLockedChannels());
			loadBlockedUsers(guildPath, data.getBlockedUsers());
			
			List<MarkovMessage> corpus = MessageRepository.load(guildPath);
			
			data.getCorpus().addAll(corpus);
			
			rebuildChains(data);
			
			return data;
			
		} catch (IOException ioe) {
			ioe.printStackTrace();
			
			return new GuildMarkovData(guildId, MarkovModule.DEFAULT_NGRAM_SIZE);
		}
	}
	
	public void saveGuild(GuildMarkovData data) {
		Path guildPath = ROOT.resolve(String.valueOf(data.getGuildId()));
		
		try {
			GuildConfigRepository.save(guildPath, data.getConfig());
			MessageRepository.save(guildPath, data.getCorpus());
			
			saveLongSet(guildPath.resolve(MARKOV_USER_PATH), data.getMarkovUsers());
			saveLongSet(guildPath.resolve(LOCKED_CHANNELS_PATH), data.getLockedChannels());
			saveLongSet(guildPath.resolve(BLOCKED_USERS_PATH), data.getBlockedUsers());
			
		} catch (IOException ioe) {
			ioe.printStackTrace();
		}
	}
	
	// ------------------ UTILITY METHODS ------------------
	
	private void loadMarkovUsers(Path guildPath, Set<Long> target) throws IOException {
		
		target.addAll(loadLongSet(guildPath.resolve(MARKOV_USER_PATH)));
		
	}
	
	private void loadLockedChannels(Path guildPath, Set<Long> target) throws IOException {
		
		target.addAll(loadLongSet(guildPath.resolve(LOCKED_CHANNELS_PATH)));
		
	}
	
	private void loadBlockedUsers(Path guildPath, Set<Long> target) throws IOException {
		
		target.addAll(loadLongSet(guildPath.resolve(BLOCKED_USERS_PATH)));
		
	}
	
	private void rebuildChains(GuildMarkovData data) {
		
		for(MarkovMessage msg : data.getCorpus()) {
			
			// Train server chain
			MarkovTrainer.train(data.getServerChain(), msg.getContent());
			
			// Train user chain
			if (data.getMarkovUsers().contains(msg.getAuthorId()))
				MarkovTrainer.train(data.getOrCreateUserChain(msg.getAuthorId()), msg.getContent());
			
		}
		
	}
			
	private Set<Long> loadLongSet(Path file) throws IOException {
		
		Set<Long> values = new HashSet<Long>();
		
		if (!Files.exists(file))
			return values;
		
		for(String line : Files.readAllLines(file)) {
			try {
				values.add(Long.parseLong(line.trim()));
			} catch (NumberFormatException nfe) {
				// Ignore
			}
		}
		
		return values;
	}
	
	private void saveLongSet(Path file, Set<Long> values) throws IOException {
		Files.write(
				file,
				values.stream()
					.map(String::valueOf)
					.toList(),
				StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
		);
		
	}
}
