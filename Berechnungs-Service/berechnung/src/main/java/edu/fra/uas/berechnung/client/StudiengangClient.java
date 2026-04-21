package edu.fra.uas.berechnung.client;

import edu.fra.uas.berechnung.dto.StudiengangDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "studiengang-service", url = "${app.studiengang-service.url}")
public interface StudiengangClient {
    @GetMapping("/api/studiengaenge/{id}")
    StudiengangDTO getStudiengang(@PathVariable("id") Long id);
}