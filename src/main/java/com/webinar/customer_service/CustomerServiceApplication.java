package com.webinar.customer_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
		info = @Info(
				title = "User service microservice REST API Documentation",
				description = "User-service API for managing user data",
				version = "v1.0",
				contact = @Contact(
						name = "Johan",
						email = "johan@gmail.com",
						url = "https://johanworks.com"
				)
		)
)
@SpringBootApplication
public class CustomerServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CustomerServiceApplication.class, args);
	}

}
