package nguyen.spri.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import nguyen.spri.config.StorageProperties;
import nguyen.spri.service.IStorageService;

/**
 * Local filesystem implementation of {@link IStorageService}.
 */
@Service
public class FileSystemStorageService implements IStorageService {

    private final Path rootLocation;

    public FileSystemStorageService(StorageProperties properties) {
        this.rootLocation = Paths.get(properties.getLocation()).toAbsolutePath().normalize();
    }

    @Override
    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể khởi tạo thư mục lưu trữ tệp.", ex);
        }
    }

    @Override
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Tệp tải lên không hợp lệ hoặc bị rỗng.");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "file");
        String extension = "";
        int dotIndex = original.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = original.substring(dotIndex).toLowerCase();
        }
        String storedName = UUID.randomUUID() + extension;
        Path destination = load(storedName);
        try (InputStream inputStream = file.getInputStream()) {
            Files.createDirectories(rootLocation);
            Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
            return storedName;
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể lưu tệp: " + original, ex);
        }
    }

    @Override
    public void delete(String filename) {
        if (!StringUtils.hasText(filename)) {
            return;
        }
        try {
            Path target = load(filename);
            Files.deleteIfExists(target);
        } catch (IOException | IllegalArgumentException ignored) {
            // Ignore cleanup failure for missing or external icon paths.
        }
    }

    @Override
    public Path load(String filename) {
        Path resolved = rootLocation.resolve(filename).normalize();
        if (!resolved.startsWith(rootLocation)) {
            throw new IllegalArgumentException("Đường dẫn tệp không hợp lệ.");
        }
        return resolved;
    }
}
