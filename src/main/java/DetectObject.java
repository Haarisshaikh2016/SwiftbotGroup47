

import swiftbot.SwiftBotAPI;
import swiftbot.Button;
import swiftbot.ImageSize;
import swiftbot.Underlight;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;
import javax.imageio.ImageIO;
 
public class DetectObject { 
	
	
    public static void mainDO() {  //Where the method calls other methods so that the program can start the task of Detect Object 
     
    
    	
    	//Display of ASCII art of Detect Object that welcome the user to the program 
    	 System.out.println("\r\n"
    	 		+ "  ___      _          _      ___  _     _        _    \r\n"
    	 		+ " |   \\ ___| |_ ___ __| |_   / _ \\| |__ (_)___ __| |_  \r\n"
    	 		+ " | |) / -_)  _/ -_) _|  _| | (_) | '_ \\| / -_) _|  _| \r\n"
    	 		+ " |___/\\___|\\__\\___\\__|\\__|  \\___/|_.__// \\___\\__|\\__| \r\n"
    	 		+ "                                     |__/             \r\n"
    	 		+ "");
    	
    	
    	 //notify the user to scan the QR Code
    	System.out.println("Please Scan the QR Code!!!");
    	  
    	 //User can Scan the QR code to pick the mode Curious, Scaredy or maybe Dubious
    	 CapturingQRCode();
    	 
            try { 
            	
            	WanderingSwiftBot(); //SwiftBot moves run around until it detect an object 
            } catch (InterruptedException error) {
                System.out.println("Error has Interrupted: " + error);  
            }

         // Records the duration of certain period in the code
			EndOfExecution();  
           
		//  Record execution log data to a log file 
            ExecutionLog(); 
              
            TerminateModes();  // terminate this code in the program when button x has been pressed after a mode has been finished its instructions
             //Display thank you messsage at the end of the program 
            System.out.println(" Thank you very much for Playing Dectect Object"); 
        }


        //intialise the SwifbotAPI 
        public static SwiftBotAPI api;
        static {
            try {
                api = new SwiftBotAPI();
            } catch (Exception error) {  //if an errors happen during the intialise
                System.out.println(" An Error has occured during the initalization of the SwiftBotAPI: " + error.getMessage());// Display the type of error that has occured 
               
            }
        }
  
       ////Tracking the data on the Program for the Execution data/////       
        private static String ModeCurrently = "";  //Holds the mode that currently operating
        private static long   StartRecProgram  = 0,  EndRecProgram = 0;  // Records when the session of the mode starts and when mode ends 
        private static int AmountOfEncounters = 0; //Record the amount of object that SwiftBot encounter
        private static final ArrayList<String>  PathtoImages = new ArrayList<>(); // Storing the file path of the images that are taken during the program
        private static int  AmountOfImages = 0;   //Recored the amount of images taken to save them with unique names
        private static File logDatafile = null; //Use to help create a log file of the program 

       ///// Mode of selection////
        public static final int CuriousMode = 1; //Represent the Curious Mode 
        public static final int ScaredyMode = 2;// Represent the Scaredy Mode 
        private static int emptymode = 0;//  Hold and store the mode that is selected above 
 
        private static double  DisDectionThreshold = 100.0; //To notify the Ultrasound when an object is close enough. 
          // Curious has Threshold of 100cm  
          // Scaredy has Threshold of 50cm
       
        private static final int Bufferzone = 30; //  Curious Mode Require 30cm Buffer Zone 
        private static final Random Randomise  = new Random(); // To radomonly pick between different modes, movements. 
 
        private static long RecEncounterObject  = 0; //Record when an object was last dectected (By Swifbot) 

        
        
//////////QR Code //////////       
        private static void CapturingQRCode() {  
          
        	 System.out.println("The QR has up to 10 seconds to be Scanned Please");
        	long BeginingOfScan = System.currentTimeMillis(); // when the Scanning of QR Code starts 
            long FinishOfScan = BeginingOfScan + 10000;      //The time the the Scanning of QR should stop (10 seconds)
            
           

            try {
                while (System.currentTimeMillis() < FinishOfScan) {  // Allows the user to be able scan repeatly for a QR signal during the time period 
                    BufferedImage  QRimage = api.getQRImage(); // Calls this methods to take image from the camera on Swifbot 
                    String QRCode = api.decodeQRImage( QRimage); // Image taken is decode 

                    if (!QRCode.isEmpty()) {  //Check if  QRCode String is empty 
                        if (QRCode.equals("Curious SwiftBot")) { // QR Code checks if its equal to Curious, Scaredy or Dubious 
                        	emptymode = CuriousMode;  
                        	DisDectionThreshold = 100.0;
                        	 CollectionOfData("Curious SwiftBot");// initalizse Start of the collection of data for execution log
                            System.out.println("Welcome to Detect Object you have picked Curious SwiftBot");
                            break;   
                             
                        } else if (QRCode.equals("Scaredy SwiftBot")) { 
                        	emptymode = ScaredyMode; // 
                        	DisDectionThreshold = 50.0;   // 50cm for this mode
                        	 CollectionOfData("Scaredy SwiftBot");
                            System.out.println("Welcome to Detect Object you have picked Scaredy SwiftBot");
                            break; 
                            
                        } else if (QRCode.equals("Dubious SwiftBot")) {  
                            //Picks between Curious or Scaredy Randomly 
                            if (Randomise.nextBoolean()) {
                            	emptymode  = CuriousMode;// Sets the empty mode to CuriousMode 
                            	DisDectionThreshold = 100.0;
                            	 CollectionOfData("Dubious SwiftBot = /////Curious/////");// 
                                System.out.println("Welcome to Detect Object you have picked Dubious SwiftBot, Dectect Object has randomly selected the mode: Curious SwiftBot");
                            } else {
                            	emptymode  =  ScaredyMode;//  
                            	DisDectionThreshold = 50.0;
                            	 CollectionOfData("Dubious SwiftBot =///Scaredy///");// initalizse Start of the collection of data for execution log
                                System.out.println("Welcome to Detect Object you have picked Dubious SwiftBot, Dectect Object has randomly selected the mode: Scaredy SwiftBot");
                            }
                            break; //exits the loop for QR Codes as a QR code has been detected
                        } else {
                            System.out.println("Error Pleasse try again! Invalid QR Code"); //If the QR Code check all if conditions and none are valid 
                          
                        }
                    }
                    Thread.sleep(200); // Pause the program for 1 second 
                }
                System.out.println("QR Scanned completed.");
            } catch (Exception error) {
                System.out.println("QR error has occured" + error); // Display the type of error that has occured 
                error.printStackTrace(); //shows where the error could occur in the code. 
            }
        }

      
        
        //// Wandering of Swiftbot /////////
        private static void WanderingSwiftBot() throws InterruptedException {
            if (emptymode  == 0) { //verifies which mode has been choose
                System.out.println("No Swifbot mode has been selected!! Now Exiting Detect Object");
                return;
            }

            // Underlights are Blue and Moving at 40% speed each wheel 
            Underlights(0, 0, 255);
            api.startMove(40, 40);

            RecEncounterObject  = System.currentTimeMillis(); //
            boolean SameObject = false; //

            while (true) { 
                double DetectionDistance = UltrasoundDistance(); //Calls this method to figure out the distance of Ultrasound 
                if (DetectionDistance <=  DisDectionThreshold) { // checking Ultrasound distance is less than or equal to curious/scaredy theroshold 
                    if (!SameObject) {
                    	AmountOfEncounters++;   // to help check amount of ecounter that has happened 
                    }
                    SameObject = true;
                    System.out.printf("An Object has been detected at ~%.1f cm\n", DetectionDistance);
                    api.stopMove();
                    Objectencounter(DetectionDistance);
                    System.out.println("Object has been encounter. Swiftbot has stopped wandering!!!!!!!");
                    return;
                } else {                       
                    if (SameObject) {
                        System.out.println("SwiftBot has Lost the object that has been detect");
                        SameObject = false;
                    }
                    long timeCurrently  = System.currentTimeMillis();
                    if ((timeCurrently  -RecEncounterObject ) >= 5000) {
                     System.out.println("No object has been encounter for 5 or more seconds ");
                        System.out.println("Swifbot changing direction ");
                        api.stopMove();
                        Thread.sleep(200);
                        ARandMov();
                        Underlights(0, 0, 255);
                        api.startMove(40, 40);
                        RecEncounterObject  = System.currentTimeMillis();
                    }
                }
                Thread.sleep(100);
            }
        }


        
        
       //Calls the Swiftbot use ultrasound and get a distance from a object detected. 
        private static double UltrasoundDistance() {
            try {
                double UltraDistforSwift = api.useUltrasound();
                if (UltraDistforSwift >= 100.0)
                    return Double.POSITIVE_INFINITY; //no object has been detected in the range 
                return UltraDistforSwift;
            } catch (Exception error) {
                System.out.println("Ultrasound has an ERROR: " + error);
                return Double.POSITIVE_INFINITY;
            }
        }
        
       
        // when object has been dectected for 5 or more seconds this methods is called 
        private static void  ARandMov() throws InterruptedException {
            System.out.println(" An Object has not been dectected ny the Swiftbot for 5 or more seconds");
            int angle = 10 + Randomise .nextInt(21); // 10 to 30 dg.
            boolean RighturnMov = Randomise .nextBoolean();
            int TurnMovSpeed = 40;
            if (RighturnMov) {
                api.startMove(TurnMovSpeed, -TurnMovSpeed);
            } else {
                api.startMove(-TurnMovSpeed,TurnMovSpeed);
            }
            Thread.sleep(angle * 10L);
            api.stopMove();
            api.startMove(40, 40);
            Thread.sleep(200);
            api.stopMove();
        }

      
     
        
        private static void  Objectencounter(double DetectionDistance) throws InterruptedException {
            if (emptymode  == CuriousMode) {
            	CuriousSwiftBot(DetectionDistance);
            } else if (emptymode  ==  ScaredyMode) {
            	ScaredeySwiftBot(DetectionDistance);
            }
        }
      
      
 
       /// Curious SwiftBot Mode ////////
        private static void CuriousSwiftBot(double DetectionDistance) throws InterruptedException {
        	Underlights(0, 255, 0); 
            
        	
            
            double SwiftbotDistance = UltrasoundDistance();
            
            if ( SwiftbotDistance >  Bufferzone + 1.0 ) {
                System.out.println("Swifbot is far from the Buffer Zone SWifbot is moving forward to a 30cm gap. To aquire the required Distance");
                Distanceacquired(Bufferzone, true);
                api.stopMove();
                TurnOffUnderlights();
                System.out.println("Curious SwifBot: Required gap has been achieved");
            } else if ( SwiftbotDistance < Bufferzone - 1.0 ) {
                System.out.println("Swifbot is close to the Object SWifbot is moving backward to achieve a 30cm gap. To acquire the required Distance");
                Distanceacquired(Bufferzone, false);
                api.stopMove();
                TurnOffUnderlights();
                System.out.println("Curious SwifBot: Required gap has been achieved");
            } 
            
            else {
                System.out.println("Swiftbot at buffer zone");
                SwiftbotBlinking(0, 255, 0, 3, 300);
                int  ABZMove = Randomise .nextInt(3);  
                if ( ABZMove == 0) {   // At Buzzer zone movement 
                    System.out.println("Curious is moving  is forward");
                    api.startMove(40, 40);
                    Thread.sleep(200);
                } else if ( ABZMove == 1) {
                    System.out.println("Curious Swiftbot is moving backward.");
                    api.startMove(-40, -40);
                    Thread.sleep(200);
                 
                } else {
                    System.out.println("Curious has stop");
                }
                api.stopMove();                
                TakeAImage();
                System.out.println("Picture has been taken");
                TurnOffUnderlights();
                System.out.println("Curious has complete the Movement");
                System.out.println("Image has been Captured");
              
            }
        }

        //Movement of SwiftBot moving forwards or backwards  
        private static void Distanceacquired(int  Aim, boolean BotMoveforward) throws InterruptedException {
            if (BotMoveforward) {
                api.startMove(40, 40);
                while (true) {
                    double  CurrentDist = UltrasoundDistance();
                    if ( CurrentDist <=  Aim + 1.0) break;
                    Thread.sleep(50);
                }
            } else {
                api.startMove(-40, -40);
                while (true) {
                    double  CurrentDist = UltrasoundDistance();
                    if ( CurrentDist >=  Aim - 1.0) break;
                    Thread.sleep(50);
                }
                
            }
            api.stopMove();
        }

      
   
         
        
         ///  Scaredy SwiftBot Mode ////////
        private static void ScaredeySwiftBot(double DetectionDistance) throws InterruptedException {
        	TakeAImage();
        	System.out.println("Image has been taken");
            SwiftbotBlinking(255, 0, 0, 3, 500);
            Thread.sleep(500);
            Underlights(255, 0, 0);
            api.startMove(-40, -40);
            Thread.sleep(500);
            api.stopMove();
            System.out.println("SwiftBot turning Opposite direction");
            api.startMove(100, -100);
            Thread.sleep(700);
            api.stopMove();
            System.out.println("Swifting is moving");
            api.startMove(50, 50);
                Thread.sleep(3000);
            
            api.stopMove();
        }

       
        
        ///  Switching on the Underlights /////// 
        private static void Underlights(int R, int G, int B) {
            try {
                api.fillUnderlights(new int[] { R, G, B });
            } catch (Exception error) {
                System.out.println("[Lights] ERROR: " + error);
            }
        } 
       
        
        

        //// Switching off the Underlights //////////      
        private static void TurnOffUnderlights() {
            try {
                api.disableUnderlights();
            } catch (Exception error) {
                System.out.println("[Lights] ERROR: " + error);
            }
        }    
        
        
        
       
        
   //// Blinking of Underlights for Scaredy SwiftBot//////
        private static void SwiftbotBlinking(int R, int G, int B, int blinkingAmount, int blinkingDuration) throws InterruptedException {
            for (int i = 0; i < blinkingAmount; i++) {
            	Underlights(R, G, B);
                Thread.sleep(blinkingDuration);
                TurnOffUnderlights();
                Thread.sleep(blinkingDuration);
            }
      
        }
        
   
        
        
        //// Taking of a picture with swiftbot //////
        private static void TakeAImage() {
        	
            BufferedImage TakenPic = api.takeStill(ImageSize.SQUARE_720x720);
            
        	 AmountOfImages++; 
   
        //	file creation  
        	File Location = new File("Images_Taken_In_Program");
        if(!Location.exists()) {   
        	boolean CreationOfFolder = Location.mkdirs();
        if (!CreationOfFolder)   {
        	System.out.println("Failed to create folder" + Location.getAbsolutePath());
      return;
        }
        
        }
        //Creation of File name 
            String filename = "Scaredy" + AmountOfImages + ".jpg";
            File Directoryfilepath = new File( Location, filename);
            System.out.println("The image is saved at " + Directoryfilepath.getAbsolutePath());
            PathtoImages.add(Directoryfilepath.getAbsolutePath());
      
            //Saving the image 
            try {
            	ImageIO.write(TakenPic, "jpg", Directoryfilepath);
            	System.out.println("Image Saved at"+Directoryfilepath.getAbsolutePath()); 
            	PathtoImages.add(Directoryfilepath.getAbsolutePath());
            	AmountOfImages++;
            } catch(IOException error) {
            	System.out.println("Failed to the image" + error.getMessage());
            }
   
        
        }
       
        
        
        ///// Termination of the code to leave and exit the program when a mode has been accessed /////////////
        private static void  TerminateModes() {
          //Wait until user input X 
            System.out.println("Please press the X button on the SwiftBot to terminate the program.");
            CountDownLatch SignalOfTermination = new CountDownLatch(1);
            api.enableButton(Button.X, () -> {
                System.out.println("Button X  has button presse Swiftbot terminating the program.");
                
                System.exit(0);
            });
            // Error handling 
            api.enableButton(Button.A, () -> System.out.println("Error!!!! Invalid input!!!! Please press the button X on the Swiftbot to End the Program"));
            api.enableButton(Button.B, () -> System.out.println("Error!!!! Invalid input!!!! Please press the button X on the Swiftbot to End the Program"));
            api.enableButton(Button.Y, () -> System.out.println("Error!!!! Invalid input!!!! Please press the button X on the Swiftbot to End the Program"));
            try {
            	SignalOfTermination.await();
            } catch (InterruptedException error) {
                System.out.println("The Termination is waiting interrupted: " + error);
            }
            // This switch off all button on bot 
            api.disableAllButtons();

            //Interaction of viewing of execution log .
            System.out.println("Do you want to see the Execution log or not?");
            System.out.println("Please Press the button  Y on the Swiftbot for Yes, or the button X on the Swiftbot for No.");
            CountDownLatch SignalOfOptions = new CountDownLatch(1);
            final String[] Choice = new String[1];
            api.enableButton(Button.Y, () -> {
            	Choice[0] = "Y";
                System.out.println("Button Y On Swiftbot has been pressed: DetectObject-Displaying Execution log.");
                SignalOfOptions.countDown();
            });
            api.enableButton(Button.X, () -> {
            	Choice[0] = "X";
                System.out.println("Button X On Swiftbot has been pressed: Detect Object-Displaying log.");
                SignalOfOptions.countDown();
            });
            api.enableButton(Button.A, () -> System.out.println("Error!!!! Invalid input!!!!  Please press the button Y on the SwiftBot for yes or the button X on the SwifBot for No!!!"));
            api.enableButton(Button.B, () -> System.out.println("Error!!!! Invalid input!!!!  Please press the button Y on the SwiftBot for yes or the button X on the SwifBot for No!!!"));
            try {
            	SignalOfOptions.await();
            } catch (InterruptedException error) {
                System.out.println("Decision is now waiting interrupted: " + error);
            }
            api.disableAllButtons();

           //If the user input button trigger 
            if ("Y".equals(Choice[0])) {
            	DisplayExecutionLog();
            } else if ("X".equals(Choice[0])) {
                System.out.println("Log file is saved at: " + logDatafile.getAbsolutePath());
            }
        }  
        
   
        private static void CollectionOfData(String  nameofMode) {
        	ModeCurrently = nameofMode;
        	  StartRecProgram  = System.currentTimeMillis();
        	  EndRecProgram = 0;
            AmountOfEncounters = 0;
            PathtoImages.clear();
            AmountOfImages = 0;
            logDatafile = null;
            System.out.println("=/=/= Mode is Starting: " + ModeCurrently + " =/=/=");
        }

        

        private static void EndOfExecution() {
        	 EndRecProgram = System.currentTimeMillis();
        }
               
        
        private static void  ExecutionLog() {
	logDatafile = new File("DetectObject_Logfile.txt");
            long duration = ( EndRecProgram -   StartRecProgram ) / 1000;
            try (PrintWriter writeExecution = new PrintWriter(new FileWriter(logDatafile))) {
            	writeExecution.println("Mode seltected: " + ModeCurrently);
            	writeExecution.println("Duration of mode" + duration);
            	writeExecution.println("Amount of object encounters: " + AmountOfEncounters);
                if (! PathtoImages.isEmpty()) {
                	writeExecution.println("images are saved at: " + new File("captured_images").getAbsolutePath());
                } else {
                	writeExecution.println("No images has been captured.");
                }
            } catch (IOException error) {
                System.out.println(" A LOG FILE ERROR: " + error);
            }
        }

     
        /////Output for The execution Log of the program//////
        
        private static void DisplayExecutionLog() {
            long durationOfCode = ( EndRecProgram -  StartRecProgram ) / 1000;
            System.out.println("=== EXECUTION SUMMARY ===");
            System.out.println("Mode- " + ModeCurrently);
            System.out.println("Duration- " + durationOfCode + " s");
            System.out.println("Object Encounters- " + AmountOfEncounters);
            File Imagedestination = new File("Images_Taken");
            System.out.println("Images are saved at: " + Imagedestination.getAbsolutePath());
            if (logDatafile != null) {
                System.out.println("Log file are saved at: " + logDatafile.getAbsolutePath());
            }
        }
   
    }  