package messages;

public class SettingsMessage extends Message {
    private boolean onOff;
    private int msgsPerSecond;

    public SettingsMessage(int sensorId, boolean onOff, int msgsPerSecond) {
        super(sensorId, "SET");
        if (msgsPerSecond < 0 || msgsPerSecond > 1000)
            throw new IllegalArgumentException("msgsPerSecond must be 0–1000");
        this.onOff = onOff;
        this.msgsPerSecond = msgsPerSecond;
    }

    public boolean isOn() {
        return onOff;
    }

    public int getMsgsPerSecond() {
        return msgsPerSecond;
    }

    @Override
    public String toString() {
        return String.format("[%03d SET] On: %b, Msg/s: %d", sensorId, onOff, msgsPerSecond);
    }
}
