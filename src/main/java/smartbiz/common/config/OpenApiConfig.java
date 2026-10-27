package smartbiz.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI smartBizOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Smart-Biz API")
                .description("ERP for small business management: customers, products, inventory, "
                        + "suppliers, purchases, sales, invoices, payments, expenses, employees "
                        + "and reports.")
                .version("v1"));
    }
}