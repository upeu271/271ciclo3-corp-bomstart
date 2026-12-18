package com.upeu.bomstart.seguridad;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** S13: registra el interceptor para todas las rutas, salvo los recursos estáticos. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final RegistroAccesosInterceptor registro;

    public WebConfig(RegistroAccesosInterceptor registro) {
        this.registro = registro;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(registro).excludePathPatterns("/css/**", "/js/**", "/img/**");
    }
}
