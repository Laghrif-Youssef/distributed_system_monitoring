package com.serre.common.model;

import java.io.Serializable;

public class ThresholdConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    private double tempMin = 10.0;
    private double tempMax = 32.0;
    private double humiditeAirMin = 35.0;
    private double humiditeAirMax = 85.0;
    private double humiditeSolMin = 25.0;
    private double humiditeSolMax = 80.0;

    public ThresholdConfig() {
    }

    public ThresholdConfig(double tempMin, double tempMax,
                           double humiditeAirMin, double humiditeAirMax,
                           double humiditeSolMin, double humiditeSolMax) {
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.humiditeAirMin = humiditeAirMin;
        this.humiditeAirMax = humiditeAirMax;
        this.humiditeSolMin = humiditeSolMin;
        this.humiditeSolMax = humiditeSolMax;
    }

    public double getTempMin() { return tempMin; }
    public void setTempMin(double tempMin) { this.tempMin = tempMin; }

    public double getTempMax() { return tempMax; }
    public void setTempMax(double tempMax) { this.tempMax = tempMax; }

    public double getHumiditeAirMin() { return humiditeAirMin; }
    public void setHumiditeAirMin(double humiditeAirMin) { this.humiditeAirMin = humiditeAirMin; }

    public double getHumiditeAirMax() { return humiditeAirMax; }
    public void setHumiditeAirMax(double humiditeAirMax) { this.humiditeAirMax = humiditeAirMax; }

    public double getHumiditeSolMin() { return humiditeSolMin; }
    public void setHumiditeSolMin(double humiditeSolMin) { this.humiditeSolMin = humiditeSolMin; }

    public double getHumiditeSolMax() { return humiditeSolMax; }
    public void setHumiditeSolMax(double humiditeSolMax) { this.humiditeSolMax = humiditeSolMax; }
}
