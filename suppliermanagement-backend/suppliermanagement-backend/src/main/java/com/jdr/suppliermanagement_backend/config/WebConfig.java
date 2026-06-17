package com.jdr.suppliermanagement_backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/**") // Permite todas las rutas de la API, incluyendo /api/robot/**
				// ✅ OPTIMIZACIÓN: Usa allowedOriginPatterns para permitir orígenes dinámicos y
				// herramientas de consola (RPA)
				.allowedOriginPatterns("http://localhost:*", "null", "*")
				.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Métodos HTTP permitidos
				.allowedHeaders("*") // Permite todos los headers necesarios para el intercambio masivo
				.allowCredentials(true).maxAge(3600); // Cachea la configuración de CORS por 1 hora para mejorar la
														// velocidad del robot
	}
}