package com.crystal.furnitech.planning.config;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = "com.crystal.furnitech.planning.repository.tally", // repos for tally DB
        entityManagerFactoryRef = "tallyEntityManagerFactory",
        transactionManagerRef = "tallyTransactionManager"
)
public class TallyDbConfig {

    @Bean
    @ConfigurationProperties("spring.datasource.tally")
    public DataSourceProperties tallyDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    public DataSource tallyDataSource(
            @Qualifier("tallyDataSourceProperties")
            DataSourceProperties properties
    ) {
        return properties.initializeDataSourceBuilder().build();
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean tallyEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("tallyDataSource") DataSource dataSource
    ) {
        return builder
                .dataSource(dataSource)
                .packages("com.crystal.furnitech.planning.tallymodel") // entities for tally DB
                .persistenceUnit("tallyPU")
                .build();
    }

    @Bean
    public PlatformTransactionManager tallyTransactionManager(
            @Qualifier("tallyEntityManagerFactory") EntityManagerFactory emf
    ) {
        return new JpaTransactionManager(emf);
    }
}
