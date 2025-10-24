// NECESSARY IMPORTS
import swiftbot.*;
import swiftbot.Underlight;

public class LEDfunctions {
	// Use the instance passed into the constructor
	private SwiftBotAPI api;

	// CORRECTED CONSTRUCTOR
	public LEDfunctions(SwiftBotAPI api) {
		this.api = api;  // ✅ Save the passed-in instance
	}

	// Fill all underlights green
	public void GreenLights() {
		int[] green = { 0, 255, 0 };
		api.fillUnderlights(green);
	}

	// Fill all underlights red
	public void RedLights() {
		int[] red = { 255, 0, 0 };
		api.fillUnderlights(red);
	}

	// Right indicator LEDs yellow
	public void RightIndicator() {
		int[] yellow = { 255, 255, 0 };
		api.setUnderlight(Underlight.FRONT_RIGHT, yellow);
		api.setUnderlight(Underlight.MIDDLE_RIGHT, yellow);
		api.setUnderlight(Underlight.BACK_RIGHT, yellow);
	}

	// Left indicator LEDs yellow
	public void LeftIndicator() {
		int[] yellow = { 255, 255, 0 };
		api.setUnderlight(Underlight.FRONT_LEFT, yellow);
		api.setUnderlight(Underlight.MIDDLE_LEFT, yellow);
		api.setUnderlight(Underlight.BACK_LEFT, yellow);
	}

	// Turn all lights off
	public void LightsOut() {
		api.disableUnderlights();
	}
}

