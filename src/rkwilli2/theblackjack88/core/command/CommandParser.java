package rkwilli2.theblackjack88.core.command;

/**
 * Handles prefix + splitting message into command + args
 */
public class CommandParser {

	public static class ParsedCommand {
		private final String name;
		private final String[] args;
		
		public ParsedCommand(String name, String[] args) {
			this.name = name;
			this.args = args;
		}
		
		public String getName() {
			return name;
		}
		
		public String[] getArgs() {
			return args;
		}
	}
	
	public ParsedCommand parse(String rawMessage, String prefix) {
		if (!rawMessage.trim().startsWith(prefix))
			return null;
		
		String withoutPrefix = rawMessage.substring(prefix.length()).trim();
	
		if (withoutPrefix.isEmpty())
			return null;
		
		String[] split = withoutPrefix.split("\\s+");
		String name = split[0].toLowerCase();
		
		String[] args = new String[Math.max(0, split.length-1)];
		System.arraycopy(split, 1, args, 0, args.length);
		
		return new ParsedCommand(name, args);
	}
	
}
