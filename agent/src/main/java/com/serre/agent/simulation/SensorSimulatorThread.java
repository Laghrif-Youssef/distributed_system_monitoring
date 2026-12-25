package com.serre.agent.simulation;

import com.serre.agent.config.AgentConfig;
import com.serre.agent.network.TcpEventClient;
import com.serre.common.dto.TcpEvent;
import com.serre.common.model.Mesure;
import com.serre.common.model.SensorType;
import com.serre.common.model.TcpEventType;
import com.serre.common.model.ThresholdConfig;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread de simulation des capteurs : fait évoluer température, humidité de l'air
 * et humidité du sol selon le scénario configuré et détecte les franchissements de seuils.
 */
public class SensorSimulatorThread extends Thread {
    private final AgentConfig config;
    private final TcpEventClient tcpClient;
    private final Random random = new Random();
    private final Map<SensorType, Boolean> faultySensors = new ConcurrentHashMap<>();
    private final Map<SensorType, Boolean> activeAlerts = new EnumMap<>(SensorType.class);

    private volatile Mesure latestMesure;
    private volatile boolean running = true;

    private double temp = 22.0;
    private double humAir = 60.0;
    private double humSol = 50.0;

    public SensorSimulatorThread(AgentConfig config, TcpEventClient tcpClient) {
        super("simulator-" + config.getSerreId());
        this.config = config;
        this.tcpClient = tcpClient;
        for (SensorType type : SensorType.values()) {
            activeAlerts.put(type, false);
            faultySensors.put(type, false);
        }
    }

    public Mesure getLatestMesure() {
        return latestMesure;
    }

    public void triggerFault(SensorType sensor) {
        faultySensors.put(sensor, true);
        TcpEvent event = new TcpEvent();
        event.setType(TcpEventType.CAPTEUR_DEFAILLANT);
        event.setSerreId(config.getSerreId());
        event.setCapteur(sensor);
        event.setMessage("Panne simulée sur capteur " + sensor);
        tcpClient.enqueue(event);
    }

    public void restoreSensor(SensorType sensor) {
        faultySensors.put(sensor, false);
        TcpEvent event = new TcpEvent();
        event.setType(TcpEventType.RETOUR_NORMAL);
        event.setSerreId(config.getSerreId());
        event.setCapteur(sensor);
        event.setMessage("Capteur " + sensor + " restauré");
        tcpClient.enqueue(event);
    }

    public void shutdown() {
        running = false;
        interrupt();
    }

    @Override
    public void run() {
        while (running) {
            stepSimulation();
            try {
                Thread.sleep(config.getSimulationIntervalMs());
            } catch (InterruptedException e) {
                if (!running) break;
            }
        }
    }

    private void stepSimulation() {
        String scenario = config.getScenario().toUpperCase();
        switch (scenario) {
            case "CANICULE" -> {
                temp = moveTowards(temp, 38.0, 0.25, 1.6, 33.0, 42.0);
                humAir = moveTowards(humAir, 26.0, 0.25, 3.0, 20.0, 34.0);
                humSol = moveTowards(humSol, 22.0, 0.25, 2.5, 15.0, 30.0);
            }
            case "SECHERESSE" -> {
                temp = moveTowards(temp, 31.0, 0.25, 1.4, 27.0, 35.0);
                humAir = moveTowards(humAir, 24.0, 0.25, 3.0, 18.0, 32.0);
                humSol = moveTowards(humSol, 16.0, 0.25, 2.5, 10.0, 24.0);
            }
            default -> {
                temp = moveTowards(temp, 22.5, 0.25, 1.4, 18.0, 27.0);
                humAir = moveTowards(humAir, 60.0, 0.25, 3.0, 48.0, 72.0);
                humSol = moveTowards(humSol, 52.0, 0.25, 2.5, 40.0, 65.0);
            }
        }

        double reportedTemp = Boolean.TRUE.equals(faultySensors.get(SensorType.TEMPERATURE)) ? Double.NaN : round1(temp);
        double reportedAir = Boolean.TRUE.equals(faultySensors.get(SensorType.HUMIDITE_AIR)) ? Double.NaN : round1(humAir);
        double reportedSol = Boolean.TRUE.equals(faultySensors.get(SensorType.HUMIDITE_SOL)) ? Double.NaN : round1(humSol);

        latestMesure = new Mesure(config.getSerreId(), reportedTemp, reportedAir, reportedSol, LocalDateTime.now());

        ThresholdConfig t = config.getThresholds();
        checkThreshold(SensorType.TEMPERATURE, reportedTemp, t.getTempMin(), t.getTempMax());
        checkThreshold(SensorType.HUMIDITE_AIR, reportedAir, t.getHumiditeAirMin(), t.getHumiditeAirMax());
        checkThreshold(SensorType.HUMIDITE_SOL, reportedSol, t.getHumiditeSolMin(), t.getHumiditeSolMax());
    }

    private void checkThreshold(SensorType sensor, double value, double min, double max) {
        if (Double.isNaN(value)) return;
        boolean outOfRange = value < min || value > max;
        boolean wasAlert = Boolean.TRUE.equals(activeAlerts.get(sensor));

        if (outOfRange && !wasAlert) {
            activeAlerts.put(sensor, true);
            TcpEvent event = new TcpEvent();
            event.setType(TcpEventType.DEPASSEMENT_SEUIL);
            event.setSerreId(config.getSerreId());
            event.setCapteur(sensor);
            event.setValeur(value);
            event.setSeuil(value > max ? max : min);
            event.setMessage(sensor + " hors plage (" + value + ")");
            tcpClient.enqueue(event);
        } else if (!outOfRange && wasAlert) {
            activeAlerts.put(sensor, false);
            TcpEvent event = new TcpEvent();
            event.setType(TcpEventType.RETOUR_NORMAL);
            event.setSerreId(config.getSerreId());
            event.setCapteur(sensor);
            event.setValeur(value);
            event.setMessage(sensor + " revenu à la normale (" + value + ")");
            tcpClient.enqueue(event);
        }
    }

    private double moveTowards(double current, double target, double step, double jitter, double min, double max) {
        double delta = (target - current) * step + (random.nextDouble() - 0.5) * jitter;
        return clamp(current + delta, min, max);
    }

    private double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }

    private double round1(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
