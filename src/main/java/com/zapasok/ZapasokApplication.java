package com.zapasok;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ZapasokApplication {

	public static void main(String[] args) {
		SpringApplication.run(ZapasokApplication.class, args);
	}

	@Bean
	Clock inventoryClock(@Value("${app.inventory.time-zone:Europe/Kyiv}") String zone) {
		return Clock.system(ZoneId.of(zone));
	}
}
