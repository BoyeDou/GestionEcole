package com.mamadou.scolaire;

import com.mamadou.scolaire.config.AsyncSyncConfiguration;
import com.mamadou.scolaire.config.EmbeddedSQL;
import com.mamadou.scolaire.config.JacksonConfiguration;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        GestionEcoleApp.class,
        JacksonConfiguration.class,
        AsyncSyncConfiguration.class,
        com.mamadou.scolaire.config.JacksonHibernateConfiguration.class,
    }
)
@EmbeddedSQL
public @interface IntegrationTest {}
