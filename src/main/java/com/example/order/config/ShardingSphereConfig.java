package com.example.order.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.sql.DataSource;
import java.io.IOException;
import java.sql.SQLException;
import java.util.concurrent.Executor;

import org.apache.shardingsphere.driver.api.yaml.YamlShardingSphereDataSourceFactory;

@Configuration
@EnableAsync
public class ShardingSphereConfig {

    @Bean
    public DataSource dataSource() throws SQLException, IOException {
        PhysicalSchemaInitializer.initAll();
        return YamlShardingSphereDataSourceFactory.createDataSource(
                new ClassPathResource("sharding.yaml").getInputStream());
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setThreadNamePrefix("index-projection-");
        executor.initialize();
        return executor;
    }
}
