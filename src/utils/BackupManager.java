package utils;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BackupManager {

    public static void backupData(String sourcePath, String backupDir) {
        File src = new File(sourcePath);
        if (!src.exists()) {
            System.out.println("Backup skipped — source not found: " + sourcePath);
            return;
        }
        File dir = new File(backupDir);
        if (!dir.exists()) dir.mkdirs();

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String baseName  = src.getName().replace(".dat", "");
        String destPath  = backupDir + File.separator + baseName + "_backup_" + timestamp + ".dat";

        try (
            InputStream  in  = new FileInputStream(src);
            OutputStream out = new FileOutputStream(destPath)
        ) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) out.write(buffer, 0, bytesRead);
            System.out.println("Backup created: " + destPath);
        } catch (IOException e) {
            System.out.println("Backup failed: " + e.getMessage());
        }
    }

    public static void backupAll(String backupDir) {
        // FIX: added teachers.dat
        String[] files = { "students.dat", "courses.dat", "classrooms.dat", "facilities.dat", "teachers.dat" };
        for (String f : files) backupData(f, backupDir);
    }
}