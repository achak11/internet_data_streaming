public class QueueElement {
    String flowId;
    int trueSize;
    int estimatedSize;

    public QueueElement(String flowId, int trueSize, int estimatedSize) {
        this.flowId = flowId;
        this.trueSize = trueSize;
        this.estimatedSize = estimatedSize;
    }
}