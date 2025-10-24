
//NECESSARY IMPORTS
import swiftbot.*;

public class ReTrace {

	// Use the instance passed into the constructor
	private SwiftBotAPI api;

	// CORRECTED CONSTRUCTOR
	public ReTrace(SwiftBotAPI api) {
		this.api = api;  // ✅ Save the passed-in instance
	}

	// THIS METHOD REPEATS THE STEPS IN HISTORY BACKWARDS (BUT NOT REVERSED) WHEN
	// "T" IS CALLED
	public void retrace(int stepsToRetrace, String history) {

		// CREATING AN INSTANCE OF THE MOVEMENT CLASS IN HERE
		Movement mover = new Movement(api);

		// SPLIT ALL OF HISTORY INTO AN ARRAY BY THE ";"
		String[] allCommands = history.split(";");
		// CALL THE REVERSE ARRAY METHOD TO REVERSE ALL COMMANDS SO IT IS EXECUTED
		// BACKWARDS
		reverseArray(allCommands);

		// GET ONLY THE MOVEMENT COMMANDS IN REVERSE ORDER (SO NOT "T" OR "W"
		// E.G. IF THE COMMANDS ARE ("F,50,3", "W", "B,40,2", "T,2")
		// REVERSE IT ("T,2", "B,40,2", "W", "F,50,3")
		// ONLY MOVEMENTS SO REMOVE "T" ("B,40,2", "F,50,3")
		String[] movementOnly = collectMovementCommands(allCommands);

		// ENSURE THE RETRACE LIST OF COMMANDS IS LESS THAN THE STEPS WE WANT TO RETRACE
		// IF THE STEPSTORETRACE ASKED IS TOO HIGH IT WILL TELL THE USER ABOUT THIS
		// MISTAKE
		if (stepsToRetrace > movementOnly.length) {

			System.out.println("Cannot retrace " + stepsToRetrace + " steps. Only " + movementOnly.length
					+ " movement commands found.");
			return;
		}

		// IF EVERYTHING GOES WELL IT WILL JUST MOVE ON TO THIS STRING
		System.out.println("------------------------------------------------------------");
		System.out.println("---------------------RETRACING " + stepsToRetrace + " STEPS!---------------------");
		System.out.println("------------------------------------------------------------");
		System.out.println("");

		// A FOR LOOP WITH AN ITERATION FOR EACH STEP WE ARE ASKED TO RETRACE OVER
		for (int i = 0; i < stepsToRetrace; i++) {
			// THIS VARIABLE WILL LOOK AT MOVEMENTONLY AND FIND THE COMMAND CORRESPONDING TO
			// THE VALUE OF i
			// IT WILL SAVE THAT COMMAND TO THE VARIABLE CMD
			String cmd = movementOnly[i];
			// CMD IS THEN SPLIT BY "," AND ADDED TO AN ARRAY CALLED PARTS
			String[] parts = cmd.split(",");
			// parts[0] = THE ACTION
			// parts[1] = THE SPEED
			// parts[2] = THE TIME
			try {
				// ASSIGNS ACTION TO THE FIRST PART OF THE COMMAND
				String action = parts[0];
				// IT CONVERTS SPEED AND TIME TO INTEGERS
				int speed = Integer.parseInt(parts[1]);
				int time = Integer.parseInt(parts[2]);

				// IN THIS SWITCH STATEMENT, DEPENDING ON THE ACTION IT WILL REPEAT THAT
				// MOVEMENT
				switch (action) {
				case "F":
					mover.moveForward(speed, time);
					break;
				case "B":
					mover.moveBackward(speed, time);
					break;
				case "R":
					mover.turnRight(speed, time);
					break;
				case "L":
					mover.turnLeft(speed, time);
					break;
				default:
					// THIS SHOULDNT HAPPEN BECAUSE WE HAVE collectMovementCommands AS A FILTER
					break;
				}
				// IF THE PARAMETERS CANNOT BE CONVERTED INTO INTEGERS
			} catch (NumberFormatException e) {
				System.out.println("ERROR: INVALID NUMBER FORMAT IN RETRACE HISTORY!");
				System.out.println("");
				System.out.println("------------------------------------------------------------");
				System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
				System.out.println("------------------------------------------------------------");
			}
		}
		System.out.println("------------------------------------------------------------");
		System.out.println("-----------------------DONE RETRACING-----------------------");
		System.out.println("------------------------------------------------------------");
		System.out.println("");
	}

	// REVERSES THE ARRAY
	private void reverseArray(String[] arr) {
		int left = 0;
		int right = arr.length - 1;
		while (left < right) {
			String temp = arr[left];
			arr[left] = arr[right];
			arr[right] = temp;
			left++;
			right--;
		}
	}

	// COLLECTS ONLY THE MOVEMENT COMMANDS FROM THE REVERSED ARRAY
	private String[] collectMovementCommands(String[] reversedAll) {
		// THE MAXIMUM POSSIBLE MOVEMENTS ARE = reversedAll.length
		String[] temp = new String[reversedAll.length];
		int idx = 0;

		for (String cmd : reversedAll) {
			String[] parts = cmd.split(",");
			if (parts.length == 3 && parts[0].matches("[FBRL]")) {
				// IF ITS A MOVEMENT IT GETS STORED INTO THE TEMP ARRAY AT THE NEXT INDEX UP
				// UNTIL THE STEPS ARE EXHAUSTED
				temp[idx++] = cmd;
			}
		}

		// COPY TEMP INTO A FINAL ARRAY TO RETURN
		String[] result = new String[idx];
		// THIS PREDEFINED METHOD IS USED TO COPY ARRAYS
		System.arraycopy(temp, 0, result, 0, idx);
		// RETURN THE FINAL ARRAY TO BE USED
		return result;
	}
}
