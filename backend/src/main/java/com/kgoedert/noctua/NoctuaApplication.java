package com.kgoedert.noctua;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class NoctuaApplication {

	public static void main(String[] args) {
		SpringApplication.run(NoctuaApplication.class, args);
	}

}
