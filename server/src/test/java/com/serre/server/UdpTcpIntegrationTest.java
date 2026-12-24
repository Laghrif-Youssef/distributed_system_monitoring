package com.serre.server;

import com.serre.common.dto.TcpEvent;
import com.serre.common.dto.TcpResponse;
import com.serre.common.model.Mesure;
import com.serre.common.model.Serre;
import com.serre.common.model.SerreStatus;
import com.serre.common.model.ThresholdConfig;
import com.serre.common.util.JsonUtil;
import com.serre.server.config.NetworkConfig;
import com.serre.server.network.tcp.TcpServer;
import com.serre.server.network.udp.UdpReceiver;
import com.serre.server.repository.SerreRepository;
import com.serre.server.service.SerreService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "serre.udp.port=0",
        "serre.tcp.port=0",
        "serre.rmi.registry-port=0",
        "serre.rmi.object-port=0"
})
class UdpTcpIntegrationTest {

    @Autowired
    private UdpReceiver udpReceiver;

    @Autowired
    private TcpServer tcpServer;

    @Autowired
    private SerreService serreService;

    @Autowired
    private SerreRepository serreRepository;

    @Test
    void testIdentificationTcpAndMesureUdp() throws Exception {
        int tcpPort = tcpServer.getLocalPort();
        int udpPort = udpReceiver.getLocalPort();

        try (Socket tcpSocket = new Socket("localhost", tcpPort);
             PrintWriter out = new PrintWriter(tcpSocket.getOutputStream(), true, StandardCharsets.UTF_8);
             BufferedReader in = new BufferedReader(new InputStreamReader(tcpSocket.getInputStream(), StandardCharsets.UTF_8))) {

            TcpEvent id = TcpEvent.identification("SERRE_TEST", "Serre Test", "Site A", 300.0);
            out.println(JsonUtil.toJson(id));
            String respJson = in.readLine();
            assertNotNull(respJson);
            TcpResponse resp = JsonUtil.fromJson(respJson, TcpResponse.class);
            assertEquals("OK", resp.getStatus());
            assertNotNull(resp.getThresholds());
        }

        try (DatagramSocket udpSocket = new DatagramSocket()) {
            Mesure mesure = new Mesure("SERRE_TEST", 25.4, 58.0, 46.5, LocalDateTime.now());
            byte[] data = JsonUtil.toJson(mesure).getBytes(StandardCharsets.UTF_8);
            DatagramPacket packet = new DatagramPacket(data, data.length, InetAddress.getByName("localhost"), udpPort);
            udpSocket.send(packet);
        }

        Thread.sleep(300);

        Serre serre = serreService.getSerre("SERRE_TEST").orElseThrow();
        assertEquals("Serre Test", serre.getNom());
        assertEquals(SerreStatus.NORMALE, serre.getStatut());
        assertNotNull(serre.getDerniereMesure());
        assertEquals(25.4, serre.getDerniereMesure().getTemperature());
    }
}
