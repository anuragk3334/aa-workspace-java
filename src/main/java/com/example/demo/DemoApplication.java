
package com.example.demo;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        // PostgreSQL rejects the legacy JVM alias "Asia/Calcutta"; pin the modern
        // IANA id so the JDBC driver sends a TimeZone the server accepts.
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        SpringApplication.run(DemoApplication.class, args);
    }

}