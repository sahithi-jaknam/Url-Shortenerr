package com.linkvault.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    /** UrlService asks Spring for a Clock; this tells Spring which one to give. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
