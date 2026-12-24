package com.serre.common.dto;

import com.serre.common.model.ThresholdConfig;

import java.io.Serializable;

public class TcpResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private String status;
    private String message;
    private ThresholdConfig thresholds;

    public TcpResponse() {
    }

    public TcpResponse(String status, String message, ThresholdConfig thresholds) {
        this.status = status;
        this.message = message;
        this.thresholds = thresholds;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public ThresholdConfig getThresholds() { return thresholds; }
    public void setThresholds(ThresholdConfig thresholds) { this.thresholds = thresholds; }
}
