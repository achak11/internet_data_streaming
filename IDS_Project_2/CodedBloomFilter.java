import java.util.*;

public class CodedBloomFilter {
    public static void main(String[] args) {
        
        System.out.println("Enter the number of sets, number of elements in each set, number of filters, the number of bits in each filterArray and the number of hashes.");
        /* Take inputs from the user */
        Scanner input = new Scanner(System.in);
        int numSet = input.nextInt();
        int numElements = input.nextInt();
        int numFilter = input.nextInt();
        int numBits = input.nextInt();
        int numHashes = input.nextInt();
        Utility util = new Utility();

        int [][] set = new int [numSet] [numElements];
        /* Call util method to generate a 2d array of sets of elements with random values*/
        set = util.generateRandomNum2d(numSet, numElements);
        
        
        int [] [] filterArray = new int [numFilter][numBits];
        /* Call util method to generate a 2d array of filter of bits with 0*/
        filterArray = util.setToZerofor2D(numFilter, numBits);
        
        /* Call util method to generate an array of random numbers to be used for multi hashing */
        int [] multiHashArray = util.generateRandomNum(numHashes);
        
        /* Calculate the length of the code */
        int codeLength = (int) Math.ceil((Math.log(numSet)/Math.log(2)));
        String [] codeSetStrValue = new String[numSet];
        for (int i = 1; i <= numSet; i++) {
            codeSetStrValue[i - 1] = ConvertToBinary(i, codeLength);
        }

        /* call to method to encode */
        encode(set, codeSetStrValue, multiHashArray, filterArray, numBits, numFilter);
    }

    /**
     * method that takes a number and length as params and returns binary string
     */
    public static String ConvertToBinary(int num, int length) {
        if (length > 0) {
            return String.format("%" + length + "s",
                    Integer.toBinaryString(num)).replaceAll(" ", "0");
        }
        return null;
    }


    /**
     * method to encode the set array into filterArray, takes params 2d array set, the binary string, multi hash array
     * 2d filter array, number of bits and number of filters
     */
    public static void encode (int [][] set, String [] codeSetStrValue, int [] multiHashArray, int [] [] filterArray, int numBits, int numFilter) {
        for (int i = 0; i < set.length; i++) {
            for (int j = 0; j < set[i].length; j++) {
                int currElement = set[i][j];
                String encodedChar = codeSetStrValue[i];
                char[] charArray = encodedChar.toCharArray();
                for (int k = 0; k < charArray.length; k++) {
                    if (charArray[k] == '1') {
                        for (int z = 0; z < multiHashArray.length; z++) {
                            Utility myObj = new Utility();
                            /* Call to util method to generate hash */
                            int bitArrayIndex = myObj.calculateHash(currElement, z, numBits);
                            filterArray[k][bitArrayIndex] = 1;
                        }
                    }
                }
            }
        }
        lookup(set, codeSetStrValue, multiHashArray, filterArray, numBits, numFilter);
    }

    /**
     * method to lookup, takes params 2d array set, the binary string, multi hash array
     * 2d filter array, number of bits and number of filters
     */
    public static void lookup (int [][] set,String [] codeSetStrValue, int [] multiHashArray, int [] [] filterArray, int numBits, int numFilter) {
        int counter = 0;
        for (int i = 0; i < set.length; i++) {
            for (int j = 0; j < set[i].length; j++) {
                int currElement = set[i][j];
                String currStringValue = "";
                String expectedStringValue = codeSetStrValue[i];
                for (int k = 0; k < numFilter ; k++) {
                    for (int z = 0; z < multiHashArray.length; z++) {
                                                
                        Utility myObj = new Utility();
                        /* Call to util method to generate hash */
                        int bitArrayIndex = myObj.calculateHash(currElement, z, numBits);
                        if (filterArray[k][bitArrayIndex] != 1) {
                            /* if all the bits are less than 1, dont check rest */
                            currStringValue += "0";
                            break;
                        }
                        if (z == multiHashArray.length - 1) {
                            currStringValue += "1";
                        }
                    }
                    
                    if (currStringValue.equals(expectedStringValue)) {
                        /* if matching is done, increase correctness counter */
                        counter++;
                    }
                }
            }
        }
        System.out.println("Number of elements whose lookup results are correct is :" + counter + "\n");
    }

}
