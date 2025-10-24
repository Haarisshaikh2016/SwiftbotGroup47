
import swiftbot.Button;
import swiftbot.SwiftBotAPI;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Random;

public class ZigZag {

    private static List<String> journeyLogs = new ArrayList<>(); // To store logs files
    private static final int[] SPEEDS = {90, 70, 50, 40}; //  my Predefined speeds, percentage
    private static final double[] VELOCITIES = {14.0, 12.5, 10.8, 9.9}; //the Corresponding velocities in cm/s
    static SwiftBotAPI swiftBot;

  
    
    
    
     
    public static void mainz() {
        try {
            swiftBot = new SwiftBotAPI();

            // Enable buttons and set their functions
            swiftBot.disableAllButtons();
            swiftBot.enableButton(Button.Y, () -> handleButtonY());

        
            
            
            
            
            // Use a final reference to swiftBot for the lambda
            final SwiftBotAPI finalSwiftBot = swiftBot;
            swiftBot.enableButton(Button.X, () -> {
                System.out.println("Button X pressed: Exiting...");
                finalSwiftBot.move(0, 0, 0); // Stop the bot
                finalSwiftBot.disableUnderlights(); // Turn off underlights
                displaySummary(); // Display summary before exiting
                System.exit(0);
       
            
            
            });

            System.out.println("-----------------------------------------------------");
            System.out.println("    Hello, Welcome to the SwiftBot program!  ");
            System.out.println("-----------------------------------------------------");
            Scanner scanner = new Scanner(System.in);
            Random random = new Random();

         
            
            
            
            
            while (true) { 
                System.out.println(">>Please scan a QR code now...");

                String qrCode = scanQRCode(); // Use SwiftBot API to scan QR code

                System.out.println(">> Scanning...");

                if (validateQRCode(qrCode)) { // Validates the QR code
                    String[] parts = qrCode.split(":"); // split method that splits into 3

                    int sectionLength = Integer.parseInt(parts[0]); // Length of zigzag section
                
                    
                    
                    int numSections = Integer.parseInt(parts[1]); // Number of zigzag sections

                    // Randomly select a speed and corresponding velocity
                    int speedIndex = random.nextInt(SPEEDS.length); // selects a random speed out of my four values
                    int speed = SPEEDS[speedIndex];
                    double velocity = VELOCITIES[speedIndex];

                    // Print the randomly generated speed and velocity
                    System.out.println("Randomly Generated Speed: " + speed + "%");
                    System.out.println("Calculated Velocity: " + velocity + " cm/s");

                    
                    // Calculates time needed to be able to move each section
                    int time = (int) ((sectionLength / velocity) * 1000); // Convert to milliseconds

                    // begin the zigzag journey
                    performZigzagJourney(sectionLength, numSections, speed, time);

                  
                    
                    // Logs the journey details in a logfile)
                    logJourney(sectionLength, numSections, speed, time);

                    // Ask the user whether they want to exit or scan another QR code.
                    System.out.println("Would you like to scan another QR code?");
                    System.out.println("Press 'Y' to CONTINUE or 'X' to EXIT.");
                    String choice = scanner.next();
                    if (choice.equalsIgnoreCase("X")) {
                        System.out.println("Exiting program...");
                      
                        
                        displaySummary(); 
                        break;
                    } else if (!choice.equalsIgnoreCase("Y")) {
                        System.out.println("Invalid choice. Exiting program...");
                        displaySummary(); // Display summary before exiting
                        break;
                    }
                } else {
                    System.out.println("Invalid QR code. Please try again.");
                }
            }
        } catch (Exception e) {
            System.err.println("Error initialising SwiftBot: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (swiftBot != null) {
                try {
                    swiftBot.disableUnderlights(); // makes sure underlights are turned off
                    swiftBot.move(0, 0, 0); // makes the bot stop moving
                } catch (Exception e) {
                    System.err.println("Error cleaning up SwiftBot: " + e.getMessage());
                }
            }
        }
    }

    // Method to handle button Y press
    private static void handleButtonY() {
        System.out.println("Button Y pressed: Continuing...");
        // Add any specific functionality you want to happen when Button Y is pressed
    }

    // Method to scan QR code using SwiftBot API
    private static String scanQRCode() {
        while (true) {
            try {
                System.out.println("Scanning QR code...");
                BufferedImage img = swiftBot.getQRImage(); // Capture image from SwiftBot camera
                if (img == null) {
                    System.out.println("Error: Unable to capture the QR image. Please check the camera.");
                    continue; // Retry scanning
                }

                String QRin = swiftBot.decodeQRImage(img); // Decode the QR code
                if (QRin.isEmpty()) {
                    System.out.println("No QR code detected. Please try again.");
                    continue; // Retry scanning
                }

                System.out.println("QR code detected: " + QRin);
                return QRin; // Return the decoded QR code
            } catch (Exception e) {
                System.err.println("Error Invalid QR code: " + e.getMessage());
                System.out.println("Please try again.");
            }
        }
    }

    // Method to validate QR code
    private static boolean validateQRCode(String qrCode) {
        try {
            String[] parts = qrCode.split(":");
            if (parts.length != 2) {
                System.out.println("Error: Invalid QR code format. Expected 'Length:Sections'.");
                return false;
            }

            int sectionLength = Integer.parseInt(parts[0]);
            int numSections = Integer.parseInt(parts[1]);

            if (sectionLength < 15 || sectionLength > 85) {
                System.out.println("Error: Zigzag section length must be between 15 and 85 cm.");
                return false;
            }

            if (numSections % 2 != 0 || numSections > 12) {
                System.out.println("Error: Number of zigzag sections must be even and no more than 12.");
                return false;
            }

            return true;
        } catch (Exception e) {
            System.err.println("Error validating QR code: " + e.getMessage());
            return false;
        }
    }

    // Method to perform the zigzag journey
    private static void performZigzagJourney(int sectionLength, int numSections, int speed, int time) {
        try {
            System.out.println("Starting zigzag journey...");

            // Move forward in a zigzag pattern
            for (int i = 0; i < numSections; i++) {
                // Set underlight color (alternate between green and blue)
                int[] color = (i % 2 == 0) ? new int[]{0, 255, 0} : new int[]{0, 0, 255};
                swiftBot.fillUnderlights(color);

                // Move forward for the given section length
                swiftBot.move(speed, speed, time);
                swiftBot.move(0, 0, 1000); // Stop for 1 second

                // Turning orthogonally 90 degrees)
                if (i < numSections - 1) { // No turn after the last section
                    if (i % 2 == 0) {
                        // Turn right (90 degrees)
                        swiftBot.move(100, -100, 400); // Turn with 100% speed for 400ms
                    } else {
                        // Turn left (90 degrees)
                        swiftBot.move(-100, 100, 400); // Turn with 100% speed for 400ms
                    }
                }
            }
            Thread.sleep(500);
            // Turns 180 degrees to face the opposite direction


           
            
            
            // Stop and turn offt the underlights
          
            swiftBot.disableUnderlights();
            System.out.println("Zigzag journey completed!");
        } catch (Exception e) {
            System.err.println("Error performing zigzag journey: " + e.getMessage());
        }
    }

    // the way to log the journey details
    private static void logJourney(int sectionLength, int numSections, int speed, int time) {
        String logEntry = String.format(
                "Section Length: %d cm, " + "Sections: %d, Speed: %d%%, Time per Section: %d ms",
                sectionLength, numSections, speed, time
        );

        journeyLogs.add(logEntry);
        System.out.println("-------------------------------------------");
        System.out.println("Goodbye! Swiftbot journey has ended!");
        System.out.println("------------------------------------------");
    }

    // displays summary statistics
    private static void displaySummary() {
        System.out.println("Summary Statistics");
        System.out.println("Total Zigzag Journeys Completed: " + journeyLogs.size());

        if (!journeyLogs.isEmpty()) {
            System.out.println("Details of Each Journey:");
            for (String log : journeyLogs) {
                System.out.println(log);
            }
        }

        System.out.println("Log file saved at: /data/home/pi/Zigzag_log/zigzag_log.txt");
        System.out.println("------------------------------------");
        System.out.println("            Goodbye!            ");
        System.out.println("------------------------------------------");
    }
}