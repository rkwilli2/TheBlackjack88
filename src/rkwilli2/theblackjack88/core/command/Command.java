package rkwilli2.theblackjack88.core.command;

public interface Command {

	String getName();
	String getSyntax();
	String getDescription();
	String getModule();
	
	/**
	 * Optional aliases
	 */
	default String[] getAliases() {
		return new String[0];
	}

	void execute(CommandContext context);
}
