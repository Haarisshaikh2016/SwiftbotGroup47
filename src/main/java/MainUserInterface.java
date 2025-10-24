import java.util.InputMismatchException;
import java.util.Scanner;
import swiftbot.*;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicReference;
import java.awt.image.BufferedImage;


public class MainUserInterface {

	public static void main(String[] args) {
		CombinedProjects();
	}

	public static void CombinedProjects() {
		
		
		
		MainSequence Navigate = new MainSequence();
		
		System.out.println("");
		
		System.out.println("");
		System.out.println("Welcome to our groups Swiftbot project!");
		System.out.println("We have created 10 different projects compatible with the Swiftbot");
		System.out.println("From this program, you will be able to experience all of them.");
		System.out.println("__________             ______________ ");
		System.out.println("\\______   \\           /  |  \\______  \\");
		System.out.println(" |    |  _/  ______  /   |  |_  /    /");
		System.out.println("|    |   \\ /_____/ /    ^   / /    /");
		System.out.println(" |______  /         \\____   | /____/ ");
		System.out.println("        \\/               |__|        ");
		

		System.out.println("Depending on which product you would like to see,");
		System.out.println("please press type the corresponding number and enter.");
		System.out.println("");
		System.out.println("1: SEARCH FOR LIGHT    2: DANCE");
		System.out.println("3: MASTER MIND         4: DRAW SHAPE");
		System.out.println("5: TUNNEL VISION       6: DETECT OBJECT");
		System.out.println("7: TRAFFIC LIGHT       8: NAVIGATE");
		System.out.println("9: SNAKES AND LADDERS  10: ZIGZAG");
		System.out.println("");
		System.out.println("============== 11: EXIT ===============");

		Scanner UserInput = new Scanner(System.in);

		while (true) {
			try {
				switch (UserInput.nextInt()) {

				case 1:
					System.out.println("EXECUTING SEARCH FOR LIGHT...");
					System.out.println("");
					Main.mainLS();
					break;
				case 2:
					System.out.println(" EXECUTING DANCE...");
					System.out.println("");
					SwiftBot_Dance.mainDance();
					break;
				case 3:
					System.out.println("EXECUTING MASTER MIND...");
					System.out.println("");
					MasterMind.mainMasterMind();
					break;
				case 4:
					System.out.println("EXECUTING DRAW SHAPE...");
					System.out.println("");
					DrawShape.mainD();
					
					break;
				case 5:
					System.out.println("EXECUTING TUNNEL VISION...");
					System.out.println("INCOMPLETE PROJECT");
					System.out.println("TRY ANOTHER PROGRAM: ");
					break;
				case 6:
					System.out.println("EXECUTING DETECT OBJECT...");
					System.out.println("");
					DetectObject.mainDO();
					break;
				case 7:
					System.out.println("EXECUTING TRAFFIC LIGHT...");
					System.out.println("");
					TrafficLights.mainTL();
					break;
				case 8:
					System.out.println("EXECUTING NAVIGATE...");
					System.out.println("");
					MainSequence.mainNav();
					break;
				case 9:
					System.out.println("EXECUTING SNAKES AND LADDERS...");
					System.out.println("");
					SnakesandLadders.mainsnl();
					break;
				case 10:
					System.out.println("EXECUTING ZIGZAG...");
					System.out.println("");
					ZigZag.mainz();
					
					break;
				case 11: 
					System.out.println("THANKS FOR PLAYING");
					System.out.println("EXITING PROGRAM!");
					System.exit(0);
				default:
					System.out.println("WRONG INPUT TRY AGAIN: ");
				}
			} catch (InputMismatchException e) {
				System.out.println("WRONG INPUT TRY AGAIN:");
				UserInput.nextLine();
			}
		}

	}
}
