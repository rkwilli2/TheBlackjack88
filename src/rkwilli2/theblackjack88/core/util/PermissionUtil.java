package rkwilli2.theblackjack88.core.util;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import rkwilli2.theblackjack88.core.config.Config;
import rkwilli2.theblackjack88.core.config.ConfigKeys;

/**
 * Utility to check permissions
 */
public final class PermissionUtil {

	// Prevent instantiation
	private PermissionUtil() {}
	
	
	public static boolean isModerator(Member member) {
		
		if (member == null)
			return false;
		
		return member.hasPermission(Permission.MANAGE_SERVER) ||
				member.hasPermission(Permission.MODERATE_MEMBERS);
	}
	
	
	public static boolean isOwner(Member member) {
		
		if (member == null)
			return false;
		
		return member.isOwner();
	}
	
	public static boolean isDev(Member member) {
		
		return member.getIdLong() == Long.parseLong(Config.getOrDefault(ConfigKeys.DEV_ID,"0"));
		
	}
}
