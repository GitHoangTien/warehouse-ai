package com.winmart.warehouseai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WarehouseAiApplication {

    public static void main(String[] args) {

        System.setProperty("user.timezone", "Asia/Ho_Chi_Minh");
        java.util.TimeZone.setDefault(
                java.util.TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        );

        System.out.println("Default TZ = " + java.util.TimeZone.getDefault().getID());

        SpringApplication.run(WarehouseAiApplication.class, args);
    }
}