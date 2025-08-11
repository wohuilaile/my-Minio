package com.example.myminio;

import com.example.myminio.config.FileProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(FileProperties.class)
public class MyMinioApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyMinioApplication.class, args);
    }

}
