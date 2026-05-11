package rkwilli2.theblackjack88.modules.markov.persistence;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

import rkwilli2.theblackjack88.modules.markov.model.MarkovMessage;

public class MessageRepository {

	private static final String CORPUS_PATH = "corpus.txt";
	
	// Prevent instantiation
    private MessageRepository() {}

    public static void save(Path guildPath, List<MarkovMessage> corpus) throws IOException {

        Files.createDirectories(guildPath);

        Path file = guildPath.resolve(CORPUS_PATH);

        List<String> lines = new ArrayList<>();

        for (MarkovMessage message : corpus) {
        	
            String sanitized =
                    message.getContent()
                            .replace("\n", " ")
                            .replace("\r", " ");

            lines.add(
                    message.getAuthorId()
                    + "|"
                    + sanitized
            );
        }

        Files.write(
                file,
                lines,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
    }

    public static List<MarkovMessage> load(Path guildPath) throws IOException {

        List<MarkovMessage> corpus = new ArrayList<>();

        Path file = guildPath.resolve(CORPUS_PATH);

        if (!Files.exists(file))
            return corpus;

        List<String> lines = Files.readAllLines(file);

        for (String line : lines) {
        	
            String[] split = line.split("\\|", 2);

            if (split.length != 2)
                continue;

            long authorId = Long.parseLong(split[0]);

            String content = split[1];

            corpus.add(
                    new MarkovMessage(
                            authorId,
                            content
                    )
            );
        }

        return corpus;
    }
}