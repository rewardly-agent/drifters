package com.reward.platform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "xoxoday.api")
@Data
public class XoxodayConfig {
    /** Master switch — false routes all calls to the internal DB-backed system. */
    private boolean enabled = false;
    private String baseUrl;
    private String oauthUrl;
    private String clientId;
    private String secret;
    private String accessToken;
}
