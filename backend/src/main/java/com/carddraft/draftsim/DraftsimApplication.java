package com.carddraft.draftsim;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DraftsimApplication {

	public static void main(String[] args) {
		SpringApplication.run(DraftsimApplication.class, args);
	}

	@Bean
	CommandLineRunner init(ApplicationContext ctx) {
		return args -> {};
	}
}
