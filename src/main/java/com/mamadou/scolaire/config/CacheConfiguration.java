package com.mamadou.scolaire.config;

import java.time.Duration;
import org.ehcache.config.builders.*;
import org.ehcache.jsr107.Eh107Configuration;
import org.hibernate.cache.jcache.ConfigSettings;
import org.springframework.boot.cache.autoconfigure.JCacheManagerCustomizer;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tech.jhipster.config.JHipsterProperties;

@Configuration
@EnableCaching
public class CacheConfiguration {

    private final javax.cache.configuration.Configuration<Object, Object> jcacheConfiguration;

    public CacheConfiguration(JHipsterProperties jHipsterProperties) {
        var ehcache = jHipsterProperties.getCache().getEhcache();

        jcacheConfiguration = Eh107Configuration.fromEhcacheCacheConfiguration(
            CacheConfigurationBuilder.newCacheConfigurationBuilder(
                Object.class,
                Object.class,
                ResourcePoolsBuilder.heap(ehcache.getMaxEntries())
            )
                .withExpiry(ExpiryPolicyBuilder.timeToLiveExpiration(Duration.ofSeconds(ehcache.getTimeToLiveSeconds())))
                .build()
        );
    }

    @Bean
    public HibernatePropertiesCustomizer hibernatePropertiesCustomizer(javax.cache.CacheManager cacheManager) {
        return hibernateProperties -> hibernateProperties.put(ConfigSettings.CACHE_MANAGER, cacheManager);
    }

    @Bean
    public JCacheManagerCustomizer cacheManagerCustomizer() {
        return cm -> {
            createCache(cm, com.mamadou.scolaire.repository.UserRepository.USERS_BY_LOGIN_CACHE);
            createCache(cm, com.mamadou.scolaire.repository.UserRepository.USERS_BY_EMAIL_CACHE);
            createCache(cm, com.mamadou.scolaire.domain.User.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Authority.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.User.class.getName() + ".authorities");
            createCache(cm, com.mamadou.scolaire.domain.Role.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Role.class.getName() + ".utilisateurs");
            createCache(cm, com.mamadou.scolaire.domain.Utilisateur.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Utilisateur.class.getName() + ".enseignants");
            createCache(cm, com.mamadou.scolaire.domain.Enseignant.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Enseignant.class.getName() + ".matieres");
            createCache(cm, com.mamadou.scolaire.domain.Matiere.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Matiere.class.getName() + ".classes");
            createCache(cm, com.mamadou.scolaire.domain.Classe.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Eleve.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Eleve.class.getName() + ".inscriptions");
            createCache(cm, com.mamadou.scolaire.domain.Eleve.class.getName() + ".bulletins");
            createCache(cm, com.mamadou.scolaire.domain.Eleve.class.getName() + ".paiements");
            createCache(cm, com.mamadou.scolaire.domain.Eleve.class.getName() + ".absences");
            createCache(cm, com.mamadou.scolaire.domain.Eleve.class.getName() + ".notes");
            createCache(cm, com.mamadou.scolaire.domain.Inscription.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Inscription.class.getName() + ".classes");
            createCache(cm, com.mamadou.scolaire.domain.Note.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Note.class.getName() + ".classes");
            createCache(cm, com.mamadou.scolaire.domain.Bulletin.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Bulletin.class.getName() + ".anneeScolaires");
            createCache(cm, com.mamadou.scolaire.domain.Paiement.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Paiement.class.getName() + ".anneeScolaires");
            createCache(cm, com.mamadou.scolaire.domain.AnneeScolaire.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Absence.class.getName());
            createCache(cm, com.mamadou.scolaire.domain.Absence.class.getName() + ".anneeScolaires");
            // jhipster-needle-ehcache-add-entry
        };
    }

    private void createCache(javax.cache.CacheManager cm, String cacheName) {
        javax.cache.Cache<Object, Object> cache = cm.getCache(cacheName);
        if (cache != null) {
            cache.clear();
        } else {
            cm.createCache(cacheName, jcacheConfiguration);
        }
    }
}
