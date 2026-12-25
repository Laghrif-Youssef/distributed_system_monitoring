package com.serre.server.rest;

import com.serre.common.model.Equipe;
import com.serre.common.model.Intervention;
import com.serre.common.model.Ressource;
import com.serre.server.service.InterventionService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interventions")
public class InterventionController {
    private final InterventionService interventionService;

    public InterventionController(InterventionService interventionService) {
        this.interventionService = interventionService;
    }

    @GetMapping
    public List<Intervention> getAll(@RequestParam(required = false) String serreId) {
        return serreId != null ? interventionService.getBySerre(serreId) : interventionService.getAll();
    }

    @GetMapping("/equipes")
    public List<Equipe> getEquipes() {
        return interventionService.getEquipes();
    }

    @GetMapping("/ressources")
    public List<Ressource> getRessources() {
        return interventionService.getRessources();
    }

    @PostMapping
    public Intervention create(@RequestBody Map<String, String> body) {
        return interventionService.create(
                body.get("serreId"),
                body.get("titre"),
                body.get("description"));
    }

    @PostMapping("/{id}/assign")
    public Intervention assign(@PathVariable String id, @RequestBody Map<String, String> body) {
        return interventionService.assign(id, body.get("equipeId"), body.get("ressourceId"));
    }

    @PostMapping("/{id}/start")
    public Intervention start(@PathVariable String id,
                              @RequestBody(required = false) Map<String, String> body,
                              Authentication auth) {
        String tech = (body != null && body.get("technicien") != null)
                ? body.get("technicien") : auth.getName();
        return interventionService.start(id, tech);
    }

    @PostMapping("/{id}/close")
    public Intervention close(@PathVariable String id, @RequestBody(required = false) Map<String, String> body) {
        String comment = body != null ? body.getOrDefault("commentaire", "") : "";
        return interventionService.close(id, comment);
    }
}
