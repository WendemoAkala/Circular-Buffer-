package messages;

public abstract class Message {
    protected int sensorId;
    protected String msgType;

    public Message(int sensorId, String msgType) {
        this.sensorId = sensorId;
        this.msgType = msgType;
    }

    public int getSensorId() {
        return sensorId;
    }

    public String getMsgType() {
        return msgType;
    }

    public abstract String toString();
}
