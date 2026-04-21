package edu.fra.uas.berechnung;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients // WICHTIG: Aktiviert Feign!
public class BerechnungApplication {
	public static void main(String[] args) {
		SpringApplication.run(BerechnungApplication.class, args);
	}
}