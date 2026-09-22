package com.example.datn_su26.config;

import com.example.datn_su26.auth.ClientKeyRedirectInterceptor;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final String productImageUploadDir;
    private final String returnEvidenceUploadDir;
    private final ClientKeyRedirectInterceptor clientKeyRedirectInterceptor;

    public WebMvcConfig(
            @Value("${app.upload.product-image-dir:uploads/san-pham}") String productImageUploadDir,
            @Value("${app.upload.return-evidence-dir:../uploads/tra-hang}") String returnEvidenceUploadDir,
            ClientKeyRedirectInterceptor clientKeyRedirectInterceptor) {
        this.productImageUploadDir = productImageUploadDir;
        this.returnEvidenceUploadDir = returnEvidenceUploadDir;
        this.clientKeyRedirectInterceptor = clientKeyRedirectInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(clientKeyRedirectInterceptor);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = Paths.get(productImageUploadDir).toAbsolutePath().normalize();
        registry.addResourceHandler("/uploads/san-pham/**")
                .addResourceLocations(uploadPath.toUri().toString() + "/");

        Path returnEvidencePath = Paths.get(returnEvidenceUploadDir).toAbsolutePath().normalize();
        registry.addResourceHandler("/uploads/tra-hang/**")
                .addResourceLocations(returnEvidencePath.toUri().toString() + "/");
    }
}
