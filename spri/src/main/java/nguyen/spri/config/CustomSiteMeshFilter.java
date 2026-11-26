package nguyen.spri.config;

import org.sitemesh.builder.SiteMeshFilterBuilder;
import org.sitemesh.config.ConfigurableSiteMeshFilter;
import org.sitemesh.webapp.DispatchMode;

/**
 * SiteMesh 3 decorator routing configuration for web, admin, and excluded paths.
 */
public class CustomSiteMeshFilter extends ConfigurableSiteMeshFilter {

    @Override
    protected void applyCustomConfiguration(SiteMeshFilterBuilder builder) {
        builder.setDispatchMode(DispatchMode.DETECT)
                .addDecoratorPath("/*", "web.jsp")
                .addDecoratorPath("/admin/*", "admin.jsp")
                .addExcludedPath("/login*")
                .addExcludedPath("/login/*")
                .addExcludedPath("/register*")
                .addExcludedPath("/alogin*")
                .addExcludedPath("/alogin/*")
                .addExcludedPath("/api/**")
                .addExcludedPath("/static/**")
                .addExcludedPath("/uploads/**");
    }
}
