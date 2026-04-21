package edu.fra.uas.studenten.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Feign weiß durch diese Annotation, welche URL es aufrufen muss
@FeignClient(name = "studiengang-service", url = "${app.studiengang-service.url}")
public interface StudiengangClient {

    // Spring baut den HTTP-Request an GET /api/studiengaenge/{id} vollautomatisch!
    @GetMapping("/api/studiengaenge/{id}")
    String getStudiengangById(@PathVariable("id") Long id);
}