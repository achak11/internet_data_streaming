public class Utility {

    /* Util method that takes size of array as param generates a
     list of random numbers between 1 and 2^32 -1 and returns it  */
    public int[] generateRandomNum(int size){
        int [] list = new int[size];
            int start = 1;
            int end = (int) Math.pow(2, 32) - 1;
            for (int i = 0; i < size; i++) {
                int randomNum = (int) (Math.random() * (end - start)); 
                list[i] = randomNum;
            }
            return list;
    }

    /* Util method that takes rows and columns of 2d array as param generates a 2d array
     of random numbers between 1 and 2^32 -1 and returns it  */
     public int [] [] generateRandomNum2d(int rows, int columns){
        int [][] list = new int[rows][columns];    
        int start = 1;
        int end = (int) Math.pow(2, 32) - 1;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j<columns ; j++){
            int randomNum = (int) (Math.random() * (end - start)); 
            list[i][j] = randomNum;
            }
        }
        return list;
    }


    /* Util method that takes rows and columns of 2d array as param and 
    returns a 2d array with all values initialized as 0 */
    public int [][] setToZerofor2D(int rows, int columns){
        int [][] list = new int[rows] [columns] ;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j<columns ; j++){
                list[i][j] = 0;
            }
        }
        return list;
    }

    /* Util method that takes size of array as param and 
    returns an array with all values initialized as 0 */
    public int [] setToZero(int numEntries){
        int [] list = new int[numEntries];
        for (int i = 0; i < numEntries; i++) {
        list[i] = 0;
        }
        return list;
    }

    /* Util method that takes current flow ID, the multi hash 
    array with random int and the table length as params and calculate the multi hash */     
    public int calculateHash(int flowID,int [] multiHashArray, int multiHashArrayValue, int tableLength) {
        int hashValue = (flowID ^ multiHashArray[multiHashArrayValue]);    
        hashValue -= (hashValue<<6);
        hashValue ^= (hashValue>>17);
        hashValue -= (hashValue<<9);
        hashValue ^= (hashValue<<4);
        hashValue -= (hashValue<<3);
        hashValue ^= (hashValue<<10);
        hashValue ^= (hashValue>>15);
        return hashValue % tableLength;
    }

    public HashValues calculateHashBits(int flowID,int [] multiHashArray, int multiHashArrayValue, int tableLength) {
        int hashValue = (flowID ^ multiHashArray[multiHashArrayValue]);    
        hashValue -= (hashValue<<6);
        hashValue ^= (hashValue>>17);
        hashValue -= (hashValue<<9);
        hashValue ^= (hashValue<<4);
        hashValue -= (hashValue<<3);
        hashValue ^= (hashValue<<10);
        hashValue ^= (hashValue>>15);
        int bitVal = getMSBit(hashValue);
        int index = hashValue % tableLength;
        HashValues hv = new HashValues(bitVal, Math.abs(index));
        return hv;
    }
    int getMSBit(int n) {
        boolean value = (n & (1 << 30)) != 0;
        return value == true ? 1 : 0;
    }

}
class HashValues {
    int bitSet;
    int arrIndex;

    public HashValues(int bitSet, int arrIndex) {
        this.bitSet = bitSet;
        this.arrIndex = arrIndex;
    }
}