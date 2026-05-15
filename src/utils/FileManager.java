package utils;

import java.io.*;

public class FileManager {

    public static void saveData(String filePath, Object data) {
        try (
                ObjectOutputStream oos = new ObjectOutputStream(
                        new FileOutputStream(filePath))) {
            oos.writeObject(data);
            System.out.println(
                    "Data saved successfully -> " + filePath);
        } catch (IOException e) {

            System.out.println(
                    "Error saving data: " + e.getMessage());
        }
    }

    public static Object loadData(String filePath) {

        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println(
                    "File not found: " + filePath);

            return null;
        }

        if (file.length() == 0){
            System.out.println(
                "File is empty: " + filePath
        );

        return null;
        }

        try (
                ObjectInputStream ois =
                        new ObjectInputStream(
                                new FileInputStream(filePath))
        ) {

            Object data = ois.readObject();

            System.out.println(
                    "Data loaded successfully -> " + filePath
            );

            return data;

        } catch (IOException e) {

            System.out.println(
                    "Error reading file: " + e.getMessage()
            );

        } catch (ClassNotFoundException e) {

            System.out.println(
                    "Class not found while loading: "
                            + e.getMessage()
            );
        }

        return null;
    }
}