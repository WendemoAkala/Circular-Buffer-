package messages;

import buffer.InvalidMessageException;

public class MessageFactory {
    public static Message parse(String raw) throws InvalidMessageException {
        try {
            if (raw.length() < 6)
                throw new InvalidMessageException("Message too short");

            int sensorId = Integer.parseInt(raw.substring(0, 3));
            String type = raw.substring(3, 6);
            String data = raw.substring(6);

            switch (type) {
                case "TEL":
                    int battery = Integer.parseInt(data);
                    return new TelemetryMessage(sensorId, battery);

                case "GPS":
                    String[] coords = data.split(",");
                    if (coords.length != 2)
                        throw new InvalidMessageException("Invalid GPS data");
                    double lon = Double.parseDouble(coords[0]);
                    double lat = Double.parseDouble(coords[1]);
                    return new LocationMessage(sensorId, lon, lat);

                case "SET":
                    String[] parts = data.split(",");
                    if (parts.length != 2)
                        throw new InvalidMessageException("Invalid SET data");
                    boolean onOff = parts[0].trim().equals("1");
                    int rate = Integer.parseInt(parts[1]);
                    return new SettingsMessage(sensorId, onOff, rate);

                default:
                    throw new InvalidMessageException("Unknown message type: " + type);
            }
        } catch (Exception e) {
            throw new InvalidMessageException("Parse error: " + e.getMessage());
        }
    }
}
