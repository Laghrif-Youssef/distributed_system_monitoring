package com.serre.server.rest;

import com.serre.common.model.Mesure;
import com.serre.common.model.Serre;
import com.serre.common.model.SerreStatus;
import com.serre.server.service.SerreService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/serres")
public class SerreController {
    private final SerreService serreService;

    public SerreController(SerreService serreService) {
        this.serreService = serreService;
    }

    @GetMapping
    public List<Serre> getSerres(
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String site,
            @RequestParam(required = false) SerreStatus statut) {
        return serreService.getAllSerres().stream()
                .filter(s -> id == null || id.isBlank() || s.getId().toLowerCase().contains(id.toLowerCase()))
                .filter(s -> site == null || site.isBlank() || (s.getSite() != null && s.getSite().toLowerCase().contains(site.toLowerCase())))
                .filter(s -> statut == null || s.getStatut() == statut)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Serre> getSerre(@PathVariable String id) {
        return serreService.getSerre(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/mesures")
    public List<Mesure> getMesuresBySerre(@PathVariable String id) {
        return serreService.getMesureHistory(id);
    }

    @GetMapping("/mesures")
    public List<Mesure> getAllMesures() {
        return serreService.getMesureHistory(null);
    }
}
