package com.serre.server.rest;

import com.serre.common.dto.StatsDto;
import com.serre.server.service.CsvExportService;
import com.serre.server.service.StatsService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StatsExportController {
    private final StatsService statsService;
    private final CsvExportService csvExportService;

    public StatsExportController(StatsService statsService, CsvExportService csvExportService) {
        this.statsService = statsService;
        this.csvExportService = csvExportService;
    }

    @GetMapping("/stats")
    public StatsDto getStats() {
        return statsService.getStats();
    }

    @GetMapping("/export/mesures")
    public ResponseEntity<String> exportMesures(@RequestParam(required = false) String serreId) {
        return csvResponse("mesures.csv", csvExportService.exportMesuresCsv(serreId));
    }

    @GetMapping("/export/alerts")
    public ResponseEntity<String> exportAlerts() {
        return csvResponse("alerts.csv", csvExportService.exportAlertsCsv());
    }

    @GetMapping("/export/interventions")
    public ResponseEntity<String> exportInterventions() {
        return csvResponse("interventions.csv", csvExportService.exportInterventionsCsv());
    }

    private ResponseEntity<String> csvResponse(String filename, String content) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(content);
    }
}
