package messages;

public class TelemetryMessage extends Message {
    private int batteryStatus;

    public TelemetryMessage(int sensorId, int batteryStatus) {
        super(sensorId, "TEL");
        if (batteryStatus < 0 || batteryStatus > 100)
            throw new IllegalArgumentException("Battery status must be between 0 and 100");
        this.batteryStatus = batteryStatus;
    }

    public int getBatteryStatus() {
        return batteryStatus;
    }

    @Override
    public String toString() {
        return String.format("[%03d TEL] Battery: %d%%", sensorId, batteryStatus);
    }
}
