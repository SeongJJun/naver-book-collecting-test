package com.todayreading.naverbook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan(basePackages = "com.todayreading.naverbook.config")
public class NaverBookCollectorApplication {

	public static void main(String[] args) {
		SpringApplication.run(NaverBookCollectorApplication.class, args);
	}

}
