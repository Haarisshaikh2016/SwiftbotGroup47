// Import all the libraries we need for the SwiftBot, images, files, etc.
import swiftbot.Button;
import swiftbot.SwiftBotAPI;
import swiftbot.ImageSize;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;

// This is the main class for the SwiftBot program. Think of it as the blueprint for the whole thing.
// In OOP terms, this is where we encapsulate all the behavior and state of the program.
public class Main {
    // These are instance variables. They represent the state of the program.
    // Encapsulation is key hereâ€”we keep these variables private so they can't be messed with from outside the class.
    private SwiftBotAPI swiftBot;          // Represents the physical SwiftBot.
    private CameraHandler cameraHandler;   // Handles all the camera-related logic.
    private boolean isRunning = false;     // Tracks if the program is running.
    private boolean isWanderingMode = false; // Tracks if the bot is in wandering mode.
    private double batteryLevel = 100;     // Simulates the battery level.
    private List<String> executionLog = new ArrayList<>(); // Logs all the actions and events.
    private int[] previousLightIntensities = new int[3];   // Stores the last light intensity readings.
    private Random random = new Random();  // Used for random decision-making.
    private int totalDistance = 0;         // Tracks the total distance the bot has moved.
    private int obstaclesDetected = 0;     // Counts how many obstacles the bot has detected.
    private List<Integer> lightIntensityInstances = new ArrayList<>(); // Stores light intensity data over time.
    private List<String> movementDecisions = new ArrayList<>(); // Keeps track of the bot's movement decisions.

    // This is the constructor. It initializes the SwiftBot and camera handler when the program starts.
    // In OOP, the constructor is where we set up the initial state of the object.
    public Main() {
        swiftBot = new SwiftBotAPI();      // Create a new SwiftBot instance.
        cameraHandler = new CameraHandler(swiftBot); // Initialize the camera handler.
    }

    // This is the main method that starts the program. Think of it as the "on" button.
    public void start() {
        displayWelcomeScreen(); // Show the welcome screen with instructions.

        // Set up the buttons so they do stuff when you press them.
        // This is an example of event-driven programming, where actions are triggered by button presses.
        swiftBot.enableButton(Button.A, () -> {
            System.out.println("Button A Pressed. Starting SwiftBot...");
            isRunning = true; // Start the main loop.
            initializeProgram(); // Initialize the program.
        });

        swiftBot.enableButton(Button.X, () -> {
            System.out.println("Button X Pressed. Terminating SwiftBot...");
            terminateProgram(); // Stop the program.
        });

        // Main loop for the light-seeking process.
        // This is the core logic of the program, running continuously while the program is active.
        while (true) {
            if (isRunning) {
                checkBatteryLevel(); // Check and update the battery level.

                // If the battery level is 10% or below, initiate safe shutdown mode.
                if (batteryLevel <= 10) {
                    safeShutdownMode();
                    break; // Exit the main loop.
                }

                // Capture an image using the SwiftBot's camera.
                // This is an example of modularity: the camera functionality is encapsulated in the `takeStill` method.
                BufferedImage image = swiftBot.takeStill(ImageSize.SQUARE_480x480);
                if (image == null) {
                    System.out.println("Failed to capture image.");
                    logData("Failed to capture image."); // Log the failure.
                    continue;
                }

                // Calculate light intensities from the captured image.
                // This is another example of modularity: the `calculateIntensities` method handles image processing.
                double[] lightIntensitiesDouble = cameraHandler.calculateIntensities(image);
                int[] lightIntensities = new int[3];
                for (int i = 0; i < 3; i++) {
                    lightIntensities[i] = (int) lightIntensitiesDouble[i]; // Convert double to int.
                }
                displayLightIntensityScreen(lightIntensities); // Display the light intensities.

                // Log the light intensity instance.
                int maxIntensity = Math.max(lightIntensities[0], Math.max(lightIntensities[1], lightIntensities[2]));
                lightIntensityInstances.add(maxIntensity);

                // Check if the light intensity has changed significantly.
                // This is an example of modularity: the `hasLightIntensityChanged` method encapsulates the logic for checking changes.
                if (hasLightIntensityChanged(lightIntensities)) {
                    if (isWanderingMode) {
                        System.out.println("Light intensity changed. Exiting WanderingMode...");
                        isWanderingMode = false; // Exit WanderingMode.
                    }
                    int direction = getDirectionWithHighestIntensity(lightIntensities);
                    moveSwiftBot(direction, lightIntensities); // Move toward the brightest light.
                } else {
                    // If light intensity hasn't changed, enter WanderingMode.
                    if (!isWanderingMode) {
                        System.out.println("Light intensity unchanged. Entering WanderingMode...");
                        isWanderingMode = true; // Enter WanderingMode.
                    }
                    wander(lightIntensities); // Wander randomly.
                }

                // Update the previous light intensities for comparison.
                System.arraycopy(lightIntensities, 0, previousLightIntensities, 0, 3);

                // Add a delay between iterations.
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            } else {
                // Wait for Button A to start the program.
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Display the welcome screen with instructions.
    // This is an example of modularity: the welcome screen logic is encapsulated in its own method.
    private void displayWelcomeScreen() {
        System.out.println("=============================================");
        System.out.println("       SwiftBot Light-Seeking Program       ");
        System.out.println("=============================================");
        System.out.println("Welcome! Press 'A' to start the SwiftBot.");
        System.out.println("The bot will search for the brightest light source in its environment.");
        System.out.println("Instructions:");
        System.out.println("1. Ensure the SwiftBot is in a well-lit or dark room.");
        System.out.println("2. Press 'A' to begin the light-seeking process.");
        System.out.println("3. Press 'X' at any time to stop the program.");
        System.out.println("=============================================");
    }

    // Initialize the program by clearing the log and starting fresh.
    // This is another example of modularity: initialization logic is separated into its own method.
    private void initializeProgram() {
        executionLog.clear(); // Clear previous log data.
        lightIntensityInstances.clear(); // Clear previous light intensity instances.
        movementDecisions.clear(); // Clear previous movement decisions.
        totalDistance = 0; // Reset total distance.
        obstaclesDetected = 0; // Reset obstacles detected.
        logData("Program started."); // Log the program start.
    }

    // Display the current light intensities.
    // Modularity again: this method handles displaying light intensity data.
    private void displayLightIntensityScreen(int[] lightIntensities) {
        System.out.println("=============================================");
        System.out.println("       SwiftBot Light-Seeking Program       ");
        System.out.println("=============================================");
        System.out.println("Light Intensities:");
        System.out.println("- Left:   " + lightIntensities[0]);
        System.out.println("- Centre: " + lightIntensities[1]);
        System.out.println("- Right:  " + lightIntensities[2]);
        System.out.println("=============================================");

        // Log the light intensities.
        logData("Light Intensities - Left: " + lightIntensities[0] + ", Centre: " + lightIntensities[1] + ", Right: " + lightIntensities[2]);
    }

    // Check if the light intensity has changed significantly.
    // Modularity: this method encapsulates the logic for checking light intensity changes.
    private boolean hasLightIntensityChanged(int[] lightIntensities) {
        int threshold = 5; // Reduced threshold for stricter change detection.
        for (int i = 0; i < 3; i++) {
            if (Math.abs(lightIntensities[i] - previousLightIntensities[i]) > threshold) {
                return true; // Light intensity has changed.
            }
        }
        return false; // Light intensity has not changed.
    }

    // Wander randomly in WanderingMode.
    // Modularity: this method handles the wandering behavior.
    private void wander(int[] lightIntensities) {
        int direction = random.nextInt(3); // Randomly choose a direction (0: Left, 1: Centre, 2: Right).
        System.out.println("Randomly chosen direction: " + getDirectionName(direction));

        // Log the movement decision.
        movementDecisions.add("WanderingMode: Move " + getDirectionName(direction));

        // Move in the chosen direction for 1 second.
        moveSwiftBot(direction, lightIntensities);
    }

    // Move the SwiftBot in the specified direction.
    // Modularity: this method encapsulates the movement logic.
    private void moveSwiftBot(int direction, int[] lightIntensities) {
        double distance = swiftBot.useUltrasound(); // Check for obstacles.
        if (distance < 50) {
            // Obstacle detected.
            obstaclesDetected++;
            displayObstacleDetectionScreen(distance); // Display obstacle detection screen.

            // Capture and save an image of the obstacle with a unique filename.
            BufferedImage obstacleImage = swiftBot.takeStill(ImageSize.SQUARE_480x480);
            if (obstacleImage != null) {
                try {
                    File outputFile = new File("/data/home/pi/obstacle_" + obstaclesDetected + ".jpg");
                    ImageIO.write(obstacleImage, "jpg", outputFile);
                    System.out.println("Obstacle image saved at: " + outputFile.getAbsolutePath());
                } catch (IOException e) {
                    System.out.println("Failed to save obstacle image.");
                    e.printStackTrace();
                }
            }

            distance = swiftBot.useUltrasound(); // Check again after waiting.
            if (distance < 50) {
                // Obstacle still present, choose the second-highest light intensity direction.
                direction = getSecondHighestIntensityDirection(lightIntensities);
                System.out.println("Obstacle still present. Moving in direction with second-highest light intensity: " + getDirectionName(direction));
                movementDecisions.add("Obstacle Detected: Move " + getDirectionName(direction));
            }
        } else {
            // Log the movement decision.
            movementDecisions.add("Move " + getDirectionName(direction));
        }

        // Turn off underlights before moving.
        swiftBot.fillUnderlights(new int[] {0, 0, 0});

        // Log the movement.
        System.out.println("=============================================");
        System.out.println("       SwiftBot Light-Seeking Program       ");
        System.out.println("=============================================");
        System.out.println("Movement Confirmation:");
        System.out.println("- Direction: " + getDirectionName(direction));
        System.out.println("=============================================");

        // Update total distance traveled (assuming 10 cm per movement).
        totalDistance += 10;

        // Move the robot based on the chosen direction.
        switch (direction) {
            case 0: // Left
                swiftBot.move(-50, 50, 1000); // Turn left.
                break;
            case 1: // Centre
                swiftBot.move(50, 50, 1000); // Move forward.
                break;
            case 2: // Right
                swiftBot.move(50, -50, 1000); // Turn right.
                break;
        }
    }

    // Get the direction with the highest light intensity.
    // Modularity: this method encapsulates the logic for finding the brightest direction.
    private int getDirectionWithHighestIntensity(int[] lightIntensities) {
        if (lightIntensities[0] > lightIntensities[1] && lightIntensities[0] > lightIntensities[2]) {
            return 0; // Left.
        } else if (lightIntensities[1] > lightIntensities[0] && lightIntensities[1] > lightIntensities[2]) {
            return 1; // Centre.
        } else {
            return 2; // Right.
        }
    }

    // Get the direction with the second-highest light intensity.
    // Modularity: this method encapsulates the logic for finding the second-brightest direction.
    private int getSecondHighestIntensityDirection(int[] lightIntensities) {
        if (lightIntensities[0] > lightIntensities[1] && lightIntensities[0] < lightIntensities[2]) {
            return 0; // Left.
        } else if (lightIntensities[1] > lightIntensities[0] && lightIntensities[1] < lightIntensities[2]) {
            return 1; // Centre.
        } else {
            return 2; // Right.
        }
    }

    // Convert direction index to a readable name.
    // Modularity: this method encapsulates the logic for converting direction numbers to names.
    private String getDirectionName(int direction) {
        switch (direction) {
            case 0: return "Left";
            case 1: return "Centre";
            case 2: return "Right";
            default: return "Unknown";
        }
    }

    // Display the obstacle detection screen and wait for 10 seconds.
    // Modularity: this method handles the obstacle detection logic.
    private void displayObstacleDetectionScreen(double distance) {
        System.out.println("=============================================");
        System.out.println("       SwiftBot Light-Seeking Program       ");
        System.out.println("=============================================");
        System.out.println("Obstacle Detected!");
        System.out.println("Distance: " + distance + " cm");
        System.out.println("Please remove object from SwiftBot's path");
        System.out.println("Waiting for 10 seconds...");

        // Turn underlights red.
        swiftBot.fillUnderlights(new int[] {255, 0, 0});

        // Countdown for 10 seconds.
        for (int i = 10; i > 0; i--) {
            System.out.println("Countdown: " + i);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println("=============================================");

        // Log the obstacle detection.
        logData("Obstacle Detected at " + distance + " cm");
    }

    // Check and update the battery level.
    // Modularity: this method handles the battery level logic.
    private void checkBatteryLevel() {
        batteryLevel -= 0.2; // Deplete battery by 0.2% every second.

        // Show battery percentage only at specific levels.
        if (batteryLevel <= 100 && batteryLevel > 99.9) {
            System.out.println("Battery Level: 100%");
            swiftBot.fillUnderlights(new int[] {0, 255, 0}); // Green.
        } else if (batteryLevel <= 50 && batteryLevel > 49.9) {
            System.out.println("Battery Level: 50%");
            swiftBot.fillUnderlights(new int[] {255, 255, 0}); // Yellow.
        } else if (batteryLevel <= 20 && batteryLevel > 19.9) {
            System.out.println("Battery Level: 20%");
            swiftBot.fillUnderlights(new int[] {255, 128, 0}); // Orange.
        } else if (batteryLevel <= 10 && batteryLevel > 9.9) {
            System.out.println("Battery Level: 10%");
            swiftBot.fillUnderlights(new int[] {255, 0, 0}); // Red.
        }
    }

    // Safe Shutdown Mode.
    // Modularity: this method handles the safe shutdown logic.
    private void safeShutdownMode() {
        System.out.println("Battery Level: 10% - Initiating Safe Shutdown Mode...");

        // Stop the robot.
        swiftBot.stopMove(); // Use stopMove() to stop the robot.
        System.out.println("Robot stopped.");

        // Blink underlights red to indicate shutdown.
        for (int i = 0; i < 5; i++) {
            swiftBot.fillUnderlights(new int[] {255, 0, 0}); // Red.
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            swiftBot.fillUnderlights(new int[] {0, 0, 0}); // Off.
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Log the shutdown event.
        logData("Safe Shutdown Mode initiated at 10% battery.");

        // Terminate the program.
        System.out.println("Shutting down...");
        System.exit(0);
    }

    // Log data to the execution log.
    // Modularity: this method handles logging.
    private void logData(String message) {
        executionLog.add(message); // Add the message to the log.
        try (FileWriter writer = new FileWriter("log.txt", true)) {
            writer.write(message + "\n"); // Write the message to the log file.
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Terminate the program and display the execution log.
    // Modularity: this method handles program termination.
    private void terminateProgram() {
        isRunning = false;
        System.out.println("=============================================");
        System.out.println("       SwiftBot Light-Seeking Program       ");
        System.out.println("=============================================");
        System.out.println("Program Stopped!");
        System.out.println("Do you want to view the execution log?");
        System.out.println("- Press 'Y' to view the log.");
        System.out.println("- Press 'X' to exit without viewing.");
        System.out.println("=============================================");

        // Disable existing button functions.
        swiftBot.disableButton(Button.Y);
        swiftBot.disableButton(Button.X);

        // Enable new button functions.
        swiftBot.enableButton(Button.Y, () -> {
            displayExecutionLogScreen(); // Display the execution log.

            // Add a 3-second underlight delay before shutting down.
            System.out.println("Shutting down in 3 seconds...");
            displayBatteryUnderlights(); // Show battery level underlights.
            try {
                Thread.sleep(3000); // Wait for 3 seconds.
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            swiftBot.disableUnderlights();
            System.exit(0);
        });

        swiftBot.enableButton(Button.X, () -> {
            System.out.println("Exiting without viewing log. Shutting down in 3 seconds...");

            // Add a 3-second underlight delay before shutting down.
            displayBatteryUnderlights(); // Show battery level underlights.
            try {
                Thread.sleep(3000); // Wait for 3 seconds.
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            swiftBot.disableUnderlights();
            System.exit(0);
            return;
        });
    }

    // Display underlights based on battery level.
    // Modularity: this method handles underlight feedback.
    private void displayBatteryUnderlights() {
        if (batteryLevel <= 100 && batteryLevel > 50) {
            swiftBot.fillUnderlights(new int[] {0, 255, 0}); // Green.
        } else if (batteryLevel <= 50 && batteryLevel > 20) {
            swiftBot.fillUnderlights(new int[] {255, 255, 0}); // Yellow.
        } else if (batteryLevel <= 20 && batteryLevel > 10) {
            swiftBot.fillUnderlights(new int[] {255, 128, 0}); // Orange.
        } else if (batteryLevel <= 10) {
            swiftBot.fillUnderlights(new int[] {255, 0, 0}); // Red.
        }
    }

    // Display the execution log in the specified format.
    // Modularity: this method handles displaying the execution log.
    private void displayExecutionLogScreen() {
        System.out.println("=============================================");
        System.out.println("       SwiftBot Light-Seeking Program       ");
        System.out.println("=============================================");
        System.out.println("Execution Log:");
        System.out.println("- Initial Light Intensity: 100");
        System.out.println("- Brightest Light Detected: " + getMaxLightIntensity());
        System.out.println("- Light Detected: " + lightIntensityInstances.size() + " times");

        // Ensure we only iterate up to the smaller list's size.
        int minSize = Math.min(lightIntensityInstances.size(), movementDecisions.size());
        for (int i = 0; i < minSize; i++) {
            System.out.println("  - Instance " + (i + 1) + ": " + lightIntensityInstances.get(i) + " (Decision: " + movementDecisions.get(i) + ")");
        }

        System.out.println("- Total Distance Travelled: " + totalDistance + " cm");
        System.out.println("- Movements:");
        System.out.println("  - Straight ahead: " + countMovements("Centre") + " cm");
        System.out.println("  - Left: " + countMovements("Left") + " cm");
        System.out.println("  - Right: " + countMovements("Right") + " cm");
        System.out.println("- Obstacles Detected: " + obstaclesDetected);
        System.out.println("  - Images saved at: /data/home/pi/obstacle_*.jpg");

        // Display battery level and update underlights.
        System.out.println("=============================================");
        System.out.println("Battery Level: " + (int) batteryLevel + "%");

        // Update underlights based on battery level.
        displayBatteryUnderlights();

        System.out.println("=============================================");
    }

    // Helper method to get the maximum light intensity detected.
    // Modularity: this method encapsulates the logic for finding the max light intensity.
    private int getMaxLightIntensity() {
        int max = 0;
        for (int intensity : lightIntensityInstances) {
            if (intensity > max) {
                max = intensity;
            }
        }
        return max;
    }

    // Helper method to count movements in a specific direction.
    // Modularity: this method encapsulates the logic for counting movements.
    private int countMovements(String direction) {
        int count = 0;
        for (String decision : movementDecisions) {
            if (decision.contains(direction)) {
                count++;
            }
        }
        return count * 10; // Assuming 10 cm per movement.
    }

    // Main method to start the program.
    public static void mainLS() {
        Main main = new Main(); // Create an instance of the Main class.
        main.start(); // Start the program.
    }
}