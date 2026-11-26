package nguyen.spri.service;

import java.nio.file.Path;

import org.springframework.web.multipart.MultipartFile;

/**
 * Abstraction for storing and deleting uploaded files.
 */
public interface IStorageService {

    void init();

    String store(MultipartFile file);

    void delete(String filename);

    Path load(String filename);
}
