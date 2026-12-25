package com.serre.server.rest;

import com.serre.common.model.ThresholdConfig;
import com.serre.server.service.ThresholdService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/thresholds")
public class ThresholdController {
    private final ThresholdService thresholdService;

    public ThresholdController(ThresholdService thresholdService) {
        this.thresholdService = thresholdService;
    }

    @GetMapping
    public ThresholdConfig getThresholds() {
        return thresholdService.getThresholds();
    }

    @PutMapping
    public ThresholdConfig updateThresholds(@RequestBody ThresholdConfig updated) {
        thresholdService.updateThresholds(updated);
        return thresholdService.getThresholds();
    }
}
