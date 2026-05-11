package rkwilli2.theblackjack88.core.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * 
 * The class dedicated to loading from the the .env file
 */
public class ENVLoader {
	
	private String path;
	
	public ENVLoader(String path) {
		this.path = path;
	}
	
	public Map<String, String> load() throws IOException {
        Map<String, String> env = new HashMap<>();
        for (String line : Files.readAllLines(Paths.get(path))) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] parts = line.split("=", 2);
            env.put(parts[0], parts[1]);
        }
        return env;
    }
}
