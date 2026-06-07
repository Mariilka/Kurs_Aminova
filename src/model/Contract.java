package model;

import java.time.LocalDate;

public class Contract {
    private static int nextNumber = 1000;

    private final int contractNumber;
    private final RealEstateObject object;
    private final Buyer buyer;
    private final Owner owner;
    private final LocalDate date;
    private String scanPath; // Скан подписанного ДКП

    public Contract(RealEstateObject object, Buyer buyer, Owner owner, String scanPath) {
        this.contractNumber = nextNumber++;
        this.object = object;
        this.buyer = buyer;
        this.owner = owner;
        this.date = LocalDate.now();
        this.scanPath = scanPath;
    }

    public int getContractNumber() { return contractNumber; }
    public RealEstateObject getObject() { return object; }
    public Buyer getBuyer() { return buyer; }
    public Owner getOwner() { return owner; }
    public LocalDate getDate() { return date; }
    public String getScanPath() { return scanPath; }
    public void setScanPath(String scanPath) { this.scanPath = scanPath; }

    @Override
    public String toString() {
        return String.format("Договор №%d от %s | Объект ID: %d (%s) | Покупатель: %s | Продавец: %s",
                contractNumber, date, object.getId(), object.getAddress(), buyer.getFullName(), owner.getFullName());
    }
}