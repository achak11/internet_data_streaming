import java.util.*;
import java.util.Map.Entry;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.net.URL;

public class VirtualBitmap{
    public static void main (String [] args){
        
        BufferedReader bufferReaderObj;
        FileReader fileReaderObj = null;
        String inputFileName = "project5input.txt";
        int [] bitArray = new int [500000]; 
        bitArray = initialize_to_zero(bitArray);// given, physical bitarray size as 500,000
        int [] randomHashArray = new int [500]; // given l= 500,
        randomHashArray = generateRandomNum(500);
        HashMap <String,Integer> flowIds = new HashMap<>();
        try {
            URL filePath = ClassLoader.getSystemResource(inputFileName);
            fileReaderObj = new FileReader(new File(filePath.toURI()));
            bufferReaderObj = new BufferedReader(fileReaderObj);
            String line = null;
            
            int numFlows = Integer.parseInt(bufferReaderObj.readLine());
            //System.out.println(numFlows);

            
            
            
            while ((line = bufferReaderObj.readLine()) != null) {
                String [] params = line.trim().replaceAll(" +", " ").replaceAll("\t", " ").split(" ");
                String flowId = params[0];
                int numElements = Integer.parseInt(params[1]);
                flowIds.put(flowId,numElements);
                
                bitArray = record_flows(flowId, numElements, bitArray, randomHashArray);

            }
            
            
        } catch (Exception e) {
            System.out.println("Error reading from file: " + e);
        }        
        query_flows(flowIds, bitArray, randomHashArray);

    }

    private static int[] record_flows(String flowId, int numElements, int [] bitmapArray, int [] randomHashArray){
        int [] currentFlowArray = generateRandomNum(numElements);
        int flowIdHash = Math.abs(flowId.hashCode());
        
        for (int i =0; i< currentFlowArray.length; i ++){
            int element  = currentFlowArray[i];
            int virtualArrayHashedIndex = calculateHash(element, randomHashArray.length);
            
            int bitmapArrayIndex = calculateHash(flowIdHash ^ randomHashArray [virtualArrayHashedIndex ], bitmapArray.length);
            //int hashedIndex = calculateHash(flowId, currentFlowArray[i], randomHashArray, bitmapArray.length);
            bitmapArray[bitmapArrayIndex] = 1;
        }
        return bitmapArray;
    }
    private static void query_flows(HashMap<String,Integer> flowIdHashs, int [] bitmapArray, int [] randomHashArray ){
        double Vbf = 0;
        //int [] estimatedSpread = new int [flowIdHashs.size()];
        int l = randomHashArray.length;
        for(int i=0; i<bitmapArray.length; i++){
            if(bitmapArray[i] == 0){
                Vbf++;
            }
        }
        Vbf = Vbf/bitmapArray.length;
        try{
            FileWriter handle=new FileWriter("VirtualBitmap_Output.txt");
            BufferedWriter bufferHandle=new BufferedWriter(handle);
            for( Entry<String, Integer> entry : flowIdHashs.entrySet() ){
                String flowId = entry.getKey();
                double trueSpread = entry.getValue();
                double Vf = 0;
                int flowIdHash = Math.abs(flowId.hashCode());
                for(int i = 0; i<randomHashArray.length; i++){
                    int index = (flowIdHash ^ randomHashArray[i]) % bitmapArray.length;
                    if(bitmapArray[index] == 0){
                        Vf++;
                    }
                }
                Vf = Vf / l;
                double estimatedSpread = (l* Math.log(Vbf)) - (l* Math.log(Vf));
                if(trueSpread > 500){
                    continue;
                }
                bufferHandle.write(String.valueOf(trueSpread));
                bufferHandle.write(" , ");
                bufferHandle.write( String.valueOf(estimatedSpread) + "\n");
            }
        }catch(Exception e){
            System.out.println("Error writing to file" + e);
        }
    }
    /* method that takes an array as params and sets all its values to 0 */
    private static int [] initialize_to_zero(int [] array){
        for(int i = 0; i < array.length ; i++){
            array[i] = 0;
        }
        return array;
    }
     /* Util method that takes current flow ID, the multi hash 
    array with random int and the table length as params and calculate the multi hash */     
    public static int calculateHash(int element, int tableLength) {
        int hashValue = Integer.hashCode(element);
        
        return hashValue % tableLength;
    }

   /* Util method that takes size of array as param generates a
     list of random numbers between 1 and 2^32 -1 and returns it  */
     public static int[] generateRandomNum(int size){
        int [] list = new int[size];   
        for (int i = 0; i < size; i++) {
            Random rand = new Random();
            int maxValue = Integer.MAX_VALUE;
            int randNumValue = rand.nextInt(maxValue)+1; // generate a random value between 0(inclusive, so adding 1) and 2^32
            list [i] = randNumValue;
        }
        return list;
    }

}