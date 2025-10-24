

import swiftbot.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MasterMind {
	
	static SwiftBotAPI api = new SwiftBotAPI();
	static Scanner userinp = new Scanner(System.in);
	static boolean quitgame = false, isalive = false;
	static int colourcodenumber = 0,attempts = 0;
	static String difficulty = "",colourcode = "",plcolourcode = "";

	
	
	public static void mainMasterMind(){
		try {} catch (Exception e) {
			System.out.println("\nI2C disabled!");
			System.out.println("Run the following command:");
			System.out.println("sudo raspi-config nonint do_i2c 0\n");
			System.exit(5);
		}
		while (quitgame == false) {
			isalive = false;
			DisplayMenu();
			
			try {
				api.enableButton(Button.A, () -> {api.disableAllButtons();DefaultSetup();});
				api.enableButton(Button.B, () -> {api.disableAllButtons();CustomizedSetup();});
				api.enableButton(Button.X, () -> {api.disableAllButtons();ScoreboardTransfer();});
				api.enableButton(Button.Y, () -> {api.disableAllButtons();
					try {Quit();
					} catch (Exception e) {System.out.println("ERROR occurred while exiting.");e.printStackTrace();System.exit(5);}
				});
				while (!isalive) {Thread.sleep(100);}
				Thread.sleep(2000);
				if (!quitgame&&attempts != 0) {
					Game();
					Thread.sleep(10000);//System.out.println("Restarting the game");
					
				}
				
			} catch (Exception e) {System.out.println("ERROR occurred when setting up buttons.");e.printStackTrace();System.exit(5);}
			try {
				Thread.sleep(10000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			}
		System.out.println("Program ends here");
		System.exit(5);
		}
	
	public static void DefaultSetup()  {
		System.out.println("Default Mode selected");
		colourcodenumber = 4;attempts = 6;
		System.out.println("\nYour settings: \nCode will contain of " + colourcodenumber + " colours.\nYou will have " + attempts + " attempts.\n");
		isalive = true;
		
	}
	public static void CustomizedSetup()  {
		System.out.println("Customized Mode selected");
		
		try {
			Thread.sleep(1000);
			
			System.out.println("\nInput number of colours in a code in a range of 3 - 6");
			colourcodenumber = userinp.nextInt();
			while (colourcodenumber < 3 || colourcodenumber > 6) {
				System.out.println("Invalid value. Enter an appropriate length in the range of 3 - 6 colours.");
				colourcodenumber = userinp.nextInt();
			}
			
			System.out.println("\nInput a number of attempts");
			attempts = userinp.nextInt();
			while (attempts < 1) {
				System.out.println("Invalid value. Enter an appropriate attempts value.");
				attempts = userinp.nextInt();
			}
			System.out.println(colourcodenumber + " " + attempts);
			System.out.println("\nChoose the difficulty by pressing a button on a Swiftbot:\nButton A for Easy difficulty - will display '+' and '-' in matching positions\nButton B for Hard difficulty - Each round's guess time will be limited to "+colourcodenumber*4+" seconds");
			while (difficulty == "") {
				try {
					api.enableButton(Button.A, () -> {
						difficulty = "Easy";
						api.disableAllButtons();
					});
					api.enableButton(Button.B, () -> {
						difficulty = "Hard";
						api.disableAllButtons();
					});
					Thread.sleep(5000);
					api.disableAllButtons();
					
				} catch (Exception e) {
					System.out.println("ERROR occurred when setting up difficulty");
					e.printStackTrace();
					System.exit(5);
					}
				
				if (difficulty == "") {
					System.out.println("Choose the difficulty!");
				}
			}
			System.out.println("\nYour settings: ");
			System.out.println("Code will contain of " + colourcodenumber + " colours.");
			System.out.println("You will have " + attempts + " attempts.");
			System.out.println("You will play on " + difficulty + " difficulty.");
			Thread.sleep(10000);
			isalive = true;


		} catch (InterruptedException e) {
			System.out.println("ERROR occurred when setting up Customized Mode.");
			e.printStackTrace();
			System.exit(5);
		}
	}
	public static void Game() {
		try {
			int roundNum=0;
			String username = "";int scorePlayer=0,scoreBot=0;
			while (attempts != 0) {
				int tempscorePl = scorePlayer+1;
				CodeGeneration();
				while (scorePlayer != tempscorePl && attempts != 0) {
					plcolourcode="";
					CardScanning();
					System.out.println("\nYour code is "+plcolourcode);
					roundNum ++;	
					if (plcolourcode != colourcode) {
						scoreBot++;attempts--;
						char[] guessout = new char[colourcodenumber];
						for (int i = 0; i < colourcodenumber;i++) {
							if (plcolourcode.charAt(i)==colourcode.charAt(i)) {
								guessout[i] = '+';
							}else if (colourcode.contains(Character.toString(plcolourcode.charAt(i)))) {
								guessout[i]= '-';
							}else {
								guessout[i] = '_';
							}
						}
						if (difficulty != "Easy") {
							Arrays.sort(guessout);
						}
						System.out.println("Your code was incorrect: "+Arrays.toString(guessout)+"\nScore is "+scorePlayer+" - "+scoreBot+"\nYou have "+attempts+" attempts left");
						Thread.sleep(3000);
						if (attempts == 0) {System.out.println("You ran out of attempts.\nCode was "+colourcode);}
					}else {
						scorePlayer++;
						System.out.println("You won!\nCode was "+colourcode+"\nScore is "+scorePlayer+" - "+scoreBot+"\nYou have "+attempts+" left.");
						System.out.println("Press the button on the SwiftBot to either: \nButton Y to Continue\nButton X to exit to main menu");
						api.enableButton(Button.Y, () -> {api.disableAllButtons();isalive=true;});
						api.enableButton(Button.X, () -> {api.disableAllButtons();attempts = 0;isalive=true;});
						while (!isalive) {Thread.sleep(100);}
						
					}
					logGame(roundNum,attempts,scorePlayer,scoreBot,colourcode,plcolourcode,username);
				}
			}
			System.out.println("\nThe final score is "+scorePlayer+" - "+scoreBot+"\nEnter your username\n");
			username = userinp.next();
			logGame(roundNum,attempts,scorePlayer,scoreBot,colourcode,plcolourcode,username);
			System.out.println("Proceeding back to the main menu...\n\n\n");
		}catch (Exception e) {System.out.println("ERROR occurred during game.");e.printStackTrace();System.exit(5);}
	}
	public static void CardScanning() throws Exception{
		while (plcolourcode == ""&&attempts != 0) {
			long endtime = System.currentTimeMillis() + colourcodenumber*4_000;
			plcolourcode="";
			Thread.sleep(1000);
			for (int i = 1; i<=colourcodenumber; i++) {
				System.out.println("\n\nInput colour number "+i);
				plcolourcode = plcolourcode + CameraInput();}
			if (difficulty == "Hard" && System.currentTimeMillis() >= endtime) {
				attempts--;
				System.out.println("You have run out of time during scanning your code. You have "+attempts+" left.\nTry again.");
			} else {
				System.out.println("Code you provided is "+plcolourcode+" .\nIf you wish to proceed, press Button Y on a SwiftBot.");
				System.out.println("If it is not corresponging to what you have inputed, press Button X on a SwiftBot");
				isalive=false;
				api.enableButton(Button.Y, () -> {api.disableAllButtons();isalive=true;});
				api.enableButton(Button.X, () -> {
					api.disableAllButtons();
					plcolourcode = "";isalive=true;
					System.out.println("Let's try again then!\n");
					});
				while (!isalive) {Thread.sleep(100);}
				isalive=false;
			}
		}
	}
	public static String CameraInput() throws Exception{
		int pinkN=0,blueN=0,greenN=0,orangeN=0,redN=0,yellowN=0;
		System.out.println("Taking picture in ...");
		for(int i = 3; i > 0; i--) {
			System.out.print(i+"...");
			Thread.sleep(1000);
		}
        BufferedImage img = api.takeStill(ImageSize.SQUARE_720x720);
        ImageIO.write(img, "jpg", new File("Buffer/buffer.jpg"));
        
        
        try {
            BufferedImage image = ImageIO.read(new File("Buffer/buffer.jpg"));
            for (int y = image.getHeight()/8*3; y <= image.getHeight()/8*5; y=y+image.getHeight()/8) {
                for (int x = image.getWidth()/8*3; x <= image.getWidth()/8*5; x=x+image.getWidth()/8) {
                    int p = image.getRGB(x, y);
                    int r = (p >> 16) & 0xFF;
                    int g = (p >> 8) & 0xFF;
                    int b = p & 0xFF;
                    
                    double distanceToPink = Math.sqrt(Math.pow(255 - r, 2) + Math.pow(0 - g, 2) + Math.pow(255 - b, 2));
                    double distanceToBlue = Math.sqrt(Math.pow(0 - r, 2) + Math.pow(0 - g, 2) + Math.pow(255 - b, 2));
                    double distanceToGreen = Math.sqrt(Math.pow(0 - r, 2) + Math.pow(255 - g, 2) + Math.pow(0 - b, 2));
                    double distanceToOrange = Math.sqrt(Math.pow(255 - r, 2) + Math.pow(128 - g, 2) + Math.pow(0 - b, 2));
                    double distanceToRed = Math.sqrt(Math.pow(255 - r, 2) + Math.pow(0 - g, 2) + Math.pow(0 - b, 2));
                    double distanceToYellow = Math.sqrt(Math.pow(255 - r, 2) + Math.pow(255 - g, 2) + Math.pow(0 - b, 2));
                    
                    double minDistance = Math.min(
                            Math.min(
                            		Math.min(distanceToPink, distanceToBlue), 
                            		Math.min(distanceToGreen, distanceToOrange)),
                            	Math.min(distanceToRed, distanceToYellow)
                        );
                                        
                    if (minDistance == distanceToPink) {pinkN++;
                    } else if (minDistance == distanceToBlue) {blueN++;
                    } else if (minDistance == distanceToGreen) {greenN++;
                    } else if (minDistance == distanceToOrange) {orangeN++;
                    } else if (minDistance == distanceToRed) {redN++;
                    } else {yellowN++;}
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading image: " + e.getMessage());
        }
        double colourn = Math.max(
                Math.max(
                		Math.max(pinkN, blueN), 
                		Math.max(greenN, orangeN)),
                	Math.max(redN, yellowN));
        
        if (colourn == pinkN) {return "P";
        } else if (colourn == blueN) {return "B";
        } else if (colourn == greenN) {return "G";
        } else if (colourn == orangeN) {return "O";
        } else if (colourn == redN) {return "R";
        } else {return "Y";}
	}
	public static void CodeGeneration() {
		char[] gameColours = {'B','G','O','P','R','Y'};
		colourcode = "";
		System.out.println("Generating colour code...\n");
		for (int i=0; i<colourcodenumber; i++) {
			int randomNum = (int)(Math.random()*6);
			char colour = gameColours[randomNum];
			if (colourcode.indexOf(colour) == -1) {
				colourcode = colourcode + colour;
			} else {
				i--;
			}
		}
	}
	public static void ScoreboardTransfer() {Scoreboard();}
	public static void Scoreboard() {
		System.out.println("Scoreboard selected");
        List<String[]> scores = new ArrayList<>();
            File sb = new File("Mastermind/scoreboard.txt");
			try {
				Scanner scanner = new Scanner(sb);
				while (scanner.hasNextLine()) {
					String line = scanner.nextLine();
					String[] parts = line.split(" ");
					String sbusername = parts[1];
					int sbscorePlayer = Integer.parseInt(parts[3]);
					int sbscoreBot = Integer.parseInt(parts[5]);
					scores.add(new String[] { sbusername, String.valueOf(sbscorePlayer), String.valueOf(sbscoreBot) });
				}
				scanner.close();
				
				//Sorting out
				boolean swapped;
				for (int i = 0; i < scores.size() - 1; i++) {
					swapped = false;
					for (int j = 0; j < scores.size() - i - 1; j++) {
						if (Integer.parseInt(scores.get(j)[1]) < Integer.parseInt(scores.get(j + 1)[1])) {
							String[] temp = scores.get(j);
							scores.set(j, scores.get(j + 1));
							scores.set(j + 1, temp);
							swapped = true;
						}
					}
					if (!swapped) {
						break;
					}
				}
				System.out.println("Top 10 Scores:");
				for (int i = 0; i < Math.min(10, scores.size()); i++) {
					System.out.println(scores.get(i)[0] + "		| Score: " + scores.get(i)[1] + " - " + scores.get(i)[2]);
				}
				
				System.out.println("\nPress X to exit back to the main menu.");
				api.enableButton(Button.X, () -> {api.disableAllButtons();isalive=true;});
				while (!isalive) {Thread.sleep(100);}
				
				System.out.println("Proceeding back to the main menu...\n\n\n");
			} catch (FileNotFoundException e) {
				System.out.println("File not found! No one have played the game yet. Try again later.");
				e.printStackTrace();
				System.exit(5);
			} catch (InterruptedException e) {
				System.out.println("Error occured while exiting the Scoreboard");
				e.printStackTrace();
				System.exit(5);
			}
	}
	public static void DisplayMenu() {
		System.out.println("=================================================================");
		System.out.println("   _____      _____    _________________________________________ ");
		System.out.println("  /     \\    /  _  \\  /   _____/\\__    ___/\\_   _____/\\______   \\");
		System.out.println(" /  \\ /  \\  /  /_\\  \\ \\_____  \\   |    |    |    __)_  |       _/");
		System.out.println("/    Y    \\/    |    \\/        \\  |    |    |        \\ |    |   \\");
		System.out.println("\\____|__  /\\____|__  /_______  /  |____|   /_______  / |____|_  /");
		System.out.println("        \\/         \\/        \\/                    \\/         \\/ ");
		System.out.println("		    _____  .___ _______  ________   ");
		System.out.println("		   /     \\ |   |\\      \\ \\______ \\  ");
		System.out.println("		  /  \\ /  \\|   |/   |   \\ |    |  \\ ");
		System.out.println("		 /    Y    \\   /    |    \\|    `   \\");
		System.out.println("		 \\____|__  /___\\____|__  /_______  /");
		System.out.println("		         \\/            \\/        \\/ ");
		System.out.println("=================================================================");
		System.out.println("											");
		System.out.println("Press the button on the SwiftBot to select:");
		System.out.println("Button A to play the Default Mode");
		System.out.println("Button B to play the Customized Mode");
		System.out.println("Button X to display Scoreboard");
		System.out.println("Button Y to exit the game\n");
	}
	public static void Quit() throws Exception {
		System.out.println("Quiting the game");
		System.out.println("Logs could be found at data/home/pi/MasterMindLogs/game_log.txt");
		System.out.println("Scores could be found at data/home/pi/MasterMindLogs/scoreboard.txt");
		System.exit(0);
	}
    public static void logGame(int roundNum, int attempts, int scorePlayer, int scoreBot, String colourCode, String plColourCode, String username) {
        try {
            File log = new File("MasterMindLogs/game_log.txt");
            if (!log.exists()) {
                log.createNewFile();
            }
            FileWriter writer = new FileWriter(log, true);

            writer.write("Round: " + roundNum + " Code: " + colourCode + " Guess: " + plColourCode 
                + " Score: " + scorePlayer + " - " + scoreBot + " Guesses left: " + attempts + "\n");
            writer.close();
            
            if (!username.equals("")) {
                File sbFile = new File("MasterMindLogs/scoreboard.txt");
                if (!sbFile.exists()) {
                    sbFile.createNewFile();
                }
                FileWriter sbwriter = new FileWriter(sbFile, true);

                sbwriter.write("Username: " + username + " Score: " + scorePlayer + " - " + scoreBot + "\n");
                sbwriter.close();
            }
        } catch (IOException e) {
            System.out.println("An error occurred while logging the game. " + e.getMessage());
        }
    }
}
	







