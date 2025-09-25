import java.util.*;

public class ProbabilisticBitmap{
    public static void main (String [] args){

        System.out.println("Enter the number of bits in the Bitmap and the smapling probability P");
        Scanner input = new Scanner(System.in);
        int numBits = input.nextInt();
        float samplingProbability = input.nextFloat();
        int [] bitmapArray = new int [numBits];
        bitmapArray = initialize_to_zero(bitmapArray);

        /* initializing 5 flows each with different sizes as mentioned 
        in the question and setting each flow array to random values */
        int [] flowArray1 = initialize_array(100); 
       
        int [] flowArray2 = initialize_array(1000); 
       
        int [] flowArray3 = initialize_array(10000); 
        
        int [] flowArray4 = initialize_array(100000); 
      
        int [] flowArray5 = initialize_array(1000000);

        bitmapArray = record_flows(bitmapArray,flowArray1, samplingProbability); // record flows and return updated bitmapArray
        query(bitmapArray, flowArray1.length, samplingProbability); // query flows, calculate estimated flow spread and print output
        bitmapArray = initialize_to_zero(bitmapArray); // reset the bitmapArray to input the next flow array

        bitmapArray = record_flows(bitmapArray,flowArray2, samplingProbability); // record flows and return updated bitmapArray
        query(bitmapArray, flowArray2.length, samplingProbability); // query flows, calculate estimated flow spread and print output
        bitmapArray = initialize_to_zero(bitmapArray); // reset the bitmapArray to input the next flow array

        bitmapArray = record_flows(bitmapArray,flowArray3, samplingProbability); // record flows and return updated bitmapArray
        query(bitmapArray, flowArray3.length, samplingProbability); // query flows, calculate estimated flow spread and print output
        bitmapArray = initialize_to_zero(bitmapArray); // reset the bitmapArray to input the next flow array

        bitmapArray = record_flows(bitmapArray,flowArray4, samplingProbability); // record flows and return updated bitmapArray
        query(bitmapArray, flowArray4.length, samplingProbability); // query flows, calculate estimated flow spread and print output
        bitmapArray = initialize_to_zero(bitmapArray); // reset the bitmapArray to input the next flow array
        
        bitmapArray = record_flows(bitmapArray,flowArray5, samplingProbability); // record flows and return updated bitmapArray
        query(bitmapArray, flowArray5.length, samplingProbability); // query flows, calculate estimated flow spread and print output
        bitmapArray = initialize_to_zero(bitmapArray); 

        

    }

    /* method that takes a size as param and returns an array of said size with random values*/
    private static int [] initialize_array(int size){
        int [] array =  new int [size];
        for(int i =0; i < array.length; i++){
            int randomValue = (int) (Math.random() * ( Math.pow(2,32))); // generate random value 
            array[i] = randomValue;
        }
        return array;
    }

    
    /* method that takes an array as param and resets all values to 0 */
    private static int [] initialize_to_zero(int [] array){

        for(int i = 0; i < array.length ; i++){
            array[i] = 0;
        }
        return array;
    }

    /* Util method that takes current flow ID and the table length as params and calculate the hash */     
    private static int calculateHash(int flowID,  int tableLength) {
        int randValue = (int) (Math.random() * Math.pow(2,32) );
        int hashValue = (flowID ^ randValue);    
        return hashValue % tableLength;
    }

    /* Util method that returns a random number hashed */     
    private static int calculateHashFn2() {
        
        Random rand = new Random();
        int maxValue = (int) Math.pow(2, 32) -1;
        int randNumValue = rand.nextInt(maxValue +1); // generate a random value between 0(inclusive, so adding 1) and 2^32
        return (int) ((int)randNumValue * 1.5) ;
    }

    static boolean checkSamplingProbability(float samplingProbability){
        
        if( calculateHashFn2() < (samplingProbability * Math.pow (2,32) -1)){ // sampling probability check
            return true;
        }
        return false;
    }

    private static int [] record_flows(int [] bitmapArray, int [] flowArray, float samplingProbability){
       for(int i=0; i<flowArray.length; i++){
            if(checkSamplingProbability(samplingProbability)){ 
                // if Sampling probabiltiy check passes, record flow in bitmap
                int hashValue = calculateHash(flowArray[i], bitmapArray.length);
                
                // set the hashedValue index of bitmap to 1, ignore collision
                if (bitmapArray[hashValue] != 1){
                    bitmapArray[hashValue] = 1;
                }
            }
        }
        return bitmapArray;
    }

    
    /**
     * @param bitmapArray
     * @param flowSize
     */
    private static void query(int[] bitmapArray, int flowSize, float samplingProbability){
        
        /* formula for calculating estimated Spread
        = -m ln V where m is size of bitmap array, V is fraction if bits in bitmap that are zeroes
        where V = U (number of zeroes in bitmap) / m (size of bitmap) */
        
        double numZeroesInBitmap = bitmapArray.length; // initializing number of zeroes in bitmap to be size of bitmap as all values are zero initially
        for(int i =0; i< bitmapArray.length ; i ++){
            if(bitmapArray[i] != 0){
                numZeroesInBitmap--; // reduce count of number of zeroes in bitmap as we encounter non zero value ie 1 in bitmap
            }
        }
        
        double zeroBitRatio = numZeroesInBitmap/ bitmapArray.length;        

        double estimatedSpread =  (- bitmapArray.length * (Math.log(zeroBitRatio))) / samplingProbability;
       // System.out.println("numZeroesInBitmap "+ numZeroesInBitmap + ", zeroBitRatio " + zeroBitRatio + ", Estimated Spread: " + estimatedSpread);
        int trueSpread = flowSize; // as we initialize each flow to have unique elements, the flow spread will be flow size
        
        System.out.println("For flow size of: "+ flowSize + ", True Spread: " + trueSpread + ", Estimated Spread: " + estimatedSpread + "\n\n");

    }
}