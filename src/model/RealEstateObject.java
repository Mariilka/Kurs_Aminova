package model;

public class RealEstateObject {
    private static int nextId = 1;

    private final int id;
    private String address;
    private double price;
    private int rooms;
    private double area;
    private Owner owner;
    private ObjectStatus status;
    private LegalStatus legalStatus;
    private String documentScanPath; // Путь к правоустанавливающим документам

    public RealEstateObject(String address, double price, int rooms, double area, Owner owner) {
        this.id = nextId++;
        this.address = address;
        this.price = price;
        this.rooms = rooms;
        this.area = area;
        this.owner = owner;
        this.status = ObjectStatus.ACTIVE;         // Автоматически "Активен" при создании
        this.legalStatus = LegalStatus.PENDING;    // Автоматически отправляется на проверку
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getRooms() { return rooms; }
    public void setRooms(int rooms) { this.rooms = rooms; }
    public double getArea() { return area; }
    public void setArea(double area) { this.area = area; }
    public Owner getOwner() { return owner; }
    public void setOwner(Owner owner) { this.owner = owner; }

    public ObjectStatus getStatus() { return status; }
    public void setStatus(ObjectStatus status) { this.status = status; }

    public LegalStatus getLegalStatus() { return legalStatus; }
    public void setLegalStatus(LegalStatus legalStatus) { this.legalStatus = legalStatus; }

    public String getDocumentScanPath() { return documentScanPath; }
    public void setDocumentScanPath(String documentScanPath) { this.documentScanPath = documentScanPath; }

    @Override
    public String toString() {
        return String.format("[%d] %s, %.2f кв.м, %.2f руб. | Статус: %s | Юр. статус: %s",
                id, address, area, price, status, legalStatus);
    }
    private String rejectionReason = "";

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}