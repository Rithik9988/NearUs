
package com.nearus.nearus_api.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import com.nearus.nearus_api.dto.HealthResponse;


@Service
public class HealthService {

    public HealthResponse getStatus() {
        return new HealthResponse("NearUs","Backend is running sirr");
        
    }
}
