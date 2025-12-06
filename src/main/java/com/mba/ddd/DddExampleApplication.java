package com.mba.ddd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class DddExampleApplication {

	public static void main(String[] args) {
		SpringApplication.run(DddExampleApplication.class, args);
	}

}