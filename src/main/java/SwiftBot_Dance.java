import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;

import swiftbot.SwiftBotAPI;
import swiftbot.Underlight;
public class SwiftBot_Dance {
	
	private static SwiftBotAPI api;
	private static String[] validHex;
	private static String[] invalidHex;
	private static ArrayList<String> historicHexValues = new ArrayList<String>();
	
	public static void mainDance() 
	{
		
		// Create an object instance of the SwiftBotAPI, so that we can send commands to the robot
		api = new SwiftBotAPI();
		
		boolean doWeWantToExit = false;
		//boolean isHexValid = false;
		String scannedText = "";

		while (!doWeWantToExit) {
			
			// call method to ask user to scan a QR code
			scannedText = requestQRCodeScan();
			
			if (scannedText == null || scannedText.isEmpty()) {
				System.out.print("Could not detect a QR code");
			}
			
			boolean isAtLeastOneHexValid = validateAndExtractHexFromScannedText(scannedText);
			
			if (!isAtLeastOneHexValid) {
				System.out.println("The scanned QR code has no valid Hex values,");
				System.out.println("Do you want to try again? Y to try again, X to exit");
				
				SwiftBotActions sbActions  = new SwiftBotActions(api);
				String swiftBotButtonPressed = sbActions.getButton();
				
				//Scanner reader = new Scanner(System.in); // Reading from System.in
				//String userKeyInput = reader.next();
				
				//System.out.println("Button pressed was" + swiftBotButtonPressed);

				if (swiftBotButtonPressed.equalsIgnoreCase("Y")) {
					//reader.close();
					continue;  // don't do anything else and jump around to the start of the while loop again
				} else {
					doWeWantToExit = true;
				}
				//reader.close();
			} else {
				// a valid hex was detected, lets set the flag to true to exit the while loop
				//doWeWantToExit = true;
				
				// add the valid hex into our history array list for use later when logging
				for (int i=0; i<validHex.length; i++) {
					historicHexValues.add(validHex[i]);
				}
				// also sort it each time (by turning each string into base 16 and doing a compareInt sort)
				Collections.sort(historicHexValues, Comparator.comparingInt(h -> Integer.parseInt(h, 16)));
				
				start();
				
			}
		}
		
		saveToFile();
		
	}
	
	private static String requestQRCodeScan() {
		
		// Prompt user to scan QR Code
		//Scanner reader = new Scanner(System.in); // Reading from System.in
		String scannedText = "";
		
		SwiftBotActions sbActions = new SwiftBotActions(api);
		
		System.out.println("Please scan QR code, press Y button on SwiftBot when ready, or X to exit\n");

		// reads user input and performs corresponding action
		//String userKeyInput = reader.next();
		
		String swiftBotButtonPressed = sbActions.getButton();

		if (swiftBotButtonPressed.equalsIgnoreCase("Y")) {
			System.out.println("start scanning");
			// Scan the QR code
			scannedText = sbActions.scanQRcode();
		} else if (swiftBotButtonPressed.equalsIgnoreCase("X")) {
			System.out.println("You have chosen to exit by pressing X, goodbye!");
			System.exit(0);
			//reader.close();
		} else {
			
			//reader.close();
		}
		
		return scannedText;
		
	}
	
	// Returns true if at least one hex value is found in the string, otherwise false
	private static boolean validateAndExtractHexFromScannedText(String hexString) {
		
		boolean atLeastOneValidHexFound = false;
		ArrayList<String> validHexes = new ArrayList<String>();
		ArrayList<String> invalidHexes = new ArrayList<String>();
		
		// split the string by semi colon into an array
		String[] splitIndividualValues = hexString.split(":");
		
		int length = splitIndividualValues.length;

		// limit the list of read values to the first 5
		
		if (length > 5) {
			length = 5;
		}
		
		for (int i = 0; i<length; i++) {
			
			// lets look at a value from the split array
			String aValue = splitIndividualValues[i];
			
			// is is a valid hex of only 2 characters length?
			boolean isValid = isValidHex(aValue);
			
			if (isValid) {
				validHexes.add(aValue);
				atLeastOneValidHexFound = true;
			} else {
				invalidHexes.add(aValue);
			}
		}
		
		// convert the arraylists into arrays and save them to class variables outside this method
		// so we can access them later
		validHex = validHexes.toArray(new String[0]);
		invalidHex = invalidHexes.toArray(new String[0]);
		
		return atLeastOneValidHexFound;
	}
	
	private static boolean isValidHex(String input) {
		
		// assume it's true to start with
		boolean isValid = true;
		
		// check if the string passed in is less than 1 or greater than 2 then we reject this and return false
		if(input.length() < 1 || input.length()>2) {
			return false;
		}
		
		System.out.println("checking if a individual value is valid hex: " + input) ;
		// now we know the string is either 1 or 2 characters long
		// check each character
		
		for (int i = 0; i < input.length(); i++) {
		
		    char c = input.charAt(i);
		    
		    // is each character a valid hex character?
		    if ((c >='0' && c <='9') || (c >= 'A' && c <= 'F') || (c >= 'a' && c <= 'f')) {
		    	System.out.print(c);
		    	isValid = true;
		    } else {
		    	System.out.println("not a valid hex");
		    	return false;
		    }
		}
		System.out.println() ;

		return isValid;
		
	}
		//imagine the string is jhgjhgsd mkjhsd , or XXXXX.78645786.89734
		//AA:BB:CC is valid
		// FF:a1:XX:2C - only last element will be not valid therefore ignre that one
		// check each element and validate it is a hex value, if it is good add to a new array, 
		// if any value is not a hex, ignore 
		// iterate through each element and check that it is a valid hex value, if so add it to another array of valid hexs that
		// be be returned at the end out of this method.
		// if an element is not valid, ignore it and do no add to our new validHexes array
	private static void start() {
		
		Conversions conv =  new Conversions();
		// convert hex to decimal
		int[] arrDec = conv.convertHexToDecimal(validHex);
		//convert decimals to octals
		int[] arrOctals = conv.convertDecimalToOctal(arrDec);
		// convert hex decimal to binary
		String[] arrBinarys = conv.convertDecimalToBinary(arrDec);
		
		int[] arrSpeeds = conv.speedRoutine(arrOctals);
		
		int[][] arrColours = conv.colourRoutine(arrDec);
		
        // Print the formatted output
        for (int i = 0; i < validHex.length; i++) {
        	System.out.println("Hex:" + validHex[i] + " , Octal:" + arrOctals[i] + ", Decimal:" + arrDec[i] + 
        			           ", Binary:" + arrBinarys[i] + ", Speed:" + arrSpeeds[i] + 
        			           ", LED Colour (Red:" + arrColours[i][0] + ", Green:" + arrColours[i][1] + ", Blue: " + arrColours[i][2] + ")");
        }
        
        // if we have any invalid values - print those to the screen
        if (invalidHex.length > 0) {
        	System.out.println("These values scanned were not valid hex values:");
        	for (int i = 0; i < invalidHex.length; i++) {
        		System.out.println(invalidHex[i]);
        	}
        }
        
		iLikeToMoveItMoveIt(api, arrBinarys, arrSpeeds, validHex, arrColours);	
	}
	
	//This is a private method that passes the String arrays as listed below,
	private static void iLikeToMoveItMoveIt(SwiftBotAPI api, String[] arrBinarys, int[] arrSpeeds, String[] hexArr, int[][] arrColours){
			
		// loop each array element of the speed to perform the required actions
		// we can use any of the arrays for the length as they are all expected to be the same size at this point
		for (int i=0; i<hexArr.length;i++) {
			
			//calculate the time in milliseconds from the hex element
			int timeMs = calculateTimeInMilliseconds(hexArr[i]);
			
			//the wheel speeds are both being set to the same value so that the robot moves forward 
			int forwardMovementLeftWheelSpeed = arrSpeeds[i];
			int forwardMovementRightWheelSpeed = arrSpeeds[i];
			int spinMovementLeftWheelSpeed = arrSpeeds[i];
			int spinMovementRightWheelSpeed = -arrSpeeds[i];
			
			// send the command to set the colour 
			setColours(api, arrColours[i]);
			//this API is used to control the SwiftBot wheels and they are set to the parameters above			
			
			//obtain a binary element from the binaries array
			String binary = arrBinarys[i];
			
			// loop in reverse order to extract the binary bits from the binary string
			// so that we can determine if we should spin or forward
			System.out.print("binary" + i + ": ");
			for(int j=binary.length()-1; j >= 0; j--) {
				
				int startIndex = j;
				int endIndex = startIndex+1;
				String binaryDigit = binary.substring(startIndex, endIndex);
				System.out.print(binaryDigit);
				
				if(binaryDigit.equals("1")) {
					//move forward
					api.move(forwardMovementLeftWheelSpeed, forwardMovementRightWheelSpeed, timeMs);
				} else {
					//spin
					api.move(spinMovementLeftWheelSpeed, spinMovementRightWheelSpeed, timeMs);
				}
			}
			
			// Dance is finished - set all led lights to 0
			setColours(api, new int[]{0, 0, 0});
			System.out.println("");
		}
		
	}
	
	private static int calculateTimeInMilliseconds(String hexValue) {
		
		int speed = 0;
		if (hexValue.length() == 1) 
			speed = 1000;
		else
			speed = 500;
		
		return speed;
	}
	
	
	private static void setColours(SwiftBotAPI api, int[] arrColours) {
		api.setUnderlight(Underlight.BACK_LEFT, arrColours);
		api.setUnderlight(Underlight.BACK_RIGHT, arrColours);
		api.setUnderlight(Underlight.FRONT_LEFT, arrColours);
		api.setUnderlight(Underlight.FRONT_RIGHT, arrColours);
		api.setUnderlight(Underlight.MIDDLE_LEFT, arrColours);
		api.setUnderlight(Underlight.MIDDLE_RIGHT, arrColours);
		
	}
	
	private static void saveToFile() {
		
        // Get the current date and time
        LocalDateTime now = LocalDateTime.now();

        // Format it as yyyyMMdd_HHmmss
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

        // convert the arraylist elements into a string (using the default toString() of each element)
        String content = historicHexValues.toString();
        
        // Create the filename
        String filename = "AyeshaRobot_" + now.format(formatter) + ".txt";
        
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(content);
            System.out.println("File saved successfully as: " + filename);
        } catch (IOException e) {
            System.out.println("An error occurred while saving the file.");
            e.printStackTrace();
        }
		
	}

}
// sort hex values and add to history string variable
//the  program  should  sort  all  the  hexadecimals  that  the  user  has  entered  so  far  in  ascending order, 
//write the sorted numbers to a text file, and display the file path the log file is saved, before terminating 

// prompt user for another scan of QR code - repeat all of above if Yes
// of no - save history string to a log file and show the path to user	

