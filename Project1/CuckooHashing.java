import java.util.*;

public class CuckooHashing {
    public static void main(String[] args) {
        
        System.out.println("Enter the number of flows, the number of entries and the number of hashes and the number of cuckoo steps.");
        /* Take inputs from the user */
        Scanner input = new Scanner(System.in);
        int numFlows = input.nextInt();
        int numEntries = input.nextInt();
        int numHashes = input.nextInt();
        int numCuckooSteps = input.nextInt();
        Utility util = new Utility();
        /* Call util method to generate an array of random flow ids */
        int [] flowList = util.generateRandomNum(numFlows);
        /* Call util method to generate an array of random numbers to be used for multi hashing */
        int [] multiHashArray = util.generateRandomNum(numHashes);
        int counter = 0;
        /* CAll util method to initialize all entires in the table to be 0 */
        int [] tableArray = util.setToZero(numEntries);
        
        
        
        pushToHashTable(flowList, multiHashArray, tableArray, counter, numCuckooSteps);
    }

    /* Method that takes the randowm flow id array, random int multi hash array, 
    the table array, counter, and number of cuckoo steps as params to push into the hash table */     
    public static void pushToHashTable (int [] flowList, int [] multiHashArray, int [] tableArray, int counter, int numCuckooSteps) {

        for (Integer i: flowList){
            boolean value = true;
             for (Integer j: multiHashArray){
                Utility utilObj = new Utility();
                /* Call to util method to generate hash */
                int tableIndex = utilObj.calculateHash(i,j, tableArray.length);
                /* if entry doesnt exist in the table , update to flow id */
                if(tableArray[tableIndex] == 0 ){
                    tableArray[tableIndex] = i;
                    counter ++;
                    value = false;
                    break;
                }
                else{
                    continue;
                }
            } 
            if (value == true){
                /* if condition to check for cuckoo steps */
                for (Integer j: multiHashArray){
                    Utility utilObj = new Utility();
                    /* Call to util method to generate hash */
                    int tableIndex = utilObj.calculateHash(i,j, tableArray.length);
                    /* method to check for cuckoo steps */
                    if(checkForCuckooSteps(tableArray, multiHashArray, tableIndex, numCuckooSteps) ){
                        tableArray[tableIndex] = i;
                        counter ++;
                        value = false;
                        break;
                    }
                }
            }
            
        }

       printOutput(counter, tableArray);
    }

    /* method that takes the table array, multi hash array , 
    the current hashed index and cuckko steps to check for possible cuckoo steps*/
    private static boolean checkForCuckooSteps(int [] tableArray, int [] multiHashArray, int tableIndex, int numCuckooSteps) {
        if (numCuckooSteps < 1) {
            return false;
        }
        Utility utilObj = new Utility();
        int currentFlow = tableArray[tableIndex];
        for (int i = 0; i < multiHashArray.length; i++) {
            /* Call to util method to generate hash */
            int newTableIndex = utilObj.calculateHash(currentFlow, i, tableArray.length);
            if (newTableIndex != tableIndex && tableArray[newTableIndex] == 0) {
                tableArray[newTableIndex] = currentFlow;
                return true;
            }
        }

        for (int i = 0; i < multiHashArray.length; i++) {
            /* Call to util method to generate hash */
            int newTableIndex = utilObj.calculateHash(currentFlow, i, tableArray.length);
            if (newTableIndex != tableIndex && checkForCuckooSteps(tableArray, multiHashArray,newTableIndex, numCuckooSteps - 1)) {
                tableArray[newTableIndex] = currentFlow;
                return true;
            }
        }
        return false;
    }

    /* method to print the output */
    public static void printOutput (int counter, int [] tableArray) {
        
        System.out.println("The total number of flows in the hash table are: " + counter + "\n");
        for (int i = 0; i < tableArray.length; i++) {
            if (tableArray[i] == 0) {
                System.out.println("For index: " + i +" entry in the table is: " + tableArray[i]);
                
            } else {
                System.out.println("For index: " + i +" entry in the table is flow id: " + tableArray[i]);
            }
        }
    }
}