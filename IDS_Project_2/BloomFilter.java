import java.util.*;

public class BloomFilter {
    public static void main(String[] args) {
        
        System.out.println("Enter the number of elements to encoded, the number of bits in the filter and the number of hashes.");
        /* Take inputs from the user */
        Scanner input = new Scanner(System.in);
        int numElements = input.nextInt();
        int numBits = input.nextInt();
        int numHashes = input.nextInt();
        Utility util = new Utility();
        /* Call util method to generate an array of random elements */
        int [] setA = util.generateRandomNum(numElements);
        int [] setB = util.generateRandomNum(numElements);
        
        /* Call util method to generate an array of random numbers to be used for multi hashing */
        int [] multiHashArray = util.generateRandomNum(numHashes);
        /* CAll util method to initialize all entires in the bit array to be 0 */
        int [] bitArray = util.setToZero(numBits);

        bitArray = encode(setA, multiHashArray, bitArray);
        lookup(setA, setB, multiHashArray, bitArray);
    }

   /* method to encode the elements into the bitarray, takes array of elements,
    the multiHashArray array and bit array as params and returns the bitarray*/ 
    public static int [] encode(int  [] setA, int [] multiHashArray, int [] bitArray){
        for (Integer i : setA){
            
            for(Integer j: multiHashArray){
                Utility myObj = new Utility();
                /* Call to util method to generate hash */
                int bitArrayIndex = myObj.calculateHash(i, j, bitArray.length);
                if(bitArray[bitArrayIndex] == 0){
                    /* if index of bitarray after hashing element is 0, set to 1 */
                    bitArray[bitArrayIndex] = 1;
                }
            }
        }
        return bitArray;
    
    }

    /* method to lookup the elements takes array of elements A and B,
    the multiHashArray array and bit array as params */
    public static void lookup(int [] setA, int [] setB, int [] multiHashArray, int [] bitArray){
        
        int setACount = 0;
        int setBCount = 0;
        for (Integer i : setA){
            
            Boolean isAllValueOne = true;
            for (Integer j: multiHashArray){
                Utility myObj = new Utility();
                int bitArrayIndex = myObj.calculateHash(i, j, bitArray.length);
                if(bitArray[bitArrayIndex] == 0){
                    isAllValueOne = false;
                    break; /* There is no need to check the rest of bit array as element is not present */
                }
            }
            if (isAllValueOne){
                /* if all the values are 1, element is present */
                setACount ++; 
            }
        }
        System.out.println("After lookup of elements in Set A, number of elements in the filter is :" + setACount + "\n");
    
        /*Repeat the same above loops and checks for SetB */
        for (Integer i : setB){
            
            Boolean isAllValueOne = true;
            for (Integer j: multiHashArray){
                Utility myObj = new Utility();
                int bitArrayIndex = myObj.calculateHash(i, j, bitArray.length);
                if(bitArray[bitArrayIndex] == 0){
                    isAllValueOne = false;
                    break; /* There is no need to check the rest of bit array as element is not present */
                }
            }
            if (isAllValueOne){
                /* if all the values are 1, element is present */
                setBCount ++;
            }
        }
        System.out.println("After lookup of elements in Set B, number of elements in the filter is :" + setBCount + "\n");
    
    
    }
}
