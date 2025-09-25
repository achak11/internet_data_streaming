import java.util.*;

public class DleftHashing {
    
    public static void main(String[] args) {
        
        System.out.println("Enter the number of flows, the number of entries and the number of segments.");
        /* Take inputs from the user */
        Scanner input = new Scanner(System.in);
        int numFlows = input.nextInt();
        int numEntries = input.nextInt();
        int numSegments = input.nextInt();
        int segmentEntires = numEntries/numSegments;
        Utility util = new Utility();
        /* Call util method to generate an array of random flow ids */
        int [] flowList = util.generateRandomNum(numFlows);
        /* Call util method to generate an array of random numbers to be used for multi hashing */
        int [] multiHashArray = util.generateRandomNum(numSegments);
        int counter = 0;
        /* CAll util method to initialize all entires in the table to be 0 */
        int [] tableArray = util.setToZero(numEntries);
        
        
        
        pushToHashTable(flowList, multiHashArray, tableArray, counter, segmentEntires);
    }

    /* Method that takes the randowm flow id array, random int multi hash array, 
    the table array, counter and segment as params to push into the hash table */   
    public static void pushToHashTable (int [] flowList, int [] multiHashArray, int [] tableArray, int counter, int segmentEntires) {
        
        for (Integer i: flowList){
                for (Integer j: multiHashArray){
                Utility utilObj = new Utility();
                /* Call to util method to generate hash */
                int tableIndex = utilObj.calculateHash(i,j, tableArray.length);
                /* if entry doesnt exist in the table , update to flow id */
                if(tableArray[tableIndex] == 0){
                    tableArray[tableIndex] = i;
                    counter ++;
                    break;
                }
                else{
                    continue;
                }
            } 
        }

        printOutput(counter, tableArray);
    }
    
    /* Method to print the output */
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