package model;

public class Buyer extends Person {
    private final double maxBudget;
    private final int desiredRooms;
    private final String preferredDistrict;

    public Buyer(String fullName, String phone, String passport,
                 double maxBudget, int desiredRooms, String preferredDistrict) {
        super(fullName, phone, passport);
        this.maxBudget = maxBudget;
        this.desiredRooms = desiredRooms;
        this.preferredDistrict = preferredDistrict;
    }

    public double getMaxBudget() { return maxBudget; }
    public int getDesiredRooms() { return desiredRooms; }
    public String getPreferredDistrict() { return preferredDistrict; }
}