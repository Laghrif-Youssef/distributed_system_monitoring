package com.serre.agent.control;

import com.serre.agent.config.AgentConfig;
import com.serre.agent.network.TcpEventClient;
import com.serre.agent.network.UdpSenderThread;
import com.serre.agent.simulation.SensorSimulatorThread;
import com.serre.common.model.SensorType;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Petit serveur HTTP JDK pour déclencher pannes capteur, coupures réseau
 * et scénarios depuis l'hôte ou Docker.
 */
public class AgentControlHttpServer {
    private final HttpServer server;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public AgentControlHttpServer(AgentConfig config,
                                  SensorSimulatorThread simulator,
                                  UdpSenderThread udpSender,
                                  TcpEventClient tcpClient) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(config.getControlPort()), 0);

        server.createContext("/control/fault", ex -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            SensorType sensor = SensorType.valueOf(q.getOrDefault("sensor", "TEMPERATURE").toUpperCase());
            simulator.triggerFault(sensor);
            respond(ex, 200, "Panne déclenchée sur " + sensor);
        });

        server.createContext("/control/restore", ex -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            SensorType sensor = SensorType.valueOf(q.getOrDefault("sensor", "TEMPERATURE").toUpperCase());
            simulator.restoreSensor(sensor);
            respond(ex, 200, "Capteur restauré : " + sensor);
        });

        server.createContext("/control/disconnect", ex -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            udpSender.setCommunicationCut(true);
            tcpClient.setCommunicationCut(true);
            String secStr = q.get("seconds");
            if (secStr != null) {
                long seconds = Long.parseLong(secStr);
                scheduler.schedule(() -> {
                    udpSender.setCommunicationCut(false);
                    tcpClient.setCommunicationCut(false);
                }, seconds, TimeUnit.SECONDS);
                respond(ex, 200, "Coupure simulée pendant " + seconds + "s");
            } else {
                respond(ex, 200, "Coupure simulée (illimitée)");
            }
        });

        server.createContext("/control/reconnect", ex -> {
            udpSender.setCommunicationCut(false);
            tcpClient.setCommunicationCut(false);
            respond(ex, 200, "Communication rétablie");
        });

        server.createContext("/control/scenario", ex -> {
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            String name = q.getOrDefault("name", "NORMAL").toUpperCase();
            config.setScenario(name);
            respond(ex, 200, "Scénario actif : " + name);
        });
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
        scheduler.shutdownNow();
    }

    private void respond(HttpExchange ex, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isBlank()) return map;
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(kv[0], kv[1]);
            }
        }
        return map;
    }
}
