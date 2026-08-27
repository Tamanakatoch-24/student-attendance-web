package com.attendance.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final StudentAuthInterceptor studentAuthInterceptor;

    public WebConfig(AuthInterceptor authInterceptor, StudentAuthInterceptor studentAuthInterceptor) {
        this.authInterceptor = authInterceptor;
        this.studentAuthInterceptor = studentAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Faculty pages: everything except login, the student portal, and static assets.
        registry.addInterceptor(authInterceptor)
                .excludePathPatterns("/login", "/student-login", "/my/**", "/css/**", "/js/**", "/images/**");

        // Student self-service portal: only /my/** routes.
        registry.addInterceptor(studentAuthInterceptor)
                .addPathPatterns("/my/**");
    }
}
