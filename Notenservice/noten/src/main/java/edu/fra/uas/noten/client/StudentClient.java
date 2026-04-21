package edu.fra.uas.noten.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import java.util.Map;

@FeignClient(name = "studenten-service", url = "${app.studenten-service.url}")
public interface StudentClient {

    @GetMapping("/api/students/{matrikelnummer}")
    Map<String, Object> getStudentByMatrikelnummer(
            @PathVariable("matrikelnummer") String matrikelnummer,
            @RequestHeader("X-ROLE") String role // Header dynamisch mitsenden!
    );
}