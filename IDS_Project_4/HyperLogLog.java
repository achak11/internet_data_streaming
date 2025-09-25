import java.util.*;

public class HyperLogLog{
    public static void main (String [] args){

        System.out.println("Enter the number of registers each of 5 bits");
        Scanner input = new Scanner(System.in);
        int numRegisters = input.nextInt();
        
        int [] registerArray = new int[numRegisters]; // register array of size M
        registerArray = initialize_to_zero(registerArray);


        /* initializing 4 flows each with different sizes as mentioned 
        in the question and setting each flow array to random values */
        int [] flowArray1 = initialize_array(1000); 
        int [] flowArray2 = initialize_array(10000); 
        int [] flowArray3 = initialize_array(100000); 
        int [] flowArray4 = initialize_array(1000000);

        registerArray = record_flows(registerArray, flowArray1); // record flows and return updated registerArray
        query(registerArray, flowArray1.length, numRegisters); // query flows, calculate estimated flow spread and print output
        registerArray = initialize_to_zero(registerArray); // reset the registerArray to input the next flow array

        registerArray = record_flows(registerArray,flowArray2); // record flows and return updated registerArray
        query(registerArray, flowArray2.length, numRegisters); // query flows, calculate estimated flow spread and print output
        registerArray = initialize_to_zero(registerArray); // reset the registerArray to input the next flow array

        registerArray = record_flows(registerArray,flowArray3); // record flows and return updated registerArray
        query(registerArray, flowArray3.length, numRegisters); // query flows, calculate estimated flow spread and print output
        registerArray = initialize_to_zero(registerArray); // reset the registerArray to input the next flow array

        registerArray = record_flows(registerArray,flowArray4); // record flows and return updated registerArray
        query(registerArray, flowArray4.length, numRegisters); // query flows, calculate estimated flow spread and print output
        registerArray = initialize_to_zero(registerArray); // reset the registerArray to input the next flow array

       
    }

    /*method that takes a size as input and returns an array with random values for all its elements */
    private static int [] initialize_array(int size){
        int [] array =  new int [size];
        for(int i =0; i < array.length; i++){
            int randomValue = (int) (Math.random() * ( Math.pow(2,32) -1)); // generate random value 
            array[i] = randomValue;
        }
        return array;
    }

    /* method that takes an array as params and sets all its values to 0 */
    private static int [] initialize_to_zero(int [] array){
        for(int i = 0; i < array.length ; i++){
            array[i] = 0;
        }
        return array;
    }

    /* Util method that takes current flow ID,   calculate the  hash */     
    private static int calculateHash(int flowID) {
        
        int hashValue = (flowID ^ 8);  
        hashValue ^= (hashValue>>17);
        hashValue -= (hashValue<<9);
        hashValue ^= (hashValue<<4);
        hashValue -= (hashValue<<3);
        hashValue ^= (hashValue<<10);
        hashValue ^= (hashValue>>15);
        return hashValue;

    }


    private static int [] record_flows(int [] registerArray, int [] flowArray){
       
        for(int i=0; i<flowArray.length; i++){
            int uniformHashvalue = calculateHash(flowArray[i]);
            int geometricHashValue = geometricHash(uniformHashvalue);
            int arrayIndex = uniformHashvalue % registerArray.length;
            registerArray[arrayIndex] = Math.max(geometricHashValue, registerArray[arrayIndex]); // Store only max of current value or new geometric hash value
        }
        return registerArray;
    }

    private static int geometricHash(int uniformHashvalue){
        String binaryStringValue = convertToBinaryString(uniformHashvalue); 
        // we will get a binary string, where there will be NO leading zeroes
        
        //Take the size of the binary string, as the string will always have 1 as the most significant bit
        //Subtract the size of the binary string from 32 to get number of leading zeroes after converting to binary of 32 bits
        int geometricHashValue = 32 - binaryStringValue.length();
        return geometricHashValue + 1;
    }

    
    private static String convertToBinaryString(int value){
        String result = Integer.toBinaryString(value);
        return result;
    }

    /**
     * @param registerArray
     * @param flowSize
     */
    private static void query(int[] registerArray, int flowSize, int numRegisters){
        double alpha = 0.7213/ (1+(1.079/numRegisters)); // setting const aplha value by formula given in class
        double estimateHarmonicAverage = 0.0;
        
        for(int i =0; i< registerArray.length ;  i ++){
            
            estimateHarmonicAverage += 1/ Math.pow(2,registerArray[i]);

        }
        double estimatedSpread = alpha * Math.pow(numRegisters,2) / estimateHarmonicAverage; // formula given in class

        int trueSpread = flowSize; // as we initialize each flow to have unique elements, the true flow spread will be flow size
        
        System.out.println("For flow size of: "+ flowSize + ", True Spread: " + trueSpread + ", Estimated Spread: " + estimatedSpread + "\n\n");
    }
}