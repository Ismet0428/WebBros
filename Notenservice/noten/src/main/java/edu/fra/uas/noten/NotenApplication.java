package edu.fra.uas.noten;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients // WICHTIG: Aktiviert Feign!
public class NotenApplication {
	public static void main(String[] args) {
		SpringApplication.run(NotenApplication.class, args);
	}
}