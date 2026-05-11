package rkwilli2.theblackjack88.modules.general;

import rkwilli2.theblackjack88.core.command.Command;
import rkwilli2.theblackjack88.core.command.CommandContext;

public class PingCommand implements Command {

	@Override
	public String getName() {
		return "ping";
	}

	@Override
	public String getSyntax() {
		return getName();
	}

	@Override
	public String getDescription() {
		return "AYOOOO REACTION TIME CHECK!";
	}

	@Override
	public String getModule() {
		return GeneralModule.NAME;
	}

	@Override
	public void execute(CommandContext context) {
		long gatewayPing = context.getEvent().getJDA().getGatewayPing();
		
		context.getMessage().reply("Pong! My latency is " + gatewayPing + " ms").queue();
	}

}
