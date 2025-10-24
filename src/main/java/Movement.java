import swiftbot.*;

//CREATES AN INSTANCE OF THE SWIFTBOT API TO USE IN THIS CLASS
public class Movement {
	// Use the instance passed into the constructor
	private SwiftBotAPI api;

	// CORRECTED CONSTRUCTOR
	public Movement(SwiftBotAPI api) {
		this.api = api;  // ✅ Save the passed-in instance
	}

	// A METHOD TO CONTROL FORWARD MOVEMENTS
	public void moveForward(int speed, int duration) {
		// CALLS AN INSTANCE OF THE LED FUNCTIONS CLASS
		LEDfunctions Lights = new LEDfunctions(api);
		// ENSURES PARAMETERS ARE VALID
		if (isValidSpeed(speed) && isValidDuration(duration)) {
			// A STRING TO DISPLAY
			System.out.println("-> MOVING FORWARD AT SPEED " + speed + " FOR " + duration + "s");
			// FLASH THE GREEN LIGHTS FOR 1S
			Lights.GreenLights();
			// CALL THE API METHOD TO MOVE AT THE DETERMINED SPEED FOR THE DETERMINED TIME
			api.move(speed, speed, duration * 1000);
			// TURN THE LIGHTS OFF AND START FLASHING RED LIGHTS FOR 1 SECOND
			Lights.LightsOut();
			Lights.RedLights();
			// THIS STATEMENT KEEPS THE RED LIGHTS ON FOR 1 SECOND
			try {
				Thread.sleep(1000);
				// IF AN INTERRUPTION IS CAUGHT
			} catch (InterruptedException e) {
				// IT WILL SHOW WHERE THE ERROR IS FOR EASIER DEBUGGING
				e.printStackTrace();
			}
			// TURN THE LIGHTS OUT AFTER 1S
			Lights.LightsOut();

			// IF THE PARAMETERS ARE INVALID THEN PROMPT THE USER TO CHECK THE COMMAND
		} else {
			System.out.println("INVALID SPEED OR DURATION! TRY AGAIN!");
			System.out.println("");
			System.out.println("------------------------------------------------------------");
			System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
			System.out.println("------------------------------------------------------------");
		}
	}

	// A METHOD TO CONTROL BACKWARDS MOVEMENTS
	public void moveBackward(int speed, int duration) {
		// CALLS AN INSTANCE OF THE LED FUNCTIONS CLASS
		LEDfunctions Lights = new LEDfunctions(api);
		// ENSURES PARAMETERS ARE VALID
		if (isValidSpeed(speed) && isValidDuration(duration)) {
			// A STRING TO DISPLAY
			System.out.println("-> MOVING BACKWARD AT SPEED " + speed + " FOR " + duration + "s");
			// FLASH THE GREEN LIGHTS FOR 1S
			Lights.GreenLights();
			// CALL THE API METHOD TO MOVE AT THE DETERMINED SPEED FOR THE DETERMINED TIME
			api.move(-speed, -speed, duration * 1000);
			// TURN THE LIGHTS OFF AND START FLASHING RED LIGHTS FOR 1 SECOND
			Lights.LightsOut();
			Lights.RedLights();
			// THIS STATEMENT KEEPS THE RED LIGHTS ON FOR 1 SECOND
			try {

				Thread.sleep(1000);
			} catch (InterruptedException e) {
				// IT WILL SHOW WHERE THE ERROR IS FOR EASIER DEBUGGING
				e.printStackTrace();
			}
			// TURN THE LIGHTS OUT AFTER 1S
			Lights.LightsOut();
			// IF THE PARAMETERS ARE INVALID THEN PROMPT THE USER TO CHECK THE COMMAND
		} else {
			System.out.println("INVALID SPEED OR DURATION! TRY AGAIN!");
			System.out.println("");
			System.out.println("------------------------------------------------------------");
			System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
			System.out.println("------------------------------------------------------------");
		}
	}

	// A METHOD TO CONTROL TURNING RIGHT
	// THIS CONTAINS ALOT OF SIMILAR CODE SO I WILL ONLY EXPLAIN WHAT IS DIFFERENT
	// FROM THE TWO PREVIOUS METHODS
	public void turnRight(int speed, int duration) {
		LEDfunctions Lights = new LEDfunctions(api);
		if (isValidSpeed(speed) && isValidDuration(duration)) {
			// USES THE RIGHT INDICATOR FUNCTION TO MAKE ALL RIGHT LEDs YELLOW
			Lights.RightIndicator();
			// A STRING
			System.out.println("-> TURNING RIGHT...");
			System.out.println("");
			// PRE DETERMINED VALUES TO TURN RIGHT ORTHOGONALLY
			api.move(50, -50, 350);
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			// TURNS THE LIGHTS OFF
			// MOVES FORWARD
			Lights.LightsOut();
			System.out.println("-> MOVING FORWARD AT SPEED " + speed + " FOR " + duration + "s");
			Lights.GreenLights();
			api.move(speed, speed, duration * 1000);
			Lights.LightsOut();
			Lights.RedLights();
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			Lights.LightsOut();
		} else {
			System.out.println("INVALID SPEED OR DURATION! TRY AGAIN!");
			System.out.println("");
			System.out.println("------------------------------------------------------------");
			System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
			System.out.println("------------------------------------------------------------");
		}
	}

	// A METHOD TO CONTROL TURNING LEFT
	// THIS CONTAINS ALOT OF SIMILAR CODE SO I WILL ONLY EXPLAIN WHAT IS DIFFERENT
	// FROM THE TWO PREVIOUS METHODS
	public void turnLeft(int speed, int duration) {
		LEDfunctions Lights = new LEDfunctions(api);
		if (isValidSpeed(speed) && isValidDuration(duration)) {
			// USES THE RIGHT INDICATOR FUNCTION TO MAKE ALL RIGHT LEDs YELLOW
			Lights.LeftIndicator();
			System.out.println("-> TURNING LEFT...");
			System.out.println("");
			// PRE DETERMINED VALUES TO TURN LEFT ORTHOGONALLY
			api.move(-50, 50, 350);
			// PRE DETERMINED VALUES TO TURN RIGHT ORTHOGONALLY
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			// TURNS THE LIGHTS OFF
			// MOVES FORWARD
			Lights.LightsOut();
			Lights.GreenLights();
			System.out.println("-> MOVING FORWARD AT SPEED " + speed + " FOR " + duration + "s");
			api.move(speed, speed, duration * 1000);
			Lights.LightsOut();
			Lights.RedLights();
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			Lights.LightsOut();
		} else {
			System.out.println("INVALID SPEED OR DURATION! TRY AGAIN!");
			System.out.println("");
			System.out.println("------------------------------------------------------------");
			System.out.println("------SHOW THE QR CODE NOW AND PRESS 'B' TO TAKE IMAGE------");
			System.out.println("------------------------------------------------------------");
		}
	}

	// A STOP METHOD IF NEEDED
	public void stop() {
		System.out.println("STOPPING MOVEMENT...");
		api.stopMove();
	}

	// METHOD THAT DOUBLE CHECKS IF SPEED IS VALID
	private boolean isValidSpeed(int speed) {
		return speed >= 1 && speed <= 100;
	}

	// A METHOD THAT DOUBLE CHECKS IF SPPED IS VALID
	private boolean isValidDuration(int duration) {
		return duration >= 1 && duration <= 6;
	}
}
