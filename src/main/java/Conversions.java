
public class Conversions {

	// my default constructor
	public Conversions() {
	}
	
	// Create a method that will take input of a Hex Array and output s decimal array.
	public int[] convertHexToDecimal(String[] hexValues) {
		
		//creates a new int array of size hexValues.length
		int[] decimals = new int[hexValues.length];
		
		//iterates round the string array of hex values passed in for however long the hexValues array is
		for (int i = 0; i < hexValues.length; i++) {
			//converts string to int
			int decimal = Integer.parseInt(hexValues[i], 16); 
			
			//puts the converted string to integers into the decimals array 
			decimals[i] = decimal;
			
			//System.out.println("Decimal: "+ decimals[i] + " ");
		}	
		return decimals;
	}
	public int[][] colourRoutine(int[] arrHex) {
		//create a multi-dimentional array to store the rgb values
		int[][] rgbValues = new int[arrHex.length][3];
		//for loop which goes through each value in arrHex and assigns an rgb value, then stores it in the multi-array
		for(int i = 0; i < arrHex.length; i++) {
			//assign the red value
			int Red = arrHex[i];
			/*assign the green value the green value should be equal to  the 
			remainder  of  the  decimal  equivalent  when  divided  by  80,  multiplied  by  3*/
				int Green = ((arrHex[i] % 80) * 3);
				//assign blue, blue  value  should  be equal to the greater of the two (red or green) values.
				int Blue = Math.max(Red, Green);
				//put the values into the array
				rgbValues[i][0] = Red;
				rgbValues[i][1] = Green;
				rgbValues[i][2] = Blue;
		}
	
	        for (int i = 0; i < rgbValues.length; i++) {
	            //System.out.println("RGB[" + i + "] = (" + rgbValues[i][0] + ", " + rgbValues[i][1] + ", " +  rgbValues[i][2] + ")");
	        }
			    return rgbValues; // Return the 2D array containing RGB values
		}
		
	public int[] convertDecimalToOctal(int[] decimalValues) {
		//creates a string array of size decimalValues.length
		int[] octals = new int[decimalValues.length];
		//for loop to iterate through each value of the string array
		for (int i = 0; i < decimalValues.length; i++) {
			//finds the value at index i
			int decimal = decimalValues[i];
			//creates a string builder object to build our octal number in reverse order
			StringBuilder octal = new StringBuilder();
		
			while (decimal > 0) {
				//when you do mod 8 the remainder is the octal number
				int decimalRemainder = decimal % 8;
				//insert the value into the array
				octal.insert(0, decimalRemainder);
				
				decimal  = decimal / 8;
			}
			//take one octal that we worked out in the while loop above and place it in our octals array at position i
			octals[i] = Integer.parseInt(octal.toString());
			//System.out.println("Octals: "+ octals[i] + " ");
		}
		return octals;
		
	}
	//This converts decimal to binary using similar code as the decimal to octal but uses a different equation
	public String[] convertDecimalToBinary(int[] decimalValues) {
		
		String[] binaryValues = new String[decimalValues.length];
		
		for (int i = 0; i < decimalValues.length; i++) {
			
			int binary = decimalValues[i];
			
			StringBuilder binaryValue = new StringBuilder();

			while (binary > 0) {
				
				int binaryRemainder = binary % 2;
				
				binary = binary / 2;
				
				binaryValue.insert(0, binaryRemainder);
				
			}
			 binaryValues[i] = binaryValue.toString(); 
			//System.out.println("Binary values: "+binaryValues[i] + " ");
		
		}
		return binaryValues;
	}
	
	//takes an input array of octals and returns an array of speeds 
	public int[] speedRoutine(int[] arrOctals) {
		//create a variable for max speed which = max speed of the robot which is 100
		int maxSpeed = 100;
		//create new array for the speed
		int[] arrSpeed = new int[arrOctals.length];
		//for loop to iterate through each octal value for however many octals there are
		for(int i = 0; i < arrOctals.length; i++) {
			//sets the value of octal as the index
			int octal = arrOctals[i];
			
			int speed = octal;
			//if the octal number in the index is less that 50 then the speed is set to the number + 50
			if(octal < 50) {
				speed = octal + 50;
			}
			//if the octal number in the index is greater than the maximum speed which is set as 100 then the speed=100
			if (octal > maxSpeed) {
				speed = maxSpeed;
			}
			//assign the value in the index to the speed
			
			arrSpeed[i] = speed;
			//System.out.println("speed = "+ speed);
		}
		return arrSpeed;
	}

}
