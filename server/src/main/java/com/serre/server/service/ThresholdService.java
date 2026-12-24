package com.serre.server.service;

import com.serre.common.model.ThresholdConfig;
import org.springframework.stereotype.Service;

@Service
public class ThresholdService {
    private volatile ThresholdConfig current;

    public ThresholdService(ThresholdConfig initialConfig) {
        this.current = initialConfig;
    }

    public ThresholdConfig getThresholds() {
        return current;
    }

    public void updateThresholds(ThresholdConfig updated) {
        if (updated != null) {
            this.current = updated;
        }
    }
}
