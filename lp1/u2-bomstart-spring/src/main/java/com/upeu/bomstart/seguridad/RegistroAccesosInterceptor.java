package com.upeu.bomstart.seguridad;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * S13: un INTERCEPTOR de Spring MVC. Se ejecuta antes y después de cada controlador
 * (los filtros de Spring Security se ejecutan antes, en el servidor web).
 * Registra quién pidió qué, la respuesta y cuánto tardó: útil para auditar accesos.
 */
@Component
public class RegistroAccesosInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RegistroAccesosInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest peticion, HttpServletResponse respuesta, Object handler) {
        peticion.setAttribute("inicioMs", System.currentTimeMillis());
        return true; // true: continúa hacia el controlador; false: corta la petición aquí
    }

    @Override
    public void afterCompletion(HttpServletRequest peticion, HttpServletResponse respuesta, Object handler, Exception ex) {
        Object inicio = peticion.getAttribute("inicioMs");
        long ms = inicio instanceof Long l ? System.currentTimeMillis() - l : -1;
        String usuario = peticion.getUserPrincipal() == null ? "anónimo" : peticion.getUserPrincipal().getName();
        log.info("[acceso] {} {} {} → {} ({} ms)", usuario, peticion.getMethod(), peticion.getRequestURI(), respuesta.getStatus(), ms);
    }
}
