package com.example.order;

import com.example.order.config.PhysicalSchemaInitializer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication(exclude = {
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class
})
public class OrderShardingDemoApplication {

    public static void main(String[] args) {
        PhysicalSchemaInitializer.initAll();
        SpringApplication.run(OrderShardingDemoApplication.class, args);
    }
}
