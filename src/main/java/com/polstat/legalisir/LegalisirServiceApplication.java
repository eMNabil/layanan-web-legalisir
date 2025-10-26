package com.polstat.legalisir;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.polstat.legalisir.storage.StorageProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(StorageProperties.class)
public class LegalisirServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LegalisirServiceApplication.class, args);
    }

}
