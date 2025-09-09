package com.nasky.dataclassification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = "com.nasky.dataclassification")
public class DataclassificationApplication {

	public static void main(String[] args) {

		SpringApplication.run(DataclassificationApplication.class, args);
	}

}
