package com.example.demo1.configs;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Group Planner API")
                        .version("1.0.0")
                        .description("REST API documentation")
                        .contact(new Contact()
                                .name("API Support")
                                .email("support@example.com")));
    }
}
