import java.util.*;

public class Bitmap{
    public static void main (String [] args){

        System.out.println("Enter the number of bits in the Bitmap");
        Scanner input = new Scanner(System.in);
        int numbits = input.nextInt();
        int [] bitmapArray = new int [numbits];
        bitmapArray = initialize_to_zero(bitmapArray);

        /* initializing 5 flows each with different sizes as mentioned 
        in the question and setting each flow array to random values */
        int [] flowArray1 = initialize_array(100); 
        int [] flowArray2 = initialize_array(1000); 
        int [] flowArray3 = initialize_array(10000); 
        int [] flowArray4 = initialize_array(100000); 
        int [] flowArray5 = initialize_array(1000000);

        bitmapArray = record_flows(bitmapArray,flowArray1); // record flows and return updated bitmapArray
        query(bitmapArray, flowArray1.length); // query flows, calculate estimated flow spread and print output
        bitmapArray = initialize_to_zero(bitmapArray); // reset the bitmapArray to input the next flow array

        bitmapArray = record_flows(bitmapArray,flowArray2); // record flows and return updated bitmapArray
        query(bitmapArray, flowArray2.length); // query flows, calculate estimated flow spread and print output
        bitmapArray = initialize_to_zero(bitmapArray); // reset the bitmapArray to input the next flow array

        bitmapArray = record_flows(bitmapArray,flowArray3); // record flows and return updated bitmapArray
        query(bitmapArray, flowArray3.length); // query flows, calculate estimated flow spread and print output
        bitmapArray = initialize_to_zero(bitmapArray); // reset the bitmapArray to input the next flow array

        bitmapArray = record_flows(bitmapArray,flowArray4); // record flows and return updated bitmapArray
        query(bitmapArray, flowArray4.length); // query flows, calculate estimated flow spread and print output
        bitmapArray = initialize_to_zero(bitmapArray); // reset the bitmapArray to input the next flow array
        
        bitmapArray = record_flows(bitmapArray,flowArray5); // record flows and return updated bitmapArray
        query(bitmapArray, flowArray5.length); // query flows, calculate estimated flow spread and print output
        bitmapArray = initialize_to_zero(bitmapArray); 

        /* for(int i =0; i<flowArray1.length; i++){
            System.out.println(flowArray1[i]);
        } */
        /* for(int i =0; i<bitmapArray.length; i++){
            System.out.println(bitmapArray[i]);
        } */

    }

    /*method that takes a size as input and returns an array with random values for all its elements */
    private static int [] initialize_array(int size){
        int [] array =  new int [size];
        for(int i =0; i < array.length; i++){
            int randomValue = (int) (Math.random() * ( Math.pow(2,32) )); // generate random value 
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

    /* Util method that takes current flow ID and the table length as params and calculate the hash */     
    private static int calculateHash(int flowID,  int tableLength) {
        Random rand = new Random();
        int maxValue = (int) Math.pow(2, 32) -1;
        int randNumValue = rand.nextInt(maxValue +1); // generate a random value between 0(inclusive, so adding 1) and 2^32
        int hashValue = (flowID ^ randNumValue); 
        hashValue -= (hashValue<<6);
        hashValue ^= (hashValue>>17);
        hashValue -= (hashValue<<9);
        hashValue ^= (hashValue<<4);
        hashValue -= (hashValue<<3);
        hashValue ^= (hashValue<<10);
        hashValue ^= (hashValue>>15);   
        return hashValue % tableLength;
    }

    private static int [] record_flows(int [] bitmapArray, int [] flowArray){
        for(int i=0; i<flowArray.length; i++){
            int hashValue = calculateHash(flowArray[i], bitmapArray.length);
            // set the hashedValue index of bitmap to 1, ignore collision
            if (bitmapArray[hashValue] != 1){
                bitmapArray[hashValue] = 1;
            }
        }
        return bitmapArray;
    }
    /**
     * @param bitmapArray
     * @param flowSize
     */
    private static void query(int[] bitmapArray, int flowSize){
        
        /* formula for calculating estimated Spread
        = -m ln V where m is size of bitmap array, V is fraction of bits in bitmap that are zeroes
        where V = U (number of zeroes in bitmap) / m (size of bitmap) */
        
        double numZeroesInBitmap = bitmapArray.length; // initializing number of zeroes in bitmap to be size of bitmap as all values are zero initially
        for(int i =0; i< bitmapArray.length ; i ++){
            if(bitmapArray[i] != 0){
                numZeroesInBitmap--; // reduce count of number of zeroes in bitmap as we encounter non zero value ie 1 in bitmap
            }
        }
        double zeroBitRatio = numZeroesInBitmap/ bitmapArray.length;

        
        double estimatedSpread =  (- bitmapArray.length * (Math.log(zeroBitRatio)));
        //System.out.println("numZeroesInBitmap "+ numZeroesInBitmap + ", zeroBitRatio " + zeroBitRatio + ", Estimated Spread: " + estimatedSpread);
        int trueSpread = flowSize; // as we initialize each flow to have unique elements, the flow spread will be flow size

        System.out.println("For flow size of: "+ flowSize + ", True Spread: " + trueSpread + ", Estimated Spread: " + estimatedSpread+"\n\n");



    }
}