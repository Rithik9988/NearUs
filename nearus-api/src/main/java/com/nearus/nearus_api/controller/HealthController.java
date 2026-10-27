
package com.nearus.nearus_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nearus.nearus_api.service.HealthService;

import java.util.Map;
import com.nearus.nearus_api.dto.HealthResponse;
@RestController
public class HealthController {
    public HealthResponse healthResponse;
    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping("/api/v1/hello")
    public HealthResponse hello() {
        return healthService.getStatus();
    }
}
