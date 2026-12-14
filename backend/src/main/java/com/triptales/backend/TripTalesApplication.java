package com.triptales.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

@SpringBootApplication
public class TripTalesApplication {

    public static void main(String[] args) {
        // Ensure upload directory exists
        File uploadFolder = new File("uploads");
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        SpringApplication.run(TripTalesApplication.class, args);
    }
}
