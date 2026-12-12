package com.example.createcustomagentspringboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class CreateCustomAgentSpringbootApplication {

	public static void main(String[] args) {
		SpringApplication.run(CreateCustomAgentSpringbootApplication.class, args);
	}
}
