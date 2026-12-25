package edu.nxu.dorm.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * Web 配置：鉴权拦截器注册 + 上传目录静态映射。
 * 拦截范围只到 /api/**，所以 /upload/**（图片）、/dashboard（看板）与 /health 不需要 token。
 * 上传目录与访问前缀按设计文档统一为 upload 与 /upload/**。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload-dir:./upload}")
    private String uploadDir;

    private final AuthInterceptor authInterceptor;

    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 把磁盘上的 upload 目录映射成 /upload/**，没有这一步上传的照片通过 URL 访问不到
        String absolute = Paths.get(uploadDir).toAbsolutePath().toString().replace('\\', '/');
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + absolute + "/");
    }

    /**
     * H5 调试用的跨域放行：uni-app 运行到浏览器时页面在 8081 端口，接口在 8080，属于跨域。
     * 用 Filter 而不是 addCorsMappings，保证 OPTIONS 预检在鉴权拦截器之前就被处理掉，
     * 预检请求不带 token，走拦截器会被 401 拦掉。App 端请求没有 Origin，不受影响。
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOriginPattern("*");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        config.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
