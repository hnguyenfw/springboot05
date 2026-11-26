package nguyen.spri.config;

import java.net.URI;
import java.net.URL;

import org.apache.catalina.Context;
import org.apache.catalina.Lifecycle;
import org.apache.catalina.LifecycleEvent;
import org.apache.catalina.LifecycleListener;
import org.apache.catalina.WebResourceRoot;
import org.springframework.util.ResourceUtils;

/**
 * Registers {@code /META-INF} classpath resources with embedded Tomcat so JSPs and decorators
 * packaged under {@code src/main/resources/META-INF} resolve in both IDE runs and fat JARs.
 */
public class JSPStaticResourceConfigurer implements LifecycleListener {

    private final Context context;

    public JSPStaticResourceConfigurer(Context context) {
        this.context = context;
    }

    @Override
    public void lifecycleEvent(LifecycleEvent event) {
        if (!event.getType().equals(Lifecycle.CONFIGURE_START_EVENT)) {
            return;
        }
        final URL location = this.getClass().getProtectionDomain().getCodeSource().getLocation();
        final URL finalLocation = resolveResourceUrl(location);
        final String internalPath = resolveInternalPath(location);

        this.context.getResources().createWebResourceSet(
                WebResourceRoot.ResourceSetType.RESOURCE_JAR,
                "/",
                finalLocation,
                internalPath);
    }

    private URL resolveResourceUrl(URL location) {
        if (ResourceUtils.isFileURL(location)) {
            return location;
        }
        if (ResourceUtils.isJarURL(location)) {
            try {
                String path = location.toExternalForm();
                if (path.startsWith("jar:")) {
                    path = path.substring(4);
                }
                if (path.startsWith("nested:")) {
                    path = path.substring("nested:".length());
                }
                int bangIdx = path.indexOf("/!");
                if (bangIdx < 0) {
                    bangIdx = path.indexOf("!/");
                }
                if (bangIdx >= 0) {
                    path = path.substring(0, bangIdx);
                }
                if (!path.startsWith("file:")) {
                    path = "file:" + path;
                }
                return URI.create("jar:" + path + "!/").toURL();
            } catch (Exception e) {
                throw new IllegalStateException("Unable to add new JSP source URI to tomcat resources", e);
            }
        }
        throw new IllegalStateException("Can not add tomcat resources, unhandleable url: " + location);
    }

    private String resolveInternalPath(URL location) {
        String ext = location.toExternalForm();
        if (ext.contains("BOOT-INF/classes")) {
            return "/BOOT-INF/classes/META-INF";
        }
        return "/META-INF";
    }
}
