package com.serre.common.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Mesure implements Serializable {
    private static final long serialVersionUID = 1L;

    private String serreId;
    private double temperature;
    private double humiditeAir;
    private double humiditeSol;
    private LocalDateTime timestamp;

    public Mesure() {
    }

    public Mesure(String serreId, double temperature, double humiditeAir, double humiditeSol, LocalDateTime timestamp) {
        this.serreId = serreId;
        this.temperature = temperature;
        this.humiditeAir = humiditeAir;
        this.humiditeSol = humiditeSol;
        this.timestamp = timestamp;
    }

    public String getSerreId() { return serreId; }
    public void setSerreId(String serreId) { this.serreId = serreId; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public double getHumiditeAir() { return humiditeAir; }
    public void setHumiditeAir(double humiditeAir) { this.humiditeAir = humiditeAir; }

    public double getHumiditeSol() { return humiditeSol; }
    public void setHumiditeSol(double humiditeSol) { this.humiditeSol = humiditeSol; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
