package rkwilli2.theblackjack88.modules.markov;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import rkwilli2.theblackjack88.core.bot.BotContext;
import rkwilli2.theblackjack88.core.module.AbstractModule;
import rkwilli2.theblackjack88.modules.markov.command.*;
import rkwilli2.theblackjack88.modules.markov.listener.MarkovMessageListener;
import rkwilli2.theblackjack88.modules.markov.persistence.MarkovRepository;
import rkwilli2.theblackjack88.modules.markov.service.*;

public class MarkovModule extends AbstractModule {

	public static final String NAME = "markov";
	
	public static final int DEFAULT_NGRAM_SIZE = 2;
	public static final int MIN_NGRAM_SIZE = 1;
	public static final int MAX_NGRAM_SIZE = 5;
	
	public static final int DEFAULT_RESPONSE_RATE = 15;
	public static final int MAX_RESPONSE_RATE = 500;
	
	public static final int DEFAULT_IMPERSONATION_RATE = 3;
	public static final int MAX_IMPERSONATION_RATE = 100;
	
	public static final int MAX_IMPERSONATIONS = 20;
	
	private static final long SAVE_INTERVAL_MINUTES = 20;
	
	private WebhookService webhookService;
	private MarkovRepository repository;
	private MarkovService markovService;
	
	private ScheduledExecutorService autosaveExecutor;
	
	@Override
	public String getName() {
		return NAME;
	}

	@Override
	protected void enable(BotContext context) {

		this.webhookService = new WebhookService();
		this.repository = new MarkovRepository();
		this.markovService = new MarkovService(repository);
		
		// Register commands
		context.getCommandManager().register(new MarkovBlockCommand(markovService));
		context.getCommandManager().register(new MarkovCommand(markovService));
		context.getCommandManager().register(new MarkovDeleteCommand(markovService));
		context.getCommandManager().register(new MarkovImpersonationRateCommand(markovService));
		context.getCommandManager().register(new MarkovInfoCommand(markovService));
		context.getCommandManager().register(new MarkovKovCommand(markovService, webhookService));
		context.getCommandManager().register(new MarkovLobotomizeCommand(markovService, repository));
		context.getCommandManager().register(new MarkovLockCommand(markovService));
		context.getCommandManager().register(new MarkovNGramCommand(markovService));
		context.getCommandManager().register(new MarkovResponseRateCommand(markovService));
		context.getCommandManager().register(new MarkovToggleCommand(markovService));
		context.getCommandManager().register(new MarkovUnblockCommand(markovService));
		context.getCommandManager().register(new MarkovUnlockCommand(markovService));
		
		// Register listener
		context.getJDA().addEventListener(
				new MarkovMessageListener(
						markovService,
						webhookService
				)
		);
		
		// Start autosaving
		startAutosave();
	}
	
	@Override
	protected void disable() {
		// Final save on shutdown
		if (markovService != null)
			markovService.saveAll();
		
		// Stop autosave thread
		if (autosaveExecutor != null)
			autosaveExecutor.shutdownNow();
	}
	
	private void startAutosave() {
		autosaveExecutor = Executors.newSingleThreadScheduledExecutor();
		
		autosaveExecutor.scheduleAtFixedRate(
				() -> {
					try {
						if (markovService != null)
							markovService.saveAll();
					} catch (Exception e) {
						e.printStackTrace();
					}
				},
				SAVE_INTERVAL_MINUTES,
				SAVE_INTERVAL_MINUTES,
				TimeUnit.MINUTES
		);
	}

}
