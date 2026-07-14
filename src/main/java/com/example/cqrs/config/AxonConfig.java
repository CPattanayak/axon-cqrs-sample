package com.example.cqrs.config;

import org.axonframework.common.jpa.EntityManagerProvider;
import org.axonframework.eventhandling.tokenstore.TokenStore;
import org.axonframework.eventhandling.tokenstore.jpa.JpaTokenStore;
import org.axonframework.modelling.saga.repository.SagaStore;
import org.axonframework.modelling.saga.repository.jpa.JpaSagaStore;
import org.axonframework.serialization.Serializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Axon Server is used as the event store (see application.yml: axon.axonserver.servers).
 * This configuration wires Axon's own write-side bookkeeping - the tracking
 * token store used by event processors, and the saga store - onto the
 * relational MySQL database via JPA, satisfying the "write side on MySQL"
 * requirement without turning MySQL into the event store itself.
 */
@Configuration
public class AxonConfig {

    @Bean
    public TokenStore tokenStore(EntityManagerProvider entityManagerProvider,
                                   Serializer serializer) {
        return JpaTokenStore.builder()
                .entityManagerProvider(entityManagerProvider)
                .serializer(serializer)
                .build();
    }

    @Bean
    @Primary
    public SagaStore<Object> sagaStore(EntityManagerProvider entityManagerProvider,
                                         Serializer serializer) {
        return JpaSagaStore.builder()
                .entityManagerProvider(entityManagerProvider)
                .serializer(serializer)
                .build();
    }
}
