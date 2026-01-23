package org.example.cimd.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "server.config")
public class ServerConfig {
    private String tokenEndpoint;
    private String jwsAlg;

    public String getTokenEndpoint() {
        return tokenEndpoint;
    }

    public void setTokenEndpoint(String tokenEndpoint) {
        this.tokenEndpoint = tokenEndpoint;
    }

    public String getJwsAlg() {
        return jwsAlg;
    }

    public void setJwsAlg(String jwsAlg) {
        this.jwsAlg = jwsAlg;
    }

}
