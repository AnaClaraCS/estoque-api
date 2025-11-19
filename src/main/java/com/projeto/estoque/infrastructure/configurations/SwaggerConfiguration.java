package com.projeto.estoque.infrastructure.configurations;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfiguration {
	
	@Bean
	OpenAPI customOpenAPI() {
		return new OpenAPI()
			.info(new Info()
			.title("Estoque API")
			.version("v1")
			.description("Documentação da API de Estoque - Gerenciamento de Produtos e Fornecedores")
			.contact(new Contact()
			.name("Ana Souza")
			.email("ana.souza@sgp.uerj.br")));
		}
}