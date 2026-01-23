package com.cheappSO.cheappSO.configuration;

import com.cheappSO.cheappSO.adapters.out.inmemory.InMemoryComandaRepository;
import com.cheappSO.cheappSO.adapters.out.springevents.SpringEventPublisher;
import com.cheappSO.cheappSO.application.services.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ApplicationConfig {

    @Bean
    public CrearComandaService crearComandaService(InMemoryComandaRepository repo, SpringEventPublisher publisher) {
        return new CrearComandaService(repo, publisher);
    }

    @Bean
    public AgregarItemAComandaService agregarItemAComandaService(InMemoryComandaRepository repo, SpringEventPublisher publisher) {
        return new AgregarItemAComandaService(repo, publisher);
    }

    @Bean
    public CambiarEstadoItemService cambiarEstadoItemService(InMemoryComandaRepository repo, SpringEventPublisher publisher) {
        return new CambiarEstadoItemService(repo, publisher);
    }

    @Bean
    public CerrarComandaService cerrarComandaService(InMemoryComandaRepository repo, SpringEventPublisher publisher) {
        return new CerrarComandaService(repo, publisher);
    }

    // Añadido: configuración CORS global para permitir el frontend en http://localhost:5173
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("http://localhost:5173")
                        .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}
