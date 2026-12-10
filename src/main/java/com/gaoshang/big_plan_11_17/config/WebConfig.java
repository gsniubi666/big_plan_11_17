package com.gaoshang.big_plan_11_17.config;

import com.gaoshang.big_plan_11_17.interceptors.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.nio.file.Path;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 浏览器访问 /uploads/文件名 时，从本地 uploads 目录读取文件。
        String location = Path.of("uploads").toAbsolutePath().toUri().toString();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location.endsWith("/") ? location : location + "/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //登录、注册接口和首页不拦截
        registry.addInterceptor(loginInterceptor)
                // 图片预览不携带 token，放行图片访问；/upload 上传接口仍需要登录。
                .excludePathPatterns("/user/login", "/user/register", "/", "/index.html", "/uploads/**");
    }
}
