
//ALL NECESSARY IMPORTS
import swiftbot.SwiftBotAPI;
import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class WriteLog {

	// Use the instance passed into the constructor
	private SwiftBotAPI api;

	// CORRECTED CONSTRUCTOR
	public WriteLog(SwiftBotAPI api) {
		this.api = api;  // ✅ Save the passed-in instance
	}

	// THIS METHOD ACTUALLY CREATES THE LOG FILE USING OUR HISTORY ATOMIC STRING
	public void writeLog(String history) {

		// TURN HISTORY INTO AN ARRAY SO WE CAN ANALYSE IT
		String[] historyArr = history.split(";");

		// INITIALISE
		int totalDuration = 0;
		String logTime = "TIME OF LOG CREATION: ";
		String logCommands = "COMMANDS EXECUTED: ";

		// GET THE CURRENT TIME AND FORMAT IT TO HH:MM:SS
		LocalTime now = LocalTime.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
		String formattedTime = now.format(formatter);

		// ADD IT TO THE LOG TIME VARIABLE
		logTime += formattedTime;

		// START CHECKING EACH COMMAND IN HISTORY AND SPLIT THEM INTO PARTS
		for (String command : historyArr) {
			String[] parts = command.split(",");

			// FOR ALL MOVEMENTS EXTRACT THE DURATION SO WE CAN CALCULATE THE DURATION
			if (parts.length == 3 && parts[0].matches("[FBRL]")) {
				try {
					// GET THE MOVE DURATION
					int duration = Integer.parseInt(parts[2]);
					// ADD THE MOVE DURATION TO THE TOTAL
					totalDuration += duration;
					// ADD THE MOVEMENT PART TO THE LOG OF COMMANDS
					logCommands += parts[0] + "," + parts[1] + "," + parts [2] + ";";
					// AN EXCEPTION FOR PARSING
				} catch (NumberFormatException e) {
					System.out.println("ERROR: INVALID DURATION IN COMMAND: " + command);
					System.out.println("");
					System.out.println("------------------------------------------------------------");
					System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
					System.out.println("------------------------------------------------------------");
					return;
				}
				// IF IT IS A RETRACE AND NOT A STANDARD MOVEMENT
			} else if (parts.length == 2 && parts[0].equals("T")) {
				// TRY TO PARSE THE STEPS COUNT INTO A INTEGER
				try {
					int retraceSteps = Integer.parseInt(parts[1]);
					// DOUBLE THE RETRACE AMOUNT TO ACCOUNT FOR RETRACING ALL PREVIOUS STEPS
					// WARNING: THIS IS NOT CORRECT BUT I HAVE FOUND NO WORKAROUND
					totalDuration *= 2;
					// ADD T TO THE LIST OF COMMANDS
					logCommands += "T(" + retraceSteps + ") ";
				} catch (NumberFormatException e) {
					System.out.println("ERROR: INVALID RETRACE STEPS: " + command);
					System.out.println("");
					System.out.println("------------------------------------------------------------");
					System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
					System.out.println("------------------------------------------------------------");
					return;
				}
				// IF IT IS W, THIS SHOULD BE EASY TO JUST ADD
			} else if (parts.length == 1 && parts[0].equals("W")) {
				logCommands += "W ";
			} else {
				System.out.println("ERROR: UNRECOGNISED COMMAND: " + command);
				System.out.println("");
				System.out.println("------------------------------------------------------------");
				System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
				System.out.println("------------------------------------------------------------");
				return;
			}
		}

		// THIS THEN GETS ADDED TOGETHER AND SAVED TO A FILE USING THE NEXT METHOD
		String logDuration = "TOTAL DURATION: " + totalDuration + "s";
		saveLogToFile(logTime, logDuration, logCommands);
	}

	// THIS METHOD WILL SAVE THE LOG TO A FILE
	private void saveLogToFile(String logTime, String logDuration, String logCommands) {

		// IT WILL TRY TO SAVE THE FILE BY CREATING A NEW FILE
		try {
			// CREATES A LOG DIRECTORY IF ONE DOESNT EXIST
			File logDir = new File("logs");
			if (!logDir.exists())
				logDir.mkdir();

			// CREATES A NEW UNIQUE LOG FILE FOR THE STATS TO BE SAVED IN
			String filePath = "logs/swiftbot_log_" + System.currentTimeMillis() + ".txt";
			// PREPARES TO WRITE INTO THE NEW FILE
			FileWriter writer = new FileWriter(filePath);

			// THE CONTENTS OF THE FILE
			writer.write(logTime + "\n");
			writer.write(logDuration + "\n");
			writer.write(logCommands + "\n");
			writer.close();

			// ONLY DISPLAY THE FILE PATH
			System.out.println("------------------------------------------------------------");
			System.out.println("THIS IS THE FILE PATH TO THE LOG: " + filePath);
			System.out.println("------------------------------------------------------------");

			// THE EXCEPTION IF IT CANNOT BE CREATED
		} catch (IOException e) {
			System.out.println("ERROR: COULD NOT SAVE THE LOG FILE.");
			System.out.println("------------------------------------------------------------");
		}
	}
}
