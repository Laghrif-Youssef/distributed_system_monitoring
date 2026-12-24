package com.serre.server.network.tcp;

import com.serre.common.dto.TcpEvent;
import com.serre.common.dto.TcpResponse;
import com.serre.common.util.JsonUtil;
import com.serre.server.service.SerreService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Gestionnaire d'une connexion client TCP dans le pool de threads du serveur.
 */
public class TcpClientHandler implements Runnable {
    private static final Logger log = LoggerFactory.getLogger(TcpClientHandler.class);

    private final Socket socket;
    private final SerreService serreService;

    public TcpClientHandler(Socket socket, SerreService serreService) {
        this.socket = socket;
        this.serreService = serreService;
    }

    @Override
    public void run() {
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) {

            String line;
            while ((line = in.readLine()) != null) {
                TcpEvent event = JsonUtil.fromJson(line, TcpEvent.class);
                TcpResponse response = serreService.handleTcpEvent(event);
                out.println(JsonUtil.toJson(response));
            }
        } catch (IOException e) {
            log.debug("[TCP] Connexion client fermée : {}", e.getMessage());
        } catch (Exception e) {
            log.error("[TCP] Erreur traitement client : {}", e.getMessage());
        }
    }
}
