package nguyen.spri.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * Configuration properties for uploaded media storage.
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.upload")
public class StorageProperties {

    private String location = "uploads";
}
