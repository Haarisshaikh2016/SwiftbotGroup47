import swiftbot.SwiftBotAPI;
import swiftbot.Button;
import swiftbot.ImageSize;
import java.awt.image.BufferedImage;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
public class TrafficLights {
  // Initialize SwiftBotAPI instance
  private static SwiftBotAPI swiftBot;
  // Log file path
  private static final String LOG_FILE = "/data/home/pi/termination_log.txt";
  // Threshold distance for traffic light detection (30 cm)
  private static final double TRAFFIC_LIGHT_DISTANCE_THRESHOLD = 30.0;
  private static int totalRed = 0, totalGreen = 0, totalBlue = 0, totalEncounters = 0;
  private static long startTime;
  private static boolean running = true; // Flag to control the detectTrafficLight loop
  public static void mainTL () {
      startTime = System.currentTimeMillis(); // Record the start time
      try {
          // Create an instance of SwiftBotAPI
          swiftBot = new SwiftBotAPI();
          // Display welcome message
          System.out.println("Hello, press button 'A' to start.");
          System.out.println("Press button 'X' to terminate");
          System.out.println("Press button 'Y' to show the execution log");
          // Wait for Button A to be pressed
          waitForButtonPress();
      } catch (Exception e) {
          System.err.println("Error initializing SwiftBot: " + e.getMessage());
          e.printStackTrace();
      }
      System.out.println("-------------------------------------------------------------------------------------------------------------");

  }
  // Wait for Button A press and start the bot when pressed
  public static void waitForButtonPress() {
      // Enable Button A and define action when pressed
      swiftBot.enableButton(Button.A, () -> {
          System.out.println("Button A Pressed.");
          startBot();
      });
      // Enable Button X and define action when pressed
      swiftBot.enableButton(Button.X, () -> {
          System.out.println("Button X Pressed. Terminating program...");
          terminationProcess();
      });
      // Enable Button Y and define action when pressed
      swiftBot.enableButton(Button.Y, () -> {
          System.out.println("Button Y Pressed.");
          displayTerminationLog(); // Display the log without affecting the loop
      });
      // Enable Button B and define action when pressed
      swiftBot.enableButton(Button.B, () -> {
          System.out.println("Button B Pressed. Invalid input!");
          System.out.println("Please press Button A to start, Button X to terminate, or Button Y to show the execution log.");
      });
      
      System.out.println("-------------------------------------------------------------------------------------------------------------");

  }
  // Set underlight to yellow and start the Swiftbot
  public static void startBot() {
      // Set underlight to yellow
      setUnderlightYellow();
      // Add a delay of 1 second (1000 milliseconds) before moving
      try {
          Thread.sleep(1000); // Pause for 1 second
      } catch (InterruptedException e) {
          System.err.println("Error during delay: " + e.getMessage());
          e.printStackTrace();
      }
      // Move SwiftBot forward at initial speed 40%
      moveForward(40);
      // Start traffic light detection
      detectTrafficLight();
  }
  // Set the underlight colour to yellow (RGB: 255, 255, 0)
  public static void setUnderlightYellow() {
      int[] yellowRGB = {255, 255, 0}; // RGB for yellow
      // Set all underlights to yellow
      swiftBot.fillUnderlights(yellowRGB);
      System.out.println("Underlights set to yellow.");
  }
  // Move the SwiftBot forward at the given speed
  public static void moveForward(int speed) {
      // Move forward at the specified speed (40%)
      swiftBot.startMove(speed, speed); // Both left and right wheels move at the same speed
      System.out.println("Moving forward at " + speed + "% speed.");
  }
  // Detect traffic light and respond accordingly
  public static void detectTrafficLight() {
      while (running) { // Use the running flag to control the loop
          try {
              // Capture an image using the SwiftBot's camera
              BufferedImage image = swiftBot.takeStill(ImageSize.SQUARE_720x720);
              // Process the image to detect the traffic light colour
              String trafficLightColour = determineColourFromImage(image);
              // Measure the distance to the traffic light using the ultrasound sensor
              double distance = swiftBot.useUltrasound();
              // Display the traffic light colour and distance
              System.out.println("Detected Traffic Light Colour: " + trafficLightColour);
              System.out.println("Distance to Traffic Light: " + distance + " cm");
              // Check if the traffic light is within 30 cm
              if (distance <= TRAFFIC_LIGHT_DISTANCE_THRESHOLD) {
                  respondToTrafficLight(trafficLightColour);
              }
              // Add a small delay before the next detection cycle
              Thread.sleep(5000); // 5-second delay
          } catch (InterruptedException e) {
              // Handle interruption gracefully
              if (!running) {
                  System.out.println("Traffic light detection loop stopped.");
                  break; // Exit the loop if running is false
              }
              System.err.println("Error during traffic light detection: " + e.getMessage());
              e.printStackTrace();
          }
      }
  }
  // Detect the colour of the traffic light from the image
  public static String determineColourFromImage(BufferedImage image) {
      // Calculate the average RGB values for the image
      int width = image.getWidth();
      int height = image.getHeight();
      long RedPixel = 0, GreenPixel = 0, BluePixel = 0;
      int total_Pixels = width * height;
      for (int y = 0; y < height; y++) {
          for (int x = 0; x < width; x++) {
              int pixel = image.getRGB(x, y);
              RedPixel += (pixel >> 16) & 0xFF; // Extract red component
              GreenPixel += (pixel >> 8) & 0xFF; // Extract green component
              BluePixel += pixel & 0xFF; // Extract blue component
          }
      }
      int avgerage_R = (int) (RedPixel / total_Pixels);
      int avgerage_G = (int) (GreenPixel / total_Pixels);
      int avgerage_B = (int) (BluePixel / total_Pixels);
      // Determine the dominant colour based on average RGB values
      if (avgerage_R > avgerage_G && avgerage_R > avgerage_B) {
          return "RED";
      } else if (avgerage_G > avgerage_R && avgerage_G > avgerage_B) {
          return "GREEN";
      } else if (avgerage_B > avgerage_R && avgerage_B > avgerage_G) {
          return "BLUE";
      } else {
          return "UNKNOWN";
      }
  }
  // Respond to the traffic light based on its colour
  public static void respondToTrafficLight(String colour) {
      totalEncounters++; // Increment total encounters
      // Check if the total encounters have reached 5
      if (totalEncounters == 5) {
          celebratoryAction(); // Perform celebratory action
      }
      switch (colour.toUpperCase()) {
          case "RED":
              totalRed++; // Increment total red
              handleRedLight();
              break;
          case "GREEN":
              totalGreen++; // Increment total green
              handleGreenLight();
              break;
          case "BLUE":
              totalBlue++; // Increment total blue
              handleBlueLight();
              break;
          default:
              System.out.println("Unknown Traffic Light Colour. Ignoring...");
              break;
      }
      
      System.out.println("-------------------------------------------------------------------------------------------------------------");
  }
  // Handle red light
  public static void handleRedLight() {
      System.out.println("Red Light Detected. Stopping...");
      // Set underlights to red
      setUnderlightRed();
      // Stop the Swiftbot
      swiftBot.stopMove();
      // Wait for 1 second
      try {
          Thread.sleep(1000);
      } catch (InterruptedException e) {
          System.err.println("Error during delay: " + e.getMessage());
          e.printStackTrace();
      }
      //set undelight to yellow
      setUnderlightYellow();
      // Resume moving forward at initial speed
      moveForward(40);
      
      System.out.println("-------------------------------------------------------------------------------------------------------------");
  }
  // Handle green light
  public static void handleGreenLight() {
      System.out.println("Green Light Detected. Passing...");
      // Set underlights to green
      setUnderlightGreen();
      swiftBot.move(100, 100, 2000);
      // Stop for 1 second
      swiftBot.stopMove();
      try {
          Thread.sleep(1000);
      } catch (InterruptedException e) {
          System.err.println("Error during delay: " + e.getMessage());
          e.printStackTrace();
      }
      // Set underlights back to yellow
      setUnderlightYellow();
      // Resume moving forward at initial speed
      moveForward(40);
      
      System.out.println("-------------------------------------------------------------------------------------------------------------");
  }
  // Handle blue light
  public static void handleBlueLight() {
      try {
          int[] blue = {0, 0, 255}; // Blue colour
          for (int i = 0; i < 3; i++) {
              swiftBot.fillUnderlights(blue);
              Thread.sleep(500);
              swiftBot.disableUnderlights();
              Thread.sleep(500);
          }
      } catch (InterruptedException e) {
          e.printStackTrace();
      }
      swiftBot.stopMove();
      System.out.println("Yielding path for blue light... ");
      swiftBot.stopMove();
      swiftBot.move(0, 60, 1000); // Turn left 90 degrees
      swiftBot.move(0, 0, 1000);
      swiftBot.move(40, 40, 1000);
      swiftBot.move(0, 0, 1000);
      swiftBot.move(-40, -40, 1000);
      swiftBot.move(0, 0, 1000);
      swiftBot.move(0, -65, 950);
      setUnderlightYellow();
      moveForward(40);
  }
  // Set the underlight colour to red (RGB: 255, 0, 0)
  public static void setUnderlightRed() {
      int[] redRGB = {255, 0, 0}; // RGB for red
      // Set all underlights to red
      swiftBot.fillUnderlights(redRGB);
      System.out.println("Underlights set to red.");
  }
  // Set the underlight colour to green (RGB: 0, 255, 0)
  public static void setUnderlightGreen() {
      int[] greenRGB = {0, 255, 0}; // RGB for green
      // Set all underlights to green
      swiftBot.fillUnderlights(greenRGB);
      System.out.println("Underlights set to green.");
      System.out.print("\n");
  }
  // Perform a celebratory action when a certain number of traffic lights are encountered
  public static void celebratoryAction() {
      try {
          // Define a 2D array of colors (RGB values)
          int[][] colors = {
              {255, 0, 0},    // Red
              {0, 255, 0},    // Green
              {0, 0, 255},    // Blue
              {255, 255, 0},  // Yellow
              {255, 0, 255},  // Magenta
              {0, 255, 255}   // Cyan
          };
          // Blink the underlights in different colors
          for (int i = 0; i < colors.length; i++) {
              swiftBot.fillUnderlights(colors[i]); // Set underlights to the current color
              Thread.sleep(1000); // 1s delay between color changes
          }
          // Turn off the underlights after the celebration
          swiftBot.disableUnderlights();
      } catch (InterruptedException e) {
          System.err.println("Error during celebratory action: " + e.getMessage());
          e.printStackTrace();
      }
  }
  // Handle termination process
  public static void terminationProcess() {
      try {
          // Stop the Swiftbot
          swiftBot.stopMove();
          // Disable underlights
          swiftBot.disableUnderlights();
          // Set running to false to stop the detectTrafficLight loop
          running = false;
          // Display the prompt message
          System.out.println("Press 'Y' to view the execution log or 'X' again to terminate.");
          // Disable existing button functions for X and Y
          swiftBot.disableButton(Button.X);
          swiftBot.disableButton(Button.Y);
          // Re-enable Button X to terminate the program
          swiftBot.enableButton(Button.X, () -> {
              System.out.println("Button X Pressed. Terminating program...");
              saveTerminationLog(); // Save the log before exiting
              System.out.println("Thank you for playing the Traffic Light Detection Game! ^_^");
              System.exit(0);

          });
          // Re-enable Button Y to display the execution log
          swiftBot.enableButton(Button.Y, () -> {
              System.out.println("Button Y Pressed.");
              displayTerminationLog(); // Display the log
          });
      } catch (Exception e) {
          System.err.println("Error during termination: " + e.getMessage());
          e.printStackTrace();
      }
      
      
  }
  // Save termination log to file
  public static void saveTerminationLog() {
      try (FileWriter writer = new FileWriter(LOG_FILE, true)) {
          long endTime = System.currentTimeMillis();
          long duration = (endTime - startTime) / 1000; // Duration in seconds
          String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
          writer.write("Program terminated at: " + timestamp + "\n");
          writer.write("Total Traffic Light Encounters: " + totalEncounters + "\n");
          writer.write("Red Light Encounters: " + totalRed + "\n");
          writer.write("Green Light Encounters: " + totalGreen + "\n");
          writer.write("Blue Light Encounters: " + totalBlue + "\n");
          writer.write("Total Execution Duration: " + duration + " seconds\n\n");
          System.out.println("Termination log saved. File path: " + LOG_FILE);
      } catch (IOException e) {
          System.err.println("Error saving termination log: " + e.getMessage());
          e.printStackTrace();
      }
      
      System.out.println("-------------------------------------------------------------------------------------------------------------");
  }
  // Display termination log in the console
  public static void displayTerminationLog() {
      long endTime = System.currentTimeMillis();
      long duration = (endTime - startTime) / 1000; // Duration in seconds
      System.out.println("\n=== Execution Log ===");
      System.out.println("Total Traffic Light Encounters: " + totalEncounters);
      System.out.println("Red Light Encounters: " + totalRed);
      System.out.println("Green Light Encounters: " + totalGreen);
      System.out.println("Blue Light Encounters: " + totalBlue);
      System.out.println("Total Execution Duration: " + duration + " seconds");
    
      System.out.println("-------------------------------------------------------------------------------------------------------------");
  }
}



