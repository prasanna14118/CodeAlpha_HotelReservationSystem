import java.io.Serializable;

/**
 * Abstract base class representing a hotel room.
 * Subclasses define specific categories, pricing, amenities, and descriptions.
 */
public abstract class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int roomNumber;
    private final String category;
    private final double pricePerNight;
    private final String amenities;

    protected Room(int roomNumber, String category, double pricePerNight, String amenities) {
        if (roomNumber <= 0) {
            throw new IllegalArgumentException("Room number must be positive.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Room category cannot be empty.");
        }
        if (pricePerNight < 0) {
            throw new IllegalArgumentException("Price per night cannot be negative.");
        }
        if (amenities == null || amenities.trim().isEmpty()) {
            throw new IllegalArgumentException("Amenities cannot be empty.");
        }
        this.roomNumber = roomNumber;
        this.category = category.trim();
        this.pricePerNight = pricePerNight;
        this.amenities = amenities.trim();
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public String getAmenities() {
        return amenities;
    }

    /**
     * Returns a short marketing/feature description specific to this room type.
     */
    public abstract String getDescription();

    @Override
    public String toString() {
        return String.format("Room %d [%s] - Rs. %.2f/night | Amenities: %s",
                roomNumber, category, pricePerNight, amenities);
    }
}
