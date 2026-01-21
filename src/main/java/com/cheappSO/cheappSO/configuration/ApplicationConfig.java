package com.cheappSO.cheappSO.configuration;

import com.cheappSO.cheappSO.adapters.out.inmemory.InMemoryComandaRepository;
import com.cheappSO.cheappSO.adapters.out.springevents.SpringEventPublisher;
import com.cheappSO.cheappSO.application.services.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
}
