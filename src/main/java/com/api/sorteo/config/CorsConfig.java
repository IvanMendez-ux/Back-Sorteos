// Config/CorsConfig.java
package com.api.sorteo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		 registry.addMapping("/**")                  // todas las rutas
         .allowedOrigins("*")               // todos los orígenes
         .allowedMethods("*")               // todos los métodos (GET, POST, PUT, DELETE, etc.)
         .allowedHeaders("*")               // todos los headers
         .allowCredentials(false);
	}
}

