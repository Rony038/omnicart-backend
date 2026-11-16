package com.ecommerce.store.storage.service;

import com.ecommerce.store.common.exception.BadRequestException;
import com.ecommerce.store.config.AppProperties;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp", "image/gif", ".gif");

    private final Path root;
    private final String basePath;

    public LocalStorageService(AppProperties props) {
        this.root = Paths.get(props.storage().uploadDir()).toAbsolutePath().normalize();
        this.basePath = props.storage().publicBasePath();
    }

    @Override
    public String store(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) throw new BadRequestException("No file uploaded");
        String ext = EXTENSIONS.get(file.getContentType());
        if (ext == null) throw new BadRequestException("Only JPG, PNG, WebP or GIF images are allowed");

        try (InputStream in = file.getInputStream()) {
            byte[] head = in.readNBytes(12);
            if (!looksLikeImage(head)) throw new BadRequestException("File is not a valid image");
        } catch (IOException e) {
            throw new BadRequestException("Could not read the uploaded file");
        }

        String safeFolder = folder == null ? "" : folder.replaceAll("[^a-zA-Z0-9_-]", "");
        if (safeFolder.isEmpty()) safeFolder = "misc";
        String filename = UUID.randomUUID() + ext;

        try {
            Path dir = root.resolve(safeFolder).normalize();
            Files.createDirectories(dir);
            Path target = dir.resolve(filename).normalize();
            if (!target.startsWith(root)) throw new BadRequestException("Invalid path");
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            log.error("Failed to store upload", e);
            throw new IllegalStateException("Could not save the file", e);
        }
        return basePath + "/" + safeFolder + "/" + filename;
    }

    @Override
    public void delete(String url) {
        if (url == null || !url.startsWith(basePath + "/")) return;
        try {
            Path p = root.resolve(url.substring(basePath.length() + 1)).normalize();
            if (p.startsWith(root)) Files.deleteIfExists(p);
        } catch (IOException e) {
            log.warn("Could not delete {}", url, e);
        }
    }

    /** Checks magic bytes for JPEG, PNG, GIF and WebP. */
    private static boolean looksLikeImage(byte[] h) {
        if (h.length < 12) return false;
        boolean jpeg = (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8;
        boolean png = (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G';
        boolean gif = h[0] == 'G' && h[1] == 'I' && h[2] == 'F';
        boolean webp = h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P';
        return jpeg || png || gif || webp;
    }
}
