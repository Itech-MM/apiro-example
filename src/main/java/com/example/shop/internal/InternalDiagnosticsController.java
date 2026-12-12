package com.example.shop.internal;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal")
public class InternalDiagnosticsController {

    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("internal", "pong");
    }
}
