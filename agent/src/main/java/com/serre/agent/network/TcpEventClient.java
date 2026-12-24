package com.serre.agent.network;

import com.serre.agent.config.AgentConfig;
import com.serre.common.dto.TcpEvent;
import com.serre.common.dto.TcpResponse;
import com.serre.common.util.JsonUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Thread client TCP : maintient la connexion, envoie l'identification
 * (y compris après redémarrage du serveur) et transmet les événements.
 */
public class TcpEventClient extends Thread {
    private static final long HEARTBEAT_INTERVAL_SEC = 10;
    private static final long RECONNECT_DELAY_MS = 3000;

    private final AgentConfig config;
    private final BlockingQueue<TcpEvent> queue = new LinkedBlockingQueue<>();
    private volatile boolean running = true;
    private volatile boolean communicationCut = false;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public TcpEventClient(AgentConfig config) {
        super("tcp-client-" + config.getSerreId());
        this.config = config;
    }

    public void enqueue(TcpEvent event) {
        if (!communicationCut) {
            queue.offer(event);
        }
    }

    public void setCommunicationCut(boolean cut) {
        this.communicationCut = cut;
        if (cut) {
            closeSocket();
        }
    }

    public boolean isCommunicationCut() {
        return communicationCut;
    }

    public void shutdown() {
        running = false;
        interrupt();
        closeSocket();
    }

    @Override
    public void run() {
        while (running) {
            if (communicationCut) {
                sleepQuietly(500);
                continue;
            }
            try {
                ensureConnectedAndIdentified();
                TcpEvent event = queue.poll(HEARTBEAT_INTERVAL_SEC, TimeUnit.SECONDS);
                if (event == null) {
                    event = TcpEvent.heartbeat(config.getSerreId());
                }
                sendAndReceive(event);
            } catch (InterruptedException e) {
                if (!running) break;
            } catch (IOException e) {
                System.err.println("[TCP] Connexion perdue (" + e.getMessage() + "), reconnexion dans 3s...");
                closeSocket();
                sleepQuietly(RECONNECT_DELAY_MS);
            }
        }
        closeSocket();
    }

    private void ensureConnectedAndIdentified() throws IOException {
        if (socket != null && !socket.isClosed() && socket.isConnected()) {
            return;
        }
        socket = new Socket(config.getServerHost(), config.getTcpPort());
        out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        TcpEvent idEvent = TcpEvent.identification(
                config.getSerreId(), config.getNom(), config.getSite(), config.getSurface());
        TcpResponse response = sendAndReceive(idEvent);
        if (response != null && response.getThresholds() != null) {
            config.setThresholds(response.getThresholds());
        }
        System.out.println("[TCP] Identifié auprès du serveur : " + config.getSerreId());
    }

    private TcpResponse sendAndReceive(TcpEvent event) throws IOException {
        out.println(JsonUtil.toJson(event));
        String line = in.readLine();
        if (line == null) {
            throw new IOException("Serveur fermé");
        }
        return JsonUtil.fromJson(line, TcpResponse.class);
    }

    private void closeSocket() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
        } finally {
            socket = null;
            out = null;
            in = null;
        }
    }

    private void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }
}
