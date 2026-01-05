package com.crystal.furnitech.planning.config;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = "com.crystal.furnitech.planning.repository.planning", // your planning repos
        entityManagerFactoryRef = "planningEntityManagerFactory",
        transactionManagerRef = "planningTransactionManager"
)
public class PlanningDbConfig {

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.planning")
    public DataSourceProperties planningDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    public DataSource planningDataSource(
            @Qualifier("planningDataSourceProperties")
            DataSourceProperties properties
    ) {
        return properties.initializeDataSourceBuilder().build();
    }

    @Bean
    @Primary
    public LocalContainerEntityManagerFactoryBean planningEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("planningDataSource") DataSource dataSource
    ) {
        return builder
                .dataSource(dataSource)
                .packages("com.crystal.furnitech.planning.model") // entities for planning DB
                .persistenceUnit("planningPU")
                .build();
    }

    @Bean
    @Primary
    public PlatformTransactionManager planningTransactionManager(
            @Qualifier("planningEntityManagerFactory") EntityManagerFactory emf
    ) {
        return new JpaTransactionManager(emf);
    }
}
