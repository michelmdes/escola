package dojo.escola.api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path frontDir = Paths.get("front").toAbsolutePath().normalize();
        String frontLocation = frontDir.toUri().toString();
        if (!frontLocation.endsWith("/")) {
            frontLocation += "/";
        }

        registry.addResourceHandler("/css/**")
                .addResourceLocations(frontLocation + "css/");
        registry.addResourceHandler("/js/**")
                .addResourceLocations(frontLocation + "js/");
        registry.addResourceHandler("/vendor/**")
                .addResourceLocations(frontLocation + "vendor/");
        registry.addResourceHandler("/*.html", "/favicon.ico")
                .addResourceLocations(frontLocation);
    }
}
