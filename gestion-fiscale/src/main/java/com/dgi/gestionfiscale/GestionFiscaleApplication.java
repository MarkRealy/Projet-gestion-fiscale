package com.dgi.gestionfiscale;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class GestionFiscaleApplication {

	public static void main(String[] args) {
		SpringApplication.run(GestionFiscaleApplication.class, args);
	}

}
