package messages;

public class LocationMessage extends Message {
    private double longitude;
    private double latitude;

    public LocationMessage(int sensorId, double longitude, double latitude) {
        super(sensorId, "GPS");
        if (longitude < -180 || longitude > 180)
            throw new IllegalArgumentException("Longitude out of range");
        if (latitude < -90 || latitude > 90)
            throw new IllegalArgumentException("Latitude out of range");
        this.longitude = longitude;
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    @Override
    public String toString() {
        return String.format("[%03d GPS] Lon: %.6f, Lat: %.6f", sensorId, longitude, latitude);
    }
}
