package service;

import model.LegalStatus;
import model.RealEstateObject;

public class LegalService {

    // Улучшенная проверка документов с фиксацией причины отказа
    public void verifyDocuments(RealEstateObject object, boolean approve, String reason) {
        if (object == null) return;

        if (approve) {
            if (object.getDocumentScanPath() != null && !object.getDocumentScanPath().isEmpty()) {
                object.setLegalStatus(LegalStatus.APPROVED);
                object.setRejectionReason(""); // Очищаем причину, если всё хорошо
            } else {
                throw new IllegalStateException("Нельзя одобрить объект без загруженного скана документов!");
            }
        } else {
            if (reason == null || reason.trim().isEmpty()) {
                throw new IllegalArgumentException("Необходимо обязательно указать причину отклонения!");
            }
            object.setLegalStatus(LegalStatus.REJECTED);
            object.setRejectionReason(reason);
        }
    }
}