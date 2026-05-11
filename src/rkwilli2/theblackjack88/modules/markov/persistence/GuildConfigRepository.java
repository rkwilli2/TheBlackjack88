package rkwilli2.theblackjack88.modules.markov.persistence;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

import rkwilli2.theblackjack88.modules.markov.MarkovModule;
import rkwilli2.theblackjack88.modules.markov.model.GuildMarkovConfig;

public final class GuildConfigRepository {
	
	private static final String NGRAM_SIZE = "ngramSize";
	private static final String RESPONSE_RATE = "repsonseRate";
	private static final String IMPERSONATION_RATE = "impersonationRate";
	private static final String IS_ENABLED = "isEnabled";
	
	private static final String CONFIG_PATH = "config.properties";
	
	// Prevent instantiation
	private GuildConfigRepository() {}
	
	public static void save(Path guildPath, GuildMarkovConfig config) throws IOException {
		
		Files.createDirectories(guildPath);

        Properties properties = new Properties();

        properties.setProperty(
                NGRAM_SIZE,
                String.valueOf(config.getNgramSize())
        );

        properties.setProperty(
                RESPONSE_RATE,
                String.valueOf(config.getResponseRate())
        );
        
        properties.setProperty(
        		IMPERSONATION_RATE,
        		String.valueOf(config.getResponseRate())
        );
        
        properties.setProperty(
        		IS_ENABLED,
        		String.valueOf(config.isEnabled())
        );

        try (OutputStream out = Files.newOutputStream(
                guildPath.resolve(CONFIG_PATH)
        )) {

            properties.store(out, "Guild Markov Config");
        }
	}
	
	public static GuildMarkovConfig load(Path guildPath) throws IOException {
		
		GuildMarkovConfig config = new GuildMarkovConfig();
		
		Path file = guildPath.resolve(CONFIG_PATH);
		
		if (!Files.exists(file))
			return config;
		
		Properties properties = new Properties();
		
		try (InputStream in = Files.newInputStream(file)) {
			properties.load(in);
		}
		
		config.setNgramSize(
                Integer.parseInt(
                        properties.getProperty(
                                NGRAM_SIZE,
                                String.valueOf(MarkovModule.DEFAULT_NGRAM_SIZE)
                        )
                )
        );

        config.setResponseRate(
                Integer.parseInt(
                        properties.getProperty(
                                RESPONSE_RATE,
                                String.valueOf(MarkovModule.DEFAULT_RESPONSE_RATE)
                        )
                )
        );
        
        config.setImpersonationRate(
        		Integer.parseInt(
        				properties.getProperty(
        						IMPERSONATION_RATE,
        						String.valueOf(MarkovModule.DEFAULT_IMPERSONATION_RATE)
        				)
        		));
        
        config.setEnabled(
        		Boolean.parseBoolean(
        				properties.getProperty(
        						IS_ENABLED,
        						String.valueOf(true)
        				)
        		));
        
        return config;
	}
}
