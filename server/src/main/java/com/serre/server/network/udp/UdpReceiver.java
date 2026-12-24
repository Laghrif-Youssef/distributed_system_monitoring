package com.serre.server.network.udp;

import com.serre.common.model.Mesure;
import com.serre.common.util.JsonUtil;
import com.serre.server.config.NetworkConfig;
import com.serre.server.service.SerreService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

/**
 * Récepteur UDP (DatagramSocket) recevant les mesures JSON envoyées par les agents.
 */
@Component
public class UdpReceiver {
    private static final Logger log = LoggerFactory.getLogger(UdpReceiver.class);

    private final NetworkConfig config;
    private final SerreService serreService;
    private DatagramSocket socket;
    private Thread receiverThread;
    private volatile boolean running = true;

    public UdpReceiver(NetworkConfig config, SerreService serreService) {
        this.config = config;
        this.serreService = serreService;
    }

    @PostConstruct
    public void start() throws SocketException {
        socket = new DatagramSocket(config.getUdpPort());
        receiverThread = new Thread(this::listen, "udp-receiver");
        receiverThread.start();
        log.info("[UDP] Récepteur démarré sur le port {}", getLocalPort());
    }

    public int getLocalPort() {
        return socket != null ? socket.getLocalPort() : config.getUdpPort();
    }

    private void listen() {
        byte[] buffer = new byte[4096];
        while (running) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                String json = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                Mesure mesure = JsonUtil.fromJson(json, Mesure.class);
                serreService.handleMesure(mesure);
            } catch (SocketException e) {
                if (!running) break;
                log.error("[UDP] Erreur socket : {}", e.getMessage());
            } catch (Exception e) {
                log.error("[UDP] Erreur traitement paquet : {}", e.getMessage());
            }
        }
    }

    @PreDestroy
    public void stop() {
        running = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        if (receiverThread != null) {
            receiverThread.interrupt();
        }
    }
}
