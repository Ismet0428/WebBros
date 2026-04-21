package edu.fra.uas.berechnung.client;

import edu.fra.uas.berechnung.dto.StudentDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "studenten-service", url = "${app.studenten-service.url}")
public interface StudentClient {
    @GetMapping("/api/students/{matrikelnummer}")
    StudentDTO getStudent(@PathVariable("matrikelnummer") String matrikelnummer, @RequestHeader("X-ROLE") String role);
}