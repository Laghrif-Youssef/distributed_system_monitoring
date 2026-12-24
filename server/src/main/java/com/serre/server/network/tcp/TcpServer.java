package com.serre.server.network.tcp;

import com.serre.server.config.NetworkConfig;
import com.serre.server.service.SerreService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Serveur TCP multi-clients basé sur ServerSocket et un pool de threads fixe.
 */
@Component
public class TcpServer {
    private static final Logger log = LoggerFactory.getLogger(TcpServer.class);

    private final NetworkConfig config;
    private final SerreService serreService;
    private ServerSocket serverSocket;
    private ExecutorService clientPool;
    private Thread acceptThread;
    private volatile boolean running = true;

    public TcpServer(NetworkConfig config, SerreService serreService) {
        this.config = config;
        this.serreService = serreService;
    }

    @PostConstruct
    public void start() throws IOException {
        serverSocket = new ServerSocket(config.getTcpPort());
        clientPool = Executors.newFixedThreadPool(config.getTcpPoolSize());
        acceptThread = new Thread(this::acceptLoop, "tcp-accept");
        acceptThread.start();
        log.info("[TCP] Serveur démarré sur le port {}", getLocalPort());
    }

    public int getLocalPort() {
        return serverSocket != null ? serverSocket.getLocalPort() : config.getTcpPort();
    }

    private void acceptLoop() {
        while (running) {
            try {
                Socket client = serverSocket.accept();
                clientPool.submit(new TcpClientHandler(client, serreService));
            } catch (SocketException e) {
                if (!running) break;
                log.error("[TCP] Erreur accept : {}", e.getMessage());
            } catch (IOException e) {
                log.error("[TCP] Erreur I/O accept : {}", e.getMessage());
            }
        }
    }

    @PreDestroy
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
        }
        if (acceptThread != null) acceptThread.interrupt();
        if (clientPool != null) clientPool.shutdownNow();
    }
}
