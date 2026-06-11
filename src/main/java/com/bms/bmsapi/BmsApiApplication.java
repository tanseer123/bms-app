package com.bms.bmsapi;

import java.util.Arrays;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.ConfigurableApplicationContext;

import jakarta.annotation.PostConstruct;

@SpringBootApplication(scanBasePackages = {"com.bms"})
public class BmsApiApplication extends SpringBootServletInitializer{

	public static void main(String[] args) {
		build(new SpringApplicationBuilder()).run(args);
    }

	private static SpringApplicationBuilder build(SpringApplicationBuilder builder) {
		return builder.properties("spring.config.name:bms-api")
				.sources(BmsApiApplication.class);
	}
	
	protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
		return build(builder);
	}
	@PostConstruct
	public void init() {
	    System.out.println("ServiceReportController initialized");
	}

	
}
