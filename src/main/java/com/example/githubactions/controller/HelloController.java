package com.example.githubactions.controller;

import java.util.Locale;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    private static final Map<String, String> GREETINGS = Map.of("en", "Hello World!", "es", "¡Hola mundo!");

    @GetMapping(value = "/", produces = "text/plain;charset=UTF-8")
    public ResponseEntity<String> sayHello(@RequestParam(defaultValue = "en") String lang) {
        String greeting = GREETINGS.get(lang.toLowerCase(Locale.ROOT));
        if (greeting == null) {
            return ResponseEntity.badRequest().contentType(MediaType.TEXT_PLAIN).body("Use lang=en or lang=es");
        }
        return ResponseEntity.ok(greeting);
    }
}
