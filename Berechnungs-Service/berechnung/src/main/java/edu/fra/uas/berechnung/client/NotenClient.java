package edu.fra.uas.berechnung.client;

import edu.fra.uas.berechnung.dto.NoteDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import java.util.List;

@FeignClient(name = "noten-service", url = "${app.noten-service.url}")
public interface NotenClient {
    @GetMapping("/api/noten")
    List<NoteDTO> getAllNoten(@RequestHeader("X-ROLE") String role);
}