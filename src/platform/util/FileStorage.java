package platform.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import javax.servlet.http.Part;

public final class FileStorage {

    private FileStorage() {
    }

    public static String saveUploadedImage(Part part, Path targetDirectory, String prefix) throws IOException {
        Files.createDirectories(targetDirectory);
        String originalName = extractFileName(part);
        String extension = "";
        if (originalName != null) {
            int dot = originalName.lastIndexOf('.');
            if (dot >= 0) {
                extension = originalName.substring(dot);
            }
        }

        String fileName = safePrefix(prefix) + "_" + UUID.randomUUID() + extension;
        Path destination = targetDirectory.resolve(fileName);
        try (InputStream input = part.getInputStream()) {
            Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
        }
        return fileName;
    }

    public static String extractFileName(Part part) {
        String header = part.getHeader("content-disposition");
        if (header == null) {
            return null;
        }
        for (String item : header.split(";")) {
            String trimmed = item.trim();
            if (trimmed.startsWith("filename")) {
                return trimmed.substring(trimmed.indexOf('=') + 1).trim().replace("\"", "");
            }
        }
        return null;
    }

    private static String safePrefix(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return "upload";
        }
        return prefix.replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
