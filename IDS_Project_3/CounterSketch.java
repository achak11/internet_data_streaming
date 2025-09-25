import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.net.URL;
import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.Queue;

public class CounterSketch {
    public static void main(String[] args) {

        BufferedReader bufferReaderObj;
        FileReader fileReaderObj = null;
        String inputFileName = args[0];
        
        
        Queue<QueueElement> firstHundered = new PriorityQueue<>(100, (a,b) -> a.estimatedSize - b.estimatedSize);
        float averageError = 0;

        try {
            URL filePath = ClassLoader.getSystemResource(inputFileName);
            fileReaderObj = new FileReader(new File(filePath.toURI()));
            bufferReaderObj = new BufferedReader(fileReaderObj);
            String line = null;
            int numFlows = Integer.parseInt(bufferReaderObj.readLine());
            Utility util = new Utility();

            int numHashes = 3;
            int size = 3000;

            int [] [] counterArray = new int [numHashes][size];
            /* Call util method to generate a 2d array of counter of bits with 0*/
            counterArray = util.setToZerofor2D(numHashes, size);

            /* Call util method to generate an array of random numbers to be used for multi hashing */
            int [] multiHashArray = util.generateRandomNum(numHashes);

           

            String [] flowIDArray = new String[numFlows];
            int [] flowSizeArray = new int[numFlows];
            int currFlowIndex = 0;

            while ((line = bufferReaderObj.readLine()) != null) {
                String [] params = line.trim().replaceAll(" +", " ").split(" ");
                String flowId = params[0];
                int numPackets = Integer.parseInt(params[2]);
                // method call to record flows
                counterArray = record_flows(flowId, numPackets, numHashes, size, counterArray, multiHashArray);
                flowIDArray[currFlowIndex] = flowId;
                flowSizeArray[currFlowIndex++] = numPackets;
            }

            int totalerror = 0;
            for (int i = 0; i < numFlows; i++) {
                // method call to query flows
                int estimatedSize = query_median_counter_value(flowIDArray[i], numHashes,  size, counterArray, multiHashArray);
                int trueSize = flowSizeArray[i];
                QueueElement element = new QueueElement(flowIDArray[i], trueSize, estimatedSize);
                if (firstHundered.size() < 100 || firstHundered.peek().estimatedSize < estimatedSize) {
                    if (firstHundered.size() == 100)
                        firstHundered.remove();
                    firstHundered.add(element);
                }
                int error = Math.abs(trueSize - estimatedSize); // error for each flow as given in problem desc.
                totalerror += error; // total error in all flows
            }
            averageError = totalerror / numFlows; // average error
            System.out.println("Average Error among all flows: " + averageError + "\n\n");
            QueueElement[] topElements = new QueueElement[100];
            //reversing the min queue that way the max counter value will be on top
            for (int i = 0; i < 100; i++) {
                topElements[i] = firstHundered.poll();
            }

            for (int i = 99; i >= 0; i--) {
                QueueElement element = topElements[i];
                System.out.println("Flow ID: " + element.flowId + ", Estimated Flow Size: " + element.estimatedSize
                        + ", True Flow Size: " + element.trueSize + "\n");
            }
        } catch (Exception e) {
            System.out.println("Error reading from file: " + e);
        }

    }

    /**
     * this method takes input params as the flowid, the number of packet in that flow, of the number of hashes=3, the size , the counter array, and the multi hash array of random values
     * and records the value in the counter array
     * */
    public static int [][] record_flows (String flowId, int numPackets, int numHashes, int size,int [][]counterArray, int [] multiHashArray) {
        int flowIDHashcoded = flowId.hashCode();
        for (int i = 0; i < numHashes; i++) {
            Utility myObj = new Utility();
            HashValues valueObj = myObj.calculateHashBits(flowIDHashcoded, multiHashArray, i, size);
            int arrIndex = valueObj.arrIndex;
            int bitSet = valueObj.bitSet;
            
            counterArray[i][arrIndex] = (bitSet == 1 ) ? counterArray[i][arrIndex] + numPackets : counterArray[i][arrIndex] - numPackets;

        }
        return counterArray;
    }

    /**
     * this method takes input params as the flowid, number of hashes=3, the size , the counter array, and the multi hash array of random values
     * and return the median value of k values
     * */
    public static int query_median_counter_value(String flowId, int numHashes, int size, int [][] counterArray, int [] multiHashArray) {
        int flowIDHashcoded = flowId.hashCode();
        int [] flowValue = new int[numHashes];
        for (int i = 0; i < numHashes; i++) {
            Utility myObj = new Utility();
            HashValues valueObj = myObj.calculateHashBits(flowIDHashcoded, multiHashArray, i, size);
            int arrIndex = valueObj.arrIndex;
            int bitSet = valueObj.bitSet;
            flowValue[i] = (bitSet == 1 ) ? counterArray[i][arrIndex] : -1 * counterArray[i][arrIndex];
        }
        Arrays.sort(flowValue);
        
        int medianValue = numHashes % 2 == 1 ? flowValue[numHashes / 2] : (flowValue[(numHashes / 2) - 1] + flowValue[numHashes / 2]) / 2;

        return medianValue;
    }





















}