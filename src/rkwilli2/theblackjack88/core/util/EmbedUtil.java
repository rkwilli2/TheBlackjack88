package rkwilli2.theblackjack88.core.util;

import java.awt.Color;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;

/**
 * Utility class to produce simple embed messages
 */
public final class EmbedUtil {

	private static final Color DEFAULT_COLOR = new Color(88, 101, 242);
	
	// Prevent Instantiation
	private EmbedUtil() {}
	
	public static EmbedBuilder base() {
		return new EmbedBuilder().setColor(DEFAULT_COLOR);
	}
	
	public static EmbedBuilder simple(String title, String description) {
		return base()
				.setTitle(title)
				.setDescription(description);
	}
	
	public static EmbedBuilder error(String message) {
		return new EmbedBuilder()
				.setColor(Color.RED)
				.setTitle("Error")
				.setDescription(message);
	}
}
