package edu.fra.uas.studenten;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients // NEU: Aktiviert die Feign Clients in diesem Service
public class StudentenApplication {

	public static void main(String[] args) {
		SpringApplication.run(StudentenApplication.class, args);
	}
}