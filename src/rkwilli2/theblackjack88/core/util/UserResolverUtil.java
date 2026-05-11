package rkwilli2.theblackjack88.core.util;

import java.util.List;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;

public class UserResolverUtil {

	public static Member resolve(Guild guild, String input) {

	    if (input == null || input.isBlank()) {
	        return null;
	    }

	    input = input.trim();

	    // Mention
	    String cleaned = input.replaceAll("[<@!>]", "");

	    // ID
	    if (cleaned.matches("\\d+")) {
	        Member member = guild.getMemberById(cleaned);
	        if (member != null) 
	            return member;
	    }

	    // Effective name
	    List<Member> effective = guild.getMembersByEffectiveName(input, true);
	    if (!effective.isEmpty()) 
	        return effective.get(0);

	    // Username
	    List<Member> usernames = guild.getMembersByName(input, true);

	    if (!usernames.isEmpty()) 
	        return usernames.get(0);


	    // Global display name
	    for (Member member : guild.getMembers()) {
	        String global = member.getUser().getGlobalName();

	        if (global != null && global.equalsIgnoreCase(input)) 
	            return member;
	    }

	    return null;
	}
	
}
