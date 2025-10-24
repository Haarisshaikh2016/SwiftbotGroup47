
//ALL THE NECESSARY IMPORTS
import swiftbot.*;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicReference;
import java.awt.image.BufferedImage;

public class MainSequence {

//THIS IS THE MAIN METHOD, WHERE WE INITIATE THE MAIN SEQUENCE OF THE PROGRAM
	public static void mainNav() {

		// WE CREATE AN INSTANCE OF THE SWIFTBOT API SO WE ARE ABLE TO CALL THE ROBOTS
		// PREDEFINED FUNCTIONS
		SwiftBotAPI api = new SwiftBotAPI();
		// WE CREATE AN INSTANCE OF A SCANNER FOR ANY KEYBOARD USER INPUT THAT MAY BE
		// REQUIRED
		Scanner userInput = new Scanner(System.in);

		// WE NOW CREATE INSTANCES OF EVERY OTHER CLASS IN OUR PROJECT SO WE CAN USE
		// THAT CODE
		ValidateCode Validate = new ValidateCode(api);
		Movement movement = new Movement(api);
		LEDfunctions LED = new LEDfunctions(api);
		CrashPrevention CrashChecker = new CrashPrevention(api);
		ReTrace retrace = new ReTrace(api);
		WriteLog logger = new WriteLog(api);

		// HERE IVE IMPORTED AND USED ATOMIC REFERENCES, THIS IS USEFUL AS IT ALLOWS THE
		// CREATION OF "HISTORY"
		// THIS MEANS THAT THE HISTORY VARIABLE CAN BE SAFELY UPDATED WHEN REQUIRED TO
		// CHANGE
		// USING history.get OR history.set
		// IT ALSO PREVENTS OTHER PARTS OF THE PROGRAM TRYING TO CHANGE HISTORY AT THE
		// SAME TIME
		AtomicReference<String> history = new AtomicReference<>("");

		// THIS STORES ALL SCANNED QR CODE COMMANDS TO EXECUTE LATER
		// WE USE ATOMIC REFERENCE HERE TOO SO IT CANNOT BE ALTERED UNEXPECTEDLY
		// THIS STRING IS USED FOR SCANNING MULTIPLE QR CODES AND STACKING THEM
		AtomicReference<String> combinedCommands = new AtomicReference<>("");

		// ASCII BANNER
		System.out.println("");
		System.out.println("------------------------------------------------------------");
		System.out.println("#     #    #    #     # ###  #####     #    ####### #######");
		System.out.println("##    #   # #   #     #  #  #     #   # #      #    #       ");
		System.out.println("# #   #  #   #  #     #  #  #        #   #     #    #       ");
		System.out.println("#  #  # #     # #     #  #  #  #### #     #    #    #####   ");
		System.out.println("#   # # #######  #   #   #  #     # #######    #    #       ");
		System.out.println("#    ## #     #   # #    #  #     # #     #    #    #       ");
		System.out.println("#     # #     #    #    ###  #####  #     #    #    ####### ");
		System.out.println("------------------------------------------------------------");
		System.out.println("TIP: If at any point you need to exit, PRESS 'X'");
		System.out.println("------------------------------------------------------------");
		System.out.println("HOW TO PLAY:");
		System.out.println("Welcome to NAVIGATE, here you can use many different commands");
		System.out.println("to move the swiftbot around using QR codes");
		System.out.println("");
		System.out.println("to move forward backward left and right commands should be: ");
		System.out.println("F,50,6;B,50,6;L,50,6;R,50,6");
		System.out.println("REMEMBER: You can only have 10 commands per go!");
		System.out.println("the first number in one command is the speed, the second is the time");
		System.out.println("");
		System.out.println("you can also retrace steps using T, followed by the number of steps you want to retrace!");
		System.out.println("");
		System.out.println("in the end, to write a log of all the movements youve done, use W");
		System.out.println("");

		// CALLING THE FUNCTION WE CREATED
		ScanQRcode(api, userInput, history, Validate, movement, CrashChecker, retrace, logger, combinedCommands);

		// THIS WHILE LOOP KEEPS THE PROGRAM ALIVE INDEFINITELY
		while (true) {
			try {
				// IT CREATES A 1 SECOND DELAY TO AVOID USING 100% OF THE CPU
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				// IF THIS LOOP IS INTERRUPTED:
				System.out.println("PROGRAM INTERUPTED");
				break;
			}
		}
	}

	// THIS METHOD PROMPTS THE USER TO SHOW A QR CODE TO THE SWIFTBOT AFTER PRESSING
	// THE B BUTTON
	// AFTER THIS IT WILL DETECT A QR CODE AND PROCESS IT
	private static void ScanQRcode(SwiftBotAPI api, Scanner userInput, AtomicReference<String> history,
			ValidateCode validate, Movement movement, CrashPrevention crashChecker, ReTrace retrace, WriteLog logger,
			AtomicReference<String> combinedCommands) {
		// THIS STRING WILL ALWAYS BE DISPLAYED AT THE START WHEN THIS METHOD IS CALLED
		System.out.println("------------------------------------------------------------");
		System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
		System.out.println("------------------------------------------------------------");
		System.out.println("");

		// BUTTON X WILL ALWAYS BE USED TO TERMINATE THE PROGRAM
		api.disableButton(Button.X);
		api.enableButton(Button.X, () -> {
			System.out.println("USER INPUT: X");
			System.out.println("------------------------------------------------------------");
			System.out.println("EXITING PROGRAM...");

			// THIS CODE PREVENTS ERRORS AND EXCEPTIONS FROM APPEARING.
			// IT INTERRUPTS THE CURRENT THREAD SO THAT THE PRESSING OF BUTTON X DOESNT DO
			// SO WHICH WILL DISPLAY ERRORS
			Thread.currentThread().interrupt();

			// A SLIGHT PAUSE
			try {
				Thread.sleep(100);
				// IGNORES ANT INTERUPTION
			} catch (InterruptedException ignored) {
			}

			// FINALLY CLOSE THE PROGRAM
			System.exit(0);
		});

		// DISABLE BUTTON B (SCAN)
		api.disableButton(Button.B);
		// ENABLE BUTTON B
		api.enableButton(Button.B, () -> {
			System.out.println("USER INPUT: B");

			// CREATE AN IMAGE BASED ON WHAT THE CAMERA PICKS UP
			BufferedImage qrImage = api.getQRImage();
			// ATTEMPT TO DECODE THE QR CODE INTO A STRING
			String rawInput = api.decodeQRImage(qrImage);

			// IF THE IMAGE CANNOT BE DECODED CORRECTLY OR DOESNT CONTAIN A QR CODE
			// PROMPT THE USER TO TRY AGAIN
			if (rawInput == null || rawInput.isEmpty()) {
				System.out.println("QR CODE NOT RECOGNISED! CHECK AND TRY AGAIN");
				System.out.println("------------------------------------------------------------");
				System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
				System.out.println("------------------------------------------------------------");
				System.out.println("");
				return;
			}

			// APPEND SCANNED QR COMMAND TO COMBINED COMMANDS
			// THIS ADDS THE COMMANDS TO A GREATER LIST OF COMMANDS SO THAT MULTIPLE CODES
			// CAN BE SCANNED
			if (combinedCommands.get().isEmpty()) {
				combinedCommands.set(rawInput);
			} else {
				combinedCommands.set(combinedCommands.get() + ";" + rawInput);
			}

			// PROMPT USER TO SCAN ANOTHER QR CODE OR EXECUTE COMMANDS
			System.out.println("QR CODE SUCCESSFULLY SCANNED!");
			System.out.println("------------------------------------------------------------");
			System.out.println("----PRESS 'B' TO SCAN ANOTHER QR CODE OR 'A' TO CONTINUE----");
			System.out.println("------------------------------------------------------------");
			System.out.println("");

			// IF BUTTON B IS PRESSED THEN
			api.disableButton(Button.B);
			api.enableButton(Button.B, () -> {
				System.out.println("USER INPUT: B");
				// SCAN THE QR CODES AGAIN
				ScanQRcode(api, userInput, history, validate, movement, crashChecker, retrace, logger,
						combinedCommands);

			});

			// IF BUTTON A IS PRESSED IT WILL ATTEMPT TO EXECUTE THE COMMANDS IN THE
			// COMMANDLIST
			api.disableButton(Button.A);
			api.enableButton(Button.A, () -> {
				System.out.println("USER INPUT: A");

				System.out.println("------------------------------------------------------------");
				System.out.println("COMMANDS: " + combinedCommands.get());
				System.out.println("------------------------------------------------------------");
				history.set(ProcessCommands(combinedCommands.get(), validate, movement, crashChecker, retrace, logger,
						history.get(), api));
				combinedCommands.set(""); // CLEAR AFTER EXECUTION
			});
		});
	}

	// THE PURPOSE OF THIS METHOD IS TO PROCESS THE COMMANDS AND EXECUTE THEM
	private static String ProcessCommands(String rawInput, ValidateCode validate, Movement movement,
			CrashPrevention crashChecker, ReTrace retrace, WriteLog logger, String history, SwiftBotAPI api) {

		LEDfunctions LED = new LEDfunctions(api);

		// CHECK IF COMMANDS ARE VALID
		if (!validate.isValid(rawInput, history)) {
			System.out.println("");
			System.out.println("------------------------------------------------------------");
			System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
			System.out.println("------------------------------------------------------------");

			return history;
		}

		// ADD TO HISTORY IF VALID
		history = history.isEmpty() ? rawInput : history + ";" + rawInput;

		// SPLIT COMMANDS BY ;
		String[] commandList = rawInput.split(";");

		// EXECUTE COMMANDS
		for (String command : commandList) {
			String[] indiCommands = command.split(",");

			// IF THEY MATCH THE MOVEMENT COMMANDS
			if (indiCommands[0].matches("[FBRL]")) {
				int speed = Integer.parseInt(indiCommands[1]);
				int time = Integer.parseInt(indiCommands[2]);

				// CHECK THE PROXIMITY
				crashChecker.checkDistance();

				System.out.println("");

				// SWITCH STATEMENT TO CYCLE THROUGH COMMANDS
				switch (indiCommands[0]) {
				case "F":
					movement.moveForward(speed, time);
					break;
				case "B":
					movement.moveBackward(speed, time);
					break;
				case "R":
					movement.turnRight(speed, time);
					break;
				case "L":
					movement.turnLeft(speed, time);
					break;
				}
			}
			// RETRACING STEPS
			else if (indiCommands[0].equals("T")) {
				// LENGTH OF COMMAND MUST BE 2
				if (indiCommands.length == 2) {
					try {
						// TRY CONVERTING THE STRING NUMBER TO AN INT
						int steps = Integer.parseInt(indiCommands[1]);
						retrace.retrace(steps, history);
						// IF IT CANNOT BE CONVERTED
					} catch (NumberFormatException e) {
						// ERROR MESSAGE
						System.out.println("ERROR: INVALID STEP COUNT");
						System.out.println("");
						System.out.println("------------------------------------------------------------");
						System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
						System.out.println("------------------------------------------------------------");
					}
				} else {

					System.out.println("ERROR: TRY AGAIN!");
					System.out.println("");
					System.out.println("------------------------------------------------------------");
					System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
					System.out.println("------------------------------------------------------------");
				}
			}
			// WRITE LOG COMMAND
			else if (indiCommands[0].equals("W")) {
				// HISTORY MUST NOT BE EMPTY AND COMMAND MUST ONLY BE W
				if (history.isEmpty()) {
					System.out.println("ERROR: HISTORY IS EMPTY, SCAN COMMANDS FIRST!");
					System.out.println("");
					System.out.println("------------------------------------------------------------");
					System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
					System.out.println("------------------------------------------------------------");
				} else {
					System.out.println("LOG FILE SAVED");
					logger.writeLog(history);
				}
			}
		}
		// TERMINATION SEQUENCE COMMAND
		System.out.println("");
		System.out.println("------------------------------------------------------------");
		System.out.println("----------------------ARRIVED AT STOP!----------------------");
		System.out.println("----------- --PRESS B TO CONTINUE OR X TO EXIT”--------------");
		System.out.println("------------------------------------------------------------");

		// HISTORY RETURNED AT THE END FOR LATER USE
		return history;
	}
}
