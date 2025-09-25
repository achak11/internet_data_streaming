import java.util.*;
import java.util.Map.Entry;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.net.URL;


public class BloomSketchHLL{
    public static void main (String [] args){

        
        int l = 128; // number of registers
        int m = 4000; // size of estimator array
        //int [] registerArray = new int[l]; // register array of size l = 128
        int [][] estimatorArray = new int[m][l];
        BufferedReader bufferReaderObj;
        FileReader fileReaderObj = null;
        String inputFileName = "project5input.txt";
        int [] multiHashArray = generateRandomNum(3); // as k=3 in input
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
                
                estimatorArray = record_flows(flowId, numElements, estimatorArray, multiHashArray, m, l);

            }
            
            
        } catch (Exception e) {
            System.out.println("Error reading from file: " + e);
        }        
        query_flows(flowIds,estimatorArray, l, multiHashArray, m);
        

    }

    private static int [][] record_flows(String flowId, int numElements, int [][] estimatorArray, int [] multiHashArray, int m, int l){
        int [] currentFlowArray = generateRandomNum(numElements);
        int flowIdHash = Math.abs(flowId.hashCode());

        for(int i =0; i < multiHashArray.length; i++ ){
            int estimatorArrayIndex = (flowIdHash ^ multiHashArray[i]) % m;
            
            estimatorArray = record_flows_in_register(estimatorArray, estimatorArrayIndex, currentFlowArray, l);
        }

       
        return estimatorArray;
        
    }
    private static int [][] record_flows_in_register(int [][] estimatorArray,int estimatorArrayIndex, int [] flowArray, int l){
       
        for(int i=0; i<flowArray.length; i++){
            int uniformHashvalue = calculateHash(flowArray[i]);
            int geometricHashValue = geometricHash(uniformHashvalue);
            int registerArrayIndex = uniformHashvalue % l;
            estimatorArray[estimatorArrayIndex][registerArrayIndex] = Math.max(geometricHashValue, estimatorArray[estimatorArrayIndex][registerArrayIndex]); // Store only max of current value or new geometric hash value
        }
        return estimatorArray;
    }


    private static void query_flows(HashMap<String,Integer> flowIdHashs, int [][] estimatorArray, int l, int [] multiHashArray, int m){
        double alpha = 0.7213/ (1+(1.079/l));
        HashMap <Integer,List<Double>> outputMap = new HashMap<>();
        HashSet <Integer> trueSpreads = new HashSet<Integer>();
        HashMap<String, Double> outputMap2 = new HashMap<>();
        ArrayList <String> flowIds = new ArrayList<String>();
        ArrayList <Double> estimatedSpreads = new ArrayList<Double>();
       try{
            FileWriter handle=new FileWriter("BloomSketchHLL_Output.txt");
            BufferedWriter bufferHandle=new BufferedWriter(handle);
            for( Entry<String, Integer> entry : flowIdHashs.entrySet() ){
                String flowId = entry.getKey();
                int trueSpread = (int) entry.getValue();
                trueSpreads.add(trueSpread);
                flowIds.add(flowId);
                int flowIdHash = Math.abs(flowId.hashCode());
                double estimatedSpread = Integer.MAX_VALUE;
                double estimateHarmonicAverage = 0.0;
               for( int i=0 ; i< multiHashArray.length; i++){
                int estimatorArrayIndex = (flowIdHash ^ multiHashArray[i]) % m;
                for( int j = 0; j< l; j++){
                    estimateHarmonicAverage += 1/ Math.pow(2,estimatorArray[estimatorArrayIndex][j]);
                }
                estimatedSpread = Math.min((alpha * Math.pow(l,2) / estimateHarmonicAverage), estimatedSpread);
                estimatedSpreads.add(estimatedSpread);
                outputMap2.put(flowId, estimatedSpread);
                List<Double> values;
                if(outputMap.containsKey(trueSpread)){
                    values = outputMap.get(trueSpread);
                }else{
                    values = new ArrayList<>();
                }
                values.add(estimatedSpread);
                outputMap.put(trueSpread, values);
                
               }
                bufferHandle.write(String.valueOf(flowId));
                bufferHandle.write(" , ");
                bufferHandle.write( String.valueOf(estimatedSpread) + "\n");
            }
        }catch(Exception e){
            System.out.println("Error writing to file" + e);
        }
        HashMap<String, Double> sortedHashMap = sortByValue(outputMap2);
        int counter = 0;
        for( Entry<String, Double> entry : sortedHashMap.entrySet() ){
        if(counter == 25){
            break;
        }
            counter++;
        System.out.println("Flow Id: "+ entry.getKey() +"   Estimated Spread: " + entry.getValue());
        //print_output(outputMap2, estimatedSpreads);
        
        }
    }
    public static HashMap<String, Double> sortByValue(HashMap<String, Double> hm)
     {
      // Create a list from elements of HashMap
      List<Map.Entry<String, Double> > list =
    new LinkedList<Map.Entry<String, Double> >(hm.entrySet());

      // Sort the list
      Collections.sort(list, new Comparator<Map.Entry<String, Double> >() {
       public int compare(Map.Entry<String, Double> o1,
           Map.Entry<String, Double> o2)
       {
        return (o2.getValue()).compareTo(o1.getValue());
       }
      });
    
      // put data from sorted list to hashmap
      HashMap<String, Double> temp = new LinkedHashMap<String, Double>();
      for (Entry<String, Double> aa : list) {
       temp.put(aa.getKey(), aa.getValue());
      }
      return temp;
     }
    

    public static void print_output(HashMap<String, Double> outputMap2, ArrayList<Double> estimatedSpreads){
        Collections.sort(estimatedSpreads, Collections.reverseOrder());
        for(int i=0; i< 25; i ++){
            System.out.println("Flow Id: "+ outputMap2.get(estimatedSpreads.get(i)) +" Estimated Spread: " + estimatedSpreads.get(i));
        }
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
       
    }

    
   
    

   


    

    

    
    

    
