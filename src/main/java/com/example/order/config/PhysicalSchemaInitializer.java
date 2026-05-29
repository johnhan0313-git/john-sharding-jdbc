package com.example.order.config;

import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

@Slf4j
public final class PhysicalSchemaInitializer {

    private static final String H2_BASE = "jdbc:h2:mem:%s;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE";

    private PhysicalSchemaInitializer() {
    }

    public static void initAll() {
        try {
            initOrderDb("ds_order_0");
            initOrderDb("ds_order_1");
            initBuyerDb("ds_buyer_0");
            initBuyerDb("ds_buyer_1");
            initSellerDb("ds_seller_0");
            initSellerDb("ds_seller_1");
            log.info("physical H2 schemas initialized");
        } catch (Exception e) {
            throw new IllegalStateException("init schema failed", e);
        }
    }

    private static void initOrderDb(String dbName) throws Exception {
        try (Connection conn = DriverManager.getConnection(H2_BASE.formatted(dbName), "sa", "");
             Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS order_main_0 (
                      order_id BIGINT PRIMARY KEY,
                      buyer_id BIGINT NOT NULL,
                      seller_id BIGINT NOT NULL,
                      status VARCHAR(32) NOT NULL,
                      amount DECIMAL(18,2) NOT NULL,
                      item_title VARCHAR(256),
                      item_pic VARCHAR(512),
                      detail_json CLOB,
                      storage_tier VARCHAR(16) NOT NULL,
                      create_time TIMESTAMP NOT NULL,
                      update_time TIMESTAMP NOT NULL
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS order_main_1 (
                      order_id BIGINT PRIMARY KEY,
                      buyer_id BIGINT NOT NULL,
                      seller_id BIGINT NOT NULL,
                      status VARCHAR(32) NOT NULL,
                      amount DECIMAL(18,2) NOT NULL,
                      item_title VARCHAR(256),
                      item_pic VARCHAR(512),
                      detail_json CLOB,
                      storage_tier VARCHAR(16) NOT NULL,
                      create_time TIMESTAMP NOT NULL,
                      update_time TIMESTAMP NOT NULL
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS order_route_0 (
                      order_id BIGINT PRIMARY KEY,
                      buyer_id BIGINT NOT NULL,
                      seller_id BIGINT NOT NULL,
                      storage_tier VARCHAR(16) NOT NULL,
                      main_loc VARCHAR(128),
                      cold_uri VARCHAR(512),
                      updated_at TIMESTAMP NOT NULL
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS order_route_1 (
                      order_id BIGINT PRIMARY KEY,
                      buyer_id BIGINT NOT NULL,
                      seller_id BIGINT NOT NULL,
                      storage_tier VARCHAR(16) NOT NULL,
                      main_loc VARCHAR(128),
                      cold_uri VARCHAR(512),
                      updated_at TIMESTAMP NOT NULL
                    )
                    """);
        }
    }

    private static void initBuyerDb(String dbName) throws Exception {
        try (Connection conn = DriverManager.getConnection(H2_BASE.formatted(dbName), "sa", "");
             Statement stmt = conn.createStatement()) {
            for (int i = 0; i < 2; i++) {
                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS buyer_order_index_%d (
                          buyer_id BIGINT NOT NULL,
                          order_id BIGINT NOT NULL,
                          status VARCHAR(32) NOT NULL,
                          item_title VARCHAR(256),
                          item_pic VARCHAR(512),
                          total_amount DECIMAL(18,2),
                          index_tier VARCHAR(16) NOT NULL,
                          create_time TIMESTAMP NOT NULL,
                          PRIMARY KEY (buyer_id, order_id)
                        )
                        """.formatted(i));
            }
        }
    }

    private static void initSellerDb(String dbName) throws Exception {
        try (Connection conn = DriverManager.getConnection(H2_BASE.formatted(dbName), "sa", "");
             Statement stmt = conn.createStatement()) {
            for (int i = 0; i < 2; i++) {
                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS seller_order_index_%d (
                          seller_id BIGINT NOT NULL,
                          order_id BIGINT NOT NULL,
                          buyer_id BIGINT NOT NULL,
                          status VARCHAR(32) NOT NULL,
                          total_amount DECIMAL(18,2),
                          index_tier VARCHAR(16) NOT NULL,
                          pay_time TIMESTAMP,
                          PRIMARY KEY (seller_id, order_id)
                        )
                        """.formatted(i));
            }
        }
    }
}
