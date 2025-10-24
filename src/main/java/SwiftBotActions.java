import java.awt.image.BufferedImage;

import swiftbot.Button;
import swiftbot.SwiftBotAPI;

public class SwiftBotActions {

	private SwiftBotAPI api;
	private boolean yPressed = false; 
	private boolean xPressed = false; 
	
	public SwiftBotActions(SwiftBotAPI api) {
		this.api = api;
	}
	
	/**
	 * This method scans a QR code and returns a string if it was valid
	 * @return A string containing the decoded QR code
	 */
	public String scanQRcode() {

		
		String decodedText = null;
		
		try
		{
			BufferedImage myQRimg = api.getQRImage();
			decodedText = api.decodeQRImage(myQRimg);
			if(!decodedText.isEmpty())
			{
				System.out.println("QR Decoded Text: " + decodedText);
			}
			else
			{
				System.out.println("QR Code was not detected");
			}
		}
		catch(IllegalArgumentException e)
		{
			System.out.println("scanQRcode exception raised");
			e.printStackTrace();
		}
		
		return decodedText;
		
	}	
	
    public String getButton() {

        // Reset flags
        yPressed = false; 
        xPressed = false;
        boolean aButtonPressed = false;
        api.disableAllButtons();

        // Enable button Y and set yPressed to true when pressed
        api.enableButton(Button.Y, () -> {
            yPressed = true;
        });
        
        api.enableButton(Button.X, () -> {
            xPressed = true;
        });

        while (!aButtonPressed) {
        	
            if (yPressed) {
                System.out.println("+++ Y Pressed +++");
                aButtonPressed = true;
            	api.disableAllButtons(); // Disable buttons after the loop
            }
            
            if (xPressed) {
                System.out.println("+++ X Pressed +++");
                aButtonPressed = true;
            	api.disableAllButtons(); // Disable buttons after the loop
            }
            
            try {
                Thread.sleep(500); // Sleep for 500ms
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        if (yPressed) {
        	return "Y";
        } else if (xPressed) {
        	return "X";
        }
     
        System.out.println("+++ unrecognised button pressed +++");
        return "";  // did not detect a Y or X button press
    }
	
}
