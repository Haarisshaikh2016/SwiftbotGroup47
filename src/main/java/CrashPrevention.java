
//NECESSARY IMPORTS
import swiftbot.*;
import swiftbot.Button;

public class CrashPrevention {
	// CREATING AN INSTANCE OF THE API
	private SwiftBotAPI api;

	// USING VOLATILE MEANS THAT AS SOON AS THIS VARIABLE IS UPDATED THE ENTIRE
	// PROGRAM
	// WILL KNOW THAT IT HAS BEEN UPDATED
	// USING A NORMAL BOOLEAN, IT MAY NOT BE ABLE TO COMMUNICATE PROPERLY WITH SOME
	// METHODS IN THIS CLASS
	// THIS ALSO INITIALISES THESE VALUES WHENEVER THIS CLASS IS CALLED UPON
	// WITHOUT USING VOLATILE SOME BUGS MAY APPEAR LIKE SOME PARTS OF THE PROGRAM
	// MAY NOT BE CORRECTLY ABLE TO CHECK IF A HAS BEEN PRESSED

	// WAITING FOR A SHOWS IF WE ARE WAITING FOR A TO BE PRESSES
	// LIKE IF THE BOT IS TOO CLOSE TO AN OBJECT
	private volatile boolean waitingForA = false;
	// THIS ONE WILL BECOME TRUE WHEN A IS ACTUALLY PRESSED
	private volatile boolean AisPressed = false;

	// A CONSTRUCTOR THAT ALLOWS OTHER METHODS IN THIS PROGRAM TO USE THE API
	public CrashPrevention(SwiftBotAPI api) {
		this.api = api;

		// JUST TO INITIALISE THE BUTTON WE WILL DISBABLE AND THEN RE ENABLE A
		api.disableButton(Button.A);
		// IF A IS PRESSED IT WILL CHECK IF WAITINGFORA IS TRUE, THE VALUE OF THIS
		// BECOMES TRUE IN THE METHODS BELOW
		// IT WILL THEN MAKE USERPRESSEDA TRUE
		api.enableButton(Button.A, () -> {
			System.out.println("USER INPUT: A");

			// IT WILL ONLY BE ABLE TO MAKE AisPressed TRUE IF WE ARE ACTUALLY WAITING FOR
			// THE USER TO PRESS A
			if (waitingForA) {
				AisPressed = true;
			}
		});
	}

	// THIS METHOD CHECKS TO SEE IF THE SWIFTBOT IS WITHIN 7.5CM OF THE CLOSEST
	// OBJECT
	// IF IT IS IT PAUSES THE MOVEMENT UNTIL IT IS MANUALLY CORRECTED
	public void checkDistance() {
		// INITIALISE DISTANCE VARIABLE
		double distance = 0.0;

		// THIS WILL TRY TO ASSIGN THE DISTANCE DETECTED FROM THE ULTRASOUND TO THE
		// DISTANCE VARIABLE
		// USING AN EXCEPTION HANDLING STEP HERE WE ARE PREPARED IF THE ULTRASOUND
		// CRASHES OR FAILS TO RETURN A VALUE
		try {
			distance = api.useUltrasound();
		} catch (Exception e) {
			e.printStackTrace();
		}

		// IF THE SWIFTBOT IS TOO CLOSE
		if (distance < 7.5) {
			System.out.println("------------------------------------------------------------");
			System.out.println("--SWIFTBOT ABOUT TO CRASH! MOVE IT BACK! PRESS A WHEN DONE--");
			System.out.println("------------------------------------------------------------");
			System.out.println("");

			// WE ARE NOW WAITING FOR THE USER TO PRESS A SO THE IF STATEMENT ABOVE IS NOW
			// IN ACTION
			waitingForA = true;
			AisPressed = false;

			// THIS IS AN INDEFINITE LOOP THAT WAIT UP TO FOREVER FOR THE USER TO PRESS A
			while (true) {
				if (AisPressed) {
					// IF THE USER PRESSES A, CHECK THE DISTANCE AGAIN USING THE ULTRASOUND
					// RESET THIS VARIABLE BELOW FOR THE NEXT TIME ITS NEEDED
					AisPressed = false;
					// SAVE THE DISTANCE TO A NEW VARIABLE
					double newDist = 0.0;
					// USING THE ULTRASOUND
					try {
						newDist = api.useUltrasound();
					} catch (Exception e) {
						e.printStackTrace();
					}

					// CHECKING THE NEW VARIABLE
					if (newDist < 7.5) {
						// IF ITS STILL TOO CLOSE IT WILL STAY IN THE LOOP
						System.out.println("------------------------------------------------------------");
						System.out.println("--SWIFTBOT ABOUT TO CRASH! MOVE IT BACK! PRESS A WHEN DONE--");
						System.out.println("------------------------------------------------------------");
						System.out.println("");
					} else {
						// IF IT IS A SAFE DISTANCE NOW
						System.out.println("------------------------------------------------------------");
						System.out.println("-----------------------SAFE DISTANCE------------------------");
						System.out.println("------------------------------------------------------------");
						System.out.println("");
						// WE ARE NO LONGER GOING TO WAIT FOR A TO BE PRESSED AS WE CAN RESUME THE
						// PROGRAM
						waitingForA = false;
						break;
					}
				}

				// ADD A SLIGHT BREAK IN THE PROGRAM JUST SO THE CPU DOESNT WORK AT MAX SPEED
				try {
					Thread.sleep(200);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}
	}
}
