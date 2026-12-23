
package com.printelligence.pr_intelligence_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PrIntelligenceBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(PrIntelligenceBackendApplication.class, args);
    }
}
