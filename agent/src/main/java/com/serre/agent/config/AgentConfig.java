package com.serre.agent.config;

import com.serre.common.model.ThresholdConfig;

public class AgentConfig {
    private final String serreId;
    private final String nom;
    private final String site;
    private final double surface;
    private final String serverHost;
    private final int udpPort;
    private final int tcpPort;
    private final long udpIntervalMs;
    private final long simulationIntervalMs;
    private final int controlPort;
    private volatile String scenario;
    private volatile ThresholdConfig thresholds;

    public AgentConfig(String serreId, String nom, String site, double surface,
                       String serverHost, int udpPort, int tcpPort,
                       long udpIntervalMs, long simulationIntervalMs,
                       int controlPort, String scenario, ThresholdConfig thresholds) {
        this.serreId = serreId;
        this.nom = nom;
        this.site = site;
        this.surface = surface;
        this.serverHost = serverHost;
        this.udpPort = udpPort;
        this.tcpPort = tcpPort;
        this.udpIntervalMs = udpIntervalMs;
        this.simulationIntervalMs = simulationIntervalMs;
        this.controlPort = controlPort;
        this.scenario = scenario;
        this.thresholds = thresholds;
    }

    public static AgentConfig fromEnv() {
        ThresholdConfig thresholds = new ThresholdConfig(
                getDouble("THRESHOLD_TEMP_MIN", 10.0),
                getDouble("THRESHOLD_TEMP_MAX", 32.0),
                getDouble("THRESHOLD_HUM_AIR_MIN", 35.0),
                getDouble("THRESHOLD_HUM_AIR_MAX", 85.0),
                getDouble("THRESHOLD_HUM_SOL_MIN", 25.0),
                getDouble("THRESHOLD_HUM_SOL_MAX", 80.0)
        );
        return new AgentConfig(
                getStr("SERRE_ID", "SERRE_01"),
                getStr("SERRE_NOM", "Serre Tomates"),
                getStr("SERRE_SITE", "Site Nord"),
                getDouble("SERRE_SURFACE", 450.0),
                getStr("SERVER_HOST", "localhost"),
                getInt("UDP_PORT", 9876),
                getInt("TCP_PORT", 9877),
                getLong("UDP_INTERVAL_MS", 3000),
                getLong("SIMULATION_INTERVAL_MS", 2000),
                getInt("AGENT_CONTROL_PORT", 8091),
                getStr("SIMULATION_SCENARIO", "NORMAL"),
                thresholds
        );
    }

    private static String getStr(String key, String def) {
        String val = System.getenv(key);
        return (val != null && !val.isBlank()) ? val : def;
    }

    private static int getInt(String key, int def) {
        String val = System.getenv(key);
        return (val != null && !val.isBlank()) ? Integer.parseInt(val) : def;
    }

    private static long getLong(String key, long def) {
        String val = System.getenv(key);
        return (val != null && !val.isBlank()) ? Long.parseLong(val) : def;
    }

    private static double getDouble(String key, double def) {
        String val = System.getenv(key);
        return (val != null && !val.isBlank()) ? Double.parseDouble(val) : def;
    }

    public String getSerreId() { return serreId; }
    public String getNom() { return nom; }
    public String getSite() { return site; }
    public double getSurface() { return surface; }
    public String getServerHost() { return serverHost; }
    public int getUdpPort() { return udpPort; }
    public int getTcpPort() { return tcpPort; }
    public long getUdpIntervalMs() { return udpIntervalMs; }
    public long getSimulationIntervalMs() { return simulationIntervalMs; }
    public int getControlPort() { return controlPort; }
    public String getScenario() { return scenario; }
    public void setScenario(String scenario) { this.scenario = scenario; }
    public ThresholdConfig getThresholds() { return thresholds; }
    public void setThresholds(ThresholdConfig thresholds) { this.thresholds = thresholds; }
}
