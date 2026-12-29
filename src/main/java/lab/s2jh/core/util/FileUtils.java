package lab.s2jh.core.util;

import java.io.*;
import java.nio.charset.Charset;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class FileUtils {
    public static Boolean unZip(String zipPath, String outputPath) {
        try {
            File sourceFile = new File(zipPath);
            File outputDir = new File(outputPath);
            if (!outputDir.exists() || !outputDir.isDirectory()) {
                outputDir.mkdirs();
            }
            ZipFile zipFile = new ZipFile(sourceFile, Charset.forName("UTF-8"));
            Enumeration<? extends ZipEntry> zipEntries = zipFile.entries();
            while (zipEntries.hasMoreElements()) {
                ZipEntry zipEntry = (ZipEntry) zipEntries.nextElement();
                String zipEntryName = zipEntry.getName();
                InputStream inputStream = zipFile.getInputStream(zipEntry);
                String outputFilePath = outputDir.getAbsolutePath() + File.separator + zipEntryName;
                File outputFileDir = new File(outputFilePath.substring(0, outputFilePath.lastIndexOf(File.separator)));
                if (!outputFileDir.exists()) {
                    outputFileDir.mkdirs();
                }
                if (new File(outputFilePath).isDirectory()) {
                    continue;
                }
                OutputStream outputStream = new FileOutputStream(outputFilePath);
                byte[] buffer = new byte[2048];
                int len = -1;
                while ((len = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, len);
                }
                inputStream.close();
                outputStream.close();
            }
            zipFile.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Boolean removeDir(String dir) {
        File directory = new File(dir);
        if (directory.exists() && directory.isDirectory()) {
            try {
                org.apache.commons.io.FileUtils.deleteDirectory(directory);
                return true;
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        }
        return true;
    }

    public static List<String> deepFindAllFiles(String root) {
        List<String> shps = new ArrayList<>();
        deepFindAllFiles(shps, new File(root));
        return shps;
    }

    private static void deepFindAllFiles(List<String> shps, File root) {
        if (root.isDirectory()) {
            File[] files = root.listFiles();
            Arrays.asList(Objects.requireNonNull(files)).forEach(file -> {
                deepFindAllFiles(shps, file);
            });
        } else if (root.isFile()) {
            shps.add(root.getAbsolutePath());
        }
    }

}
