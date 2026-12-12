package com.typeracer.typeracer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TyperacerApplication {

	public static void main(String[] args) {
		SpringApplication.run(TyperacerApplication.class, args);
	}

}