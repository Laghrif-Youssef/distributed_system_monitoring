package com.serre.agent.network;

import com.serre.agent.config.AgentConfig;
import com.serre.agent.simulation.SensorSimulatorThread;
import com.serre.common.model.Mesure;
import com.serre.common.util.JsonUtil;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * Thread d'envoi périodique des mesures via UDP (DatagramSocket).
 */
public class UdpSenderThread extends Thread {
    private final AgentConfig config;
    private final SensorSimulatorThread simulator;
    private volatile boolean running = true;
    private volatile boolean communicationCut = false;

    public UdpSenderThread(AgentConfig config, SensorSimulatorThread simulator) {
        super("udp-sender-" + config.getSerreId());
        this.config = config;
        this.simulator = simulator;
    }

    public void setCommunicationCut(boolean cut) {
        this.communicationCut = cut;
    }

    public void shutdown() {
        running = false;
        interrupt();
    }

    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress address = InetAddress.getByName(config.getServerHost());
            while (running) {
                if (!communicationCut) {
                    Mesure mesure = simulator.getLatestMesure();
                    if (mesure != null) {
                        byte[] payload = JsonUtil.toJson(mesure).getBytes(StandardCharsets.UTF_8);
                        DatagramPacket packet = new DatagramPacket(payload, payload.length, address, config.getUdpPort());
                        socket.send(packet);
                    }
                }
                Thread.sleep(config.getUdpIntervalMs());
            }
        } catch (InterruptedException e) {
            // Arrêt normal
        } catch (Exception e) {
            System.err.println("[UDP] Erreur d'envoi : " + e.getMessage());
        }
    }
}
