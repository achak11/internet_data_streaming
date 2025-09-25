import java.util.*;

public class CountingBloomFilter {
    public static void main(String[] args) {
        
        System.out.println("Enter the number of elements to encoded, number of elements to be removed, number of elements to be added, the number of counters in the filter and the number of hashes.");
        /* Take inputs from the user */
        Scanner input = new Scanner(System.in);
        int numElements = input.nextInt();
        int numRemoveElements = input.nextInt();
        int numAddElements = input.nextInt();
        int numBits = input.nextInt();
        int numHashes = input.nextInt();
        Utility util = new Utility();
        /* Call util method to generate an array of random elements */
        int [] setA = util.generateRandomNum(numElements);
        
        int [] removeElements = new int [numRemoveElements];

        for (int i = 0; i < numRemoveElements; i++) {
        /* initialize and remove elements array from values in set A */
            removeElements[i] = setA[i]; 
        }
        /* Call util method to generate an array of random elements to be added */
        int [] setB = util.generateRandomNum(numAddElements);
        
        /* Call util method to generate an array of random numbers to be used for multi hashing */
        int [] multiHashArray = util.generateRandomNum(numHashes);
        
        /* CAll util method to initialize all entires in the bit array to be 0 */
        int [] bitArray = util.setToZero(numBits);

        bitArray = encode(setA, multiHashArray, bitArray);
        bitArray = removeElem(removeElements, multiHashArray, bitArray);
        bitArray = encode(setB, multiHashArray, bitArray);
        lookup(setA, multiHashArray, bitArray);
    }
    
    /* method to encode the elements into the bitarray, takes array of elements,
    the multiHashArray array and bit array as params and returns the bitarray*/ 
    public static int [] encode(int  [] setA, int [] multiHashArray, int [] bitArray){
        
        for (Integer i : setA){
            
            for(Integer j: multiHashArray){
                Utility myObj = new Utility();
                /* Call to util method to generate hash */
                int bitArrayIndex = myObj.calculateHash(i, j, bitArray.length);
                /* increment value at index of bitarray after hashing element by 1 */
                bitArray[bitArrayIndex] += 1;
                
            }
        }
        return bitArray;
    
    }
    /* method to remove the elements from the bitarray, takes array of elements to remove,
    the multiHashArray array and bit array as params and returns the bitarray*/ 
    public static int [] removeElem (int [] removeSet, int [] multiHashArray, int [] bitArray) {
        for (Integer i: removeSet) {
            for (Integer j : multiHashArray) {
                Utility myObj = new Utility();
                /* Call to util method to generate hash */
                int bitArrayIndex = myObj.calculateHash(i, j, bitArray.length);
                /* decrement value at index of bitarray after hashing element by 1 */
                bitArray[bitArrayIndex ]-= 1;
            }
        }
        return bitArray;
    }
    /* method to lookup the elements takes array of elements A,
    the multiHashArray array and bit array as params */
    public static void lookup(int [] setA, int [] multiHashArray, int [] bitArray){
        
        int setACount = 0;
        for (Integer i : setA){
            
            Boolean isAllValueNotZero = true;
            for (Integer j: multiHashArray){
                Utility myObj = new Utility();
                int bitArrayIndex = myObj.calculateHash(i, j, bitArray.length);
                if(bitArray[bitArrayIndex] <= 0){
                    isAllValueNotZero = false;
                    break; /* There is no need to check the rest of bit array as element is not present */
                }
            }
            if (isAllValueNotZero){
                /* if all the values are more than 0, element is present */
                setACount ++;
            }
        }
        System.out.println("After lookup of elements in A, number of elements in the filter is :" + setACount + "\n");
    
    }
}
