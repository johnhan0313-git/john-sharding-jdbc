package com.example.order.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * ShardingSphere 数据源创建后，物理 H2 库表由本组件初始化。
 */
@Slf4j
@Component
@Order(1)
public class SchemaInitRunner implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) {
        PhysicalSchemaInitializer.initAll();
    }
}
