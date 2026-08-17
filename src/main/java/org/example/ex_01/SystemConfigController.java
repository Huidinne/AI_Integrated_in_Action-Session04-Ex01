package org.example.ex_01;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/incident")
public class SystemConfigController {

    private final Environment environment;

    @Value("${spring.application.name}")
    private String applicationName;

    @Value("${spring.ai.openai.chat.options.model}")
    private String llmModel;

    @Value("${spring.ai.openai.base-url}")
    private String baseUrl;

    public SystemConfigController(Environment environment) {
        this.environment = environment;
    }

    @GetMapping("/config")
    public Map<String, Object> getConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("applicationName", applicationName);
        config.put("activeProfiles", environment.getActiveProfiles().length > 0 ? environment.getActiveProfiles() : new String[]{"default"});
        config.put("llmModel", llmModel);
        config.put("baseUrl", baseUrl);
        return config;
    }
}
