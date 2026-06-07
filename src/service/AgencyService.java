package service;

import model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AgencyService {
    private final List<RealEstateObject> objects = new ArrayList<>();
    private final List<Buyer> buyers = new ArrayList<>();
    private final List<Contract> contracts = new ArrayList<>();
    private final LegalService legalService = new LegalService();

    public void addObject(RealEstateObject obj) { objects.add(obj); }

    public void removeObjectById(int id) {
        objects.removeIf(obj -> obj.getId() == id);
    }

    public void addBuyer(Buyer buyer) { buyers.add(buyer); }

    public void removeBuyerByPassport(String passport) {
        buyers.removeIf(b -> b.getPassport().equals(passport));
    }

    public List<RealEstateObject> searchObjects(String criterionType, String searchValue) {
        return objects.stream().filter(obj -> {
            try {
                switch (criterionType) {
                    case "Адрес": return obj.getAddress().toLowerCase().contains(searchValue.toLowerCase());
                    case "Цена до (руб)": return obj.getPrice() <= Double.parseDouble(searchValue);
                    case "Кол-во комнат": return obj.getRooms() == Integer.parseInt(searchValue);
                    case "Только проверенные (APPROVED)": return obj.getLegalStatus() == LegalStatus.APPROVED;
                    default: return false;
                }
            } catch (Exception e) { return false; }
        }).collect(Collectors.toList());
    }

    public void uploadOwnerDocuments(RealEstateObject obj, String path) { obj.setDocumentScanPath(path); }

    public LegalService getLegalService() { return legalService; }

    public Contract concludeContract(RealEstateObject obj, Buyer buyer, String scanPath) {
        // ЖЕСТКАЯ ПРОВЕРКА: Нельзя заключить договор на непроверенную квартиру!
        if (obj.getLegalStatus() != LegalStatus.APPROVED) {
            throw new IllegalStateException("Ошибка: Нельзя заключить договор с непроверенными документами о квартире!");
        }
        if (scanPath == null || scanPath.isEmpty()) {
            throw new IllegalArgumentException("Необходимо прикрепить файл ДКП!");
        }

        Contract contract = new Contract(obj, buyer, obj.getOwner(), scanPath);
        contracts.add(contract);

        // Удаляем объект и покупателя из базы (сделка закрыта)
        objects.remove(obj);
        buyers.remove(buyer);

        return contract;
    }

    public List<RealEstateObject> getAllObjects() { return objects; }
    public List<Buyer> getAllBuyers() { return buyers; }
    public List<Contract> getAllContracts() { return contracts; }
}