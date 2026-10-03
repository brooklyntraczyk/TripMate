package __ps_5.group_planner.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Swagger URL: http://coms-3090-044.class.las.iastate.edu:8080/swagger-ui/index.html

@Configuration
public class OpenAIConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Trip Mate API")
                        .version("1.0.0")
                        .description("REST API documentation"));
    }
}
