package nguyen.spri.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import lombok.RequiredArgsConstructor;

/**
 * Spring MVC configuration for interceptors, uploaded resource handlers, and
 * Tomcat 11 JSP include dispatch.
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AdminInterceptor adminInterceptor;
    private final StorageProperties storageProperties;

    @Bean
    static BeanPostProcessor internalResourceViewResolverAlwaysIncludePostProcessor() {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
                if (bean instanceof InternalResourceViewResolver resolver) {
                    // Use RequestDispatcher.include() with UTF-8 content type so SiteMesh buffers
                    // cleanly on Tomcat 11.
                    resolver.setAlwaysInclude(true);
                    resolver.setContentType("text/html;charset=UTF-8");
                }
                return bean;
            }
        };
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/admin/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = Paths.get(storageProperties.getLocation()).toAbsolutePath().normalize();
        String locationUri = uploadPath.toUri().toString();
        if (!locationUri.endsWith("/")) {
            locationUri += "/";
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(locationUri);
    }
}
