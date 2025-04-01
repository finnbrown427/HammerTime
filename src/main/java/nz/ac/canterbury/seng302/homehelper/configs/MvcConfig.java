package nz.ac.canterbury.seng302.homehelper.configs;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MvcConfig implements WebMvcConfigurer {

    /**
     * This method configures Spring MVC to serve static resources (like images) from a specified location.
     * It maps requests for "/images/**" to the local directory "uploads/images/" where image files are stored.
     * ChatGpt used to help write the config class (gho74)
     * Looks for images in the database and in resources folder
     * @param registry the ResourceHandlerRegistry used to configure resource handlers
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:uploads/images/", "classpath:/static/images/");
    }


}
