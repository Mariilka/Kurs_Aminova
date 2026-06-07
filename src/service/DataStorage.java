package service;

import java.io.*;

public class DataStorage {
    private static final String FILE_NAME = "agency_database.dat";

    // Метод для сохранения (записи) всех данных в файл
    public static void save(AgencyService service) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(service);
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении данных: " + e.getMessage());
        }
    }

    // Метод для загрузки данных из файла
    public static AgencyService load() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                return (AgencyService) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Ошибка при загрузке данных: " + e.getMessage());
            }
        }
        return null; // Возвращаем null, если файла нет (например, первый запуск)
    }
}