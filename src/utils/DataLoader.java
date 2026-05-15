package utils;

import repository.CampusRepository;

public class DataLoader {

    public static <T> CampusRepository<T> loadRepository(String filePath) {

        Object data = FileManager.loadData(filePath);

        if (data == null) {

            System.out.println(
                    "Creating new empty repository..."
            );

            return new CampusRepository<>();
        }

        try {

            return (CampusRepository<T>) data;

        } catch (ClassCastException e) {

            System.out.println(
                    "Invalid repository type"
            );

            return new CampusRepository<>();
        }
    }
}