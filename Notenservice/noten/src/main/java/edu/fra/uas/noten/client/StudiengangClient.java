package edu.fra.uas.noten.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;

@FeignClient(name = "studiengang-service", url = "${app.studiengang-service.url}")
public interface StudiengangClient {

    @GetMapping("/api/studiengaenge/{id}")
    Map<String, Object> getStudiengangById(@PathVariable("id") Long id);
}