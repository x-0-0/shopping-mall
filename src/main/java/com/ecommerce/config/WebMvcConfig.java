package com.ecommerce.config;

import com.ecommerce.interceptor.AdminAuthInterceptor;
import com.ecommerce.interceptor.UserAuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private UserAuthInterceptor userAuthInterceptor;

    @Autowired
    private AdminAuthInterceptor adminAuthInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userAuthInterceptor)
                .addPathPatterns("/user/**", "/order/**", "/cart/**", "/address/**", "/favorite/**", "/footprint/**", "/comment/**", "/coupon/**", "/seckill/**", "/product/**", "/pay/**", "/upload/**")
                .excludePathPatterns(
                        "/user/login/password",
                        "/user/login/sms",
                        "/user/register",
                        "/user/sms-code",
                        "/captcha",
                        "/product/list",
                        "/product/*",
                        "/product/*/reviews",
                        "/product/sku/*",
                        "/product/category/tree",
                        "/seckill/activities",
                        "/seckill/skus/**",
                        "/coupon/list",
                        "/pay/callback/**",
                        "/content/banner/list",
                        "/upload/**"
                );

        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/admin/**", "/role/**", "/menu/**", "/operation-log/**")
                .excludePathPatterns(
                        "/admin/login",
                        "/admin/captcha"
                );
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns(
                        "http://localhost:5173",
                        "http://localhost:3020",
                        "http://localhost:8080",
                        "http://localhost"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type", "Accept")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
    }
}
