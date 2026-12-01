
package com.akashjadhav.fleetms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FleetmsApplication {

	public static void main(String[] args) {
		SpringApplication.run(FleetmsApplication.class, args);
	}
}
