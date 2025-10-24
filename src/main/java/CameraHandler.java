//This java file is for creating pixel matrix for any picture taken, it will take a picture, turn it into 3 matrixes and then calculates average intensity  
import swiftbot.SwiftBotAPI;
import java.awt.image.BufferedImage;

public class CameraHandler {
    private SwiftBotAPI swiftBot; // create private attribute called swiftbotapi, encapsulating it from other classes and only be access through methods

    public CameraHandler(SwiftBotAPI swiftBot) {
        this.swiftBot = swiftBot; // declare and initializd the privatr attribute
    }

    
    public double[] calculateIntensities(BufferedImage image) {
        int width = image.getWidth();//declare width of the image
        int height = image.getHeight();//declare length of the image

        //Initialize arrays to store light intensities
        double[] intensities = new double[3];
        int leftSum = 0, centerSum = 0, rightSum = 0; // declare arrays for each column light intensity total

        // Calculate average intensity for each column
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) { // nested loop to access all pixel of an image and calculate its rbg intensity
                int rgb = image.getRGB(x, y);
                int red = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue = rgb & 0xFF;
                int intensity = (red + green + blue) / 3; // Average intensity

                if (x < width / 3) {
                    leftSum += intensity; // Left column
                } else if (x < 2 * width / 3) {
                    centerSum += intensity; // Center column
                } else {
                    rightSum += intensity; // Right column
                }
            }
        }

        // Calculate average intensities
        int pixelCount = height * (width / 3);
        intensities[0] = leftSum / (double) pixelCount; // Left
        intensities[1] = centerSum / (double) pixelCount; // Center
        intensities[2] = rightSum / (double) pixelCount; // Right

        return intensities;
    }
}