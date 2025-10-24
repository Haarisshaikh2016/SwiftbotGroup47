import java.util.HashMap;
import java.util.Random;
import java.util.Scanner;
import swiftbot.*;

public class SnakesandLadders {
    private static final int BOARD_SIZE = 100;
    private static HashMap<Integer, Integer> snakes;
    private static HashMap<Integer, Integer> ladders;
    private static Random rand;
    private static SwiftBotAPI bot;
    private static int playerPosition = 1; // Starting position

    public static void mainsnl() {
        bot = new SwiftBotAPI();
        rand = new Random();
        initializeBoard();

        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to Snakes and Ladders! Press 'R' to roll the dice. Press 'Q' to quit.");

        while (true) {
            System.out.print("Enter your choice: ");
            String input = scanner.nextLine().trim().toUpperCase();

            if (input.equals("R")) {
                int diceRoll = rollDice();
                System.out.println("You rolled a " + diceRoll);
                movePlayer(diceRoll);
                changeLightsRandomly(); // Change lights to a random colour

                if (playerPosition >= BOARD_SIZE) {
                    System.out.println("Congratulations! You won!");
                    bot.fillUnderlights(new int[]{0, 255, 0}); // Green lights for victory
                    break;
                }
            } else if (input.equals("Q")) {
                System.out.println("Game exited.");
                System.exit(0);
       
                break;
            } else {
                System.out.println("Invalid input. Please press 'R' to roll or 'Q' to quit.");
            }
        }
        scanner.close();
    }

    // Initialise board with snakes and ladders
    private static void initializeBoard() {
        snakes = new HashMap<>();
        ladders = new HashMap<>();

        // Define snakes (going down)
        snakes.put(99, 10);
        snakes.put(85, 45);
        snakes.put(50, 5);
        snakes.put(25, 2);

        // Define ladders (going up)
        ladders.put(3, 22);
        ladders.put(6, 25);
        ladders.put(20, 44);
        ladders.put(57, 96);
    }

    // Roll dice (1 to 6)
    private static int rollDice() {
        return rand.nextInt(6) + 1;
    }

    // Move player and SwiftBot based on dice roll
    private static void movePlayer(int diceRoll) {
        int newPosition = playerPosition + diceRoll;

        if (newPosition > BOARD_SIZE) {
            System.out.println("You must roll exactly " + (BOARD_SIZE - playerPosition) + " to win.");
            return;
        }

        System.out.println("Rolling to move from position " + playerPosition + " to position " + newPosition);

        // Move the SwiftBot step by step
        for (int i = 0; i < diceRoll; i++) {
            playerPosition++;
            System.out.println("Bot moved to position " + playerPosition);
            moveForward(); // Move forward 5 cm

            // Simulate turning for board logic (e.g., turning left or right)
            if (i % 2 == 0) { // Example logic to turn left
                turnLeft();
            } else { // Example logic to turn right
                turnRight();
            }

            // Check for snakes or ladders on each step
            if (ladders.containsKey(playerPosition)) {
                System.out.println("Ladder! Climbing up from " + playerPosition + " to " + ladders.get(playerPosition));
                int steps = ladders.get(playerPosition) - playerPosition;
                playerPosition = ladders.get(playerPosition);
                moveforward(steps); // Move forward for ladder
                bot.fillUnderlights(new int[]{0, 0, 255}); // Blue light for ladders
                break;
            } else if (snakes.containsKey(playerPosition)) {
                System.out.println("Snake! Sliding down from " + playerPosition + " to " + snakes.get(playerPosition));
                int steps = playerPosition - snakes.get(playerPosition);
                playerPosition = snakes.get(playerPosition);
                moveBackward(steps); // Move backward for snake
                bot.fillUnderlights(new int[]{255, 0, 0}); // Red light for snakes
                break;
            }
        }

        System.out.println("Player now at position " + playerPosition);
    }

    private static void moveforward(int steps) {
		// TODO Auto-generated method stub
		
	}

	// Move SwiftBot forward by 5 cm
    private static void moveForward() {
        bot.move(100, 100, 500); // Adjusted to 500 ms for 5 cm
    }

    // Move SwiftBot backward by steps (5 cm per step)
    private static void moveBackward(int steps) {
        bot.move(-100, -100, steps * 500); // Adjusted to 500 ms per step for 5 cm
    }

    // Turn SwiftBot left
    private static void turnLeft() {
        bot.move(-50, 50, 500); // Adjusted to 500 ms for turning
    }

    // Turn SwiftBot right
    private static void turnRight() {
        bot.move(50, -50, 500); // Adjusted to 500 ms for turning
    }

    // Change SwiftBot lights to a random colour
    private static void changeLightsRandomly() {
        int r = rand.nextInt(256);
        int g = rand.nextInt(256);
        int b = rand.nextInt(256);
        bot.fillUnderlights(new int[]{r, g, b});
    }
}


