package rkwilli2.theblackjack88;

import java.util.Scanner;

import rkwilli2.theblackjack88.core.Bot;

public class TheBlackjack88 {

	public static void main(String[] args) {
		Bot bot = new Bot();
		bot.start(".env");
		
		Scanner kboard = new Scanner(System.in);
		String in = kboard.nextLine().trim();
		while (!in.equals("stop"))
			in = kboard.nextLine().trim();
		
		kboard.close();
		bot.shutdown();
	}
	
}
