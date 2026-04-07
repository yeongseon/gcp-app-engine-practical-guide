package com.example.appengine;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @RestController
    static class AppController {

        @GetMapping("/")
        public Map<String, String> index() {
            Map<String, String> response = metadata();
            response.put("message", "Hello from the App Engine Java reference app.");
            return response;
        }

        @GetMapping("/healthz")
        public Map<String, String> healthz() {
            Map<String, String> response = metadata();
            response.put("status", "ok");
            return response;
        }

        private Map<String, String> metadata() {
            Map<String, String> response = new LinkedHashMap<>();
            response.put("project", env("GOOGLE_CLOUD_PROJECT", "unknown"));
            response.put("service", env("GAE_SERVICE", "default"));
            response.put("version", env("GAE_VERSION", "unknown"));
            response.put("instance", env("GAE_INSTANCE", "unknown"));
            response.put("environment", env("APP_ENV", "development"));
            return response;
        }

        private String env(String key, String fallback) {
            String value = System.getenv(key);
            return value == null || value.isBlank() ? fallback : value;
        }
    }
}
