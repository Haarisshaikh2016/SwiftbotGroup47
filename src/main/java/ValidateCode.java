
//IMPORT THE SWIFTBOT LIBRARY
import swiftbot.SwiftBotAPI;

public class ValidateCode {
	// Use the instance passed into the constructor
	private SwiftBotAPI api;

	// CORRECTED CONSTRUCTOR
	public ValidateCode(SwiftBotAPI api) {
		this.api = api;  // ✅ Save the passed-in instance
	}

	// THIS METHOD CHECKS TO SEE IF THE DATA COLLECTED BY THE QR CODE IS VALID
	// THIS METHOD CHECKS TO SEE IF THE DATA COLLECTED BY THE QR CODE IS VALID
	public boolean isValid(String rawInput, String history) {
		// IF THE RAW DATA IS EMPTY
		if (rawInput == null || rawInput.isEmpty()) {
			System.out.println("ERROR: QR CODE IS EMPTY OR INVALID.");
			displayRetryMessage();
			return false;
		}

		// CREATING AN ARRAY TO SEPARATE EACH COMMAND
		String[] commandList = rawInput.split(";");

		// ENSURE THERE ARE NO MORE THAN 10 COMMANDS
		if (commandList.length > 10) {
			System.out.println("ERROR: TOO MANY COMMANDS. MAX = 10.");
			displayRetryMessage();
			return false;
		}

		// CHECK TO SEE IF OTHER COMMANDS CONTAIN A RETRACE COMMAND (THEY CAN ONLY BE
		// ALONE)
		boolean hasRetrace = false;
		for (String command : commandList) {
			if (command.trim().startsWith("T,")) {
				hasRetrace = true;
			}
		}

		// CHECK USING OUR NEW BOOLEAN VARIABLE TO SEE IF THERE ARE MORE THAN 1 COMMANDS
		// IN A COMMANDLIST CONTAINING RETRACE
		// IF SO RETURN FALSE AND DISPLAY AN ERROR
		if (hasRetrace && commandList.length > 1) {
			System.out.println("ERROR: RETRACE COMMAND ('T') MUST BE ALONE. REMOVE OTHER COMMANDS.");
			// A METHOD THAT DISPLAYS THE RESCAN SEQUENCE INSTEAD OF WRITING IT OUT EACH
			// TIME
			displayRetryMessage();
			return false;
		}

		// VALIDATE EVERY COMMAND TO ENSURE IT CAN BE EXECUTED BY THE RETRACE COMMANDS
		int executedMovements = countMovements(history);
		for (String command : commandList) {
			if (!isValidCommand(command.trim(), executedMovements)) {
				System.out.println("ERROR: INVALID COMMAND DETECTED - " + command);
				displayRetryMessage();
				return false;
			}
		}

		return true; // IF EVERYTHING IS VALID
	}

	// METHOD THAT DISPLAYS THE RESCAN SEQUENCE FOR MORE EFFICIENT CODE
	private void displayRetryMessage() {
		System.out.println("");
		System.out.println("------------------------------------------------------------");
		System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
		System.out.println("------------------------------------------------------------");
	}

	// THIS METHOD WILL CHECK EACH COMMAND TO MAKE SURE THEY ARE VALID ACCORDING TO
	// REQUIREMENTS
	// IT WILL CHECK ONE AT A TIME DUE TO THE FOR LOOP ABOVE
	private boolean isValidCommand(String command, int executedMovements) {
		// SPLITS THE COMMAND INTO ITS SEPERATE PARTS
		String[] parts = command.split(",");

		// IF THERE ARE LESS THAN 1 PARTS TO THE COMMAND IT IS INVALID
		if (parts.length < 1)
			return false;

		// CREATES A NEW STRING CONSISTING OF THE FIRST PART (THE ACTION)
		String commandP1 = parts[0];

		// IF THE ACTION IS NOT ONE OF THESE IT IS INVALID
		if (!commandP1.matches("[FBRLTW]"))
			return false;

		// THIS CODE TESTS TO SEE IF THE ACTION IS "T"
		try {
			if (commandP1.equals("T")) {
				// IF IT IS IT MAKES SURE THE PROGRAM DOES NOT TRY TO RETRACE MORE TIMES THAN
				// THERE ARE RETRACABLE MOVES
				// IF THE PARTS OF THE RETRACE COMMAND ARE NOT TWO THEN IT IS INVALID
				if (parts.length != 2)
					return false;
				// ATTEMPTS TO CONVERT THE SECOND VALUE TO A NUMBER
				// THIS NUMBER IS THE STEPS TO RETRACE
				int commandP2 = Integer.parseInt(parts[1]);
				// RETURNS A BOOLEAN VALUE TO ENSURE THE STEPS ARE NOT HIGHER AMOUNT THAN THE
				// ALLOWED AMOUNT
				return commandP2 > 0 && commandP2 <= executedMovements;

				// IF THE COMMAND IS W
			} else if (commandP1.equals("W")) {
				// THE COMMAND SHOULD HAVE NO PARAMETERS AND ONLY ONE VALUE
				return parts.length == 1;
			} else {
				// OTHERWISE IT MUST BE A MOVEMENT VALUE
				// IF THERE ARENT THREE VALUE IT IS WRONG
				if (parts.length != 3)
					return false;
				// IF THERE ARE THREE VALUES IT TRIES TO CONVERT THE 2ND TWO INTO INTEGERS
				// (SPEED AND TIME)
				int commandP2 = Integer.parseInt(parts[1]);
				int commandP3 = Integer.parseInt(parts[2]);
				// IT WILL CHECK TO MAKE SURE THE SPEED AND TIME ARE NOT OVER OR UNDER THE
				// LIMITS
				return (commandP2 >= 1 && commandP2 <= 100) && (commandP3 >= 1 && commandP3 <= 6);
			}
			// IF THE VALUES CANNOT BE CONVERTED TO INTEGERS IT WILL THROW AN EXCEPTION AND
			// RETURN FALSE
		} catch (NumberFormatException e) {
			return false;
		}
	}

	// THIS METHOD WAS USED IN ORDER TO COUNT THE NUMBER OF MOVEMENT SPECIFIC
	// COMMANDS THAT ARE IN HISTORY
	// BASED ON THIS NUMBER IT WILL MAKE SURE THE RETRACE AMOUNT CANNOT BE EXCDEEDED
	private int countMovements(String history) {
		// CHECKS IF HISTORY IS EMPTY
		if (history.isEmpty())
			return 0;
		// CREATES A NEW ARRAY BASED ON THE COMMANDS IN HISTORY
		String[] previousCommands = history.split(";");
		int count = 0;

		// COUNTS EACH MOVEMENT COMMAND IN THE NEWLY CREATED ARRAY
		for (String command : previousCommands) {
			String action = command.split(",")[0];
			if (action.matches("[FBRL]")) {
				count++;
			}
		}

		// RETURNS THE NUMBER
		return count;
	}
}
