package com.serre.server;

import com.serre.common.dto.TcpEvent;
import com.serre.common.model.AlertStatus;
import com.serre.common.model.AlertType;
import com.serre.common.model.Mesure;
import com.serre.common.model.SensorType;
import com.serre.common.model.SerreStatus;
import com.serre.common.model.TcpEventType;
import com.serre.server.repository.MesureRepository;
import com.serre.server.repository.SerreRepository;
import com.serre.server.service.AlertService;
import com.serre.server.service.InactivityMonitorService;
import com.serre.server.service.SerreService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "serre.udp.port=0",
        "serre.tcp.port=0",
        "serre.rmi.registry-port=0",
        "serre.rmi.object-port=0",
        "serre.history.max-size=5",
        "serre.inactivity.timeout-ms=100",
        "serre.inactivity.check-interval-ms=60000"
})
class AlertAndInactivityTest {

    @Autowired private SerreService serreService;
    @Autowired private AlertService alertService;
    @Autowired private InactivityMonitorService inactivityMonitor;
    @Autowired private SerreRepository serreRepository;
    @Autowired private MesureRepository mesureRepository;

    @Test
    void testAlertDeduplicationAndResolution() {
        serreService.handleTcpEvent(TcpEvent.identification("S_01", "Serre 1", "Nord", 200.0));

        // Dépassement détecté par UDP puis par TCP -> doit créer une seule alerte ACTIVE
        serreService.handleMesure(new Mesure("S_01", 38.0, 55.0, 50.0, LocalDateTime.now()));
        TcpEvent tcpAlert = new TcpEvent();
        tcpAlert.setType(TcpEventType.DEPASSEMENT_SEUIL);
        tcpAlert.setSerreId("S_01");
        tcpAlert.setCapteur(SensorType.TEMPERATURE);
        tcpAlert.setValeur(38.5);
        tcpAlert.setSeuil(32.0);
        tcpAlert.setMessage("Température élevée");
        serreService.handleTcpEvent(tcpAlert);

        long activeTempAlerts = alertService.getActiveAlerts().stream()
                .filter(a -> "S_01".equals(a.getSerreId()) && a.getCapteur() == SensorType.TEMPERATURE)
                .count();
        assertEquals(1, activeTempAlerts);
        assertEquals(SerreStatus.ALERTE, serreService.getSerre("S_01").orElseThrow().getStatut());

        // Retour à la normale -> alerte résolue
        serreService.handleMesure(new Mesure("S_01", 23.0, 55.0, 50.0, LocalDateTime.now()));
        assertEquals(SerreStatus.NORMALE, serreService.getSerre("S_01").orElseThrow().getStatut());
        assertTrue(alertService.getAlertsBySerre("S_01").stream()
                .allMatch(a -> a.getStatut() == AlertStatus.RESOLUE));
    }

    @Test
    void testMultiAgentsAndBoundedHistory() {
        for (int i = 1; i <= 7; i++) {
            serreService.handleMesure(new Mesure("S_HIST", 20.0 + i, 50.0, 50.0, LocalDateTime.now()));
        }
        assertEquals(5, mesureRepository.findBySerreId("S_HIST").size());

        serreService.handleTcpEvent(TcpEvent.identification("S_02", "Serre 2", "Sud", 300.0));
        serreService.handleTcpEvent(TcpEvent.identification("S_03", "Serre 3", "Est", 400.0));
        assertTrue(serreService.getAllSerres().size() >= 3);
    }

    @Test
    void testInactivityDetectionAndRecovery() {
        serreService.handleTcpEvent(TcpEvent.identification("S_INACT", "Serre Inact", "Ouest", 150.0));
        var serre = serreRepository.findById("S_INACT").orElseThrow();
        serre.setDernierMessage(LocalDateTime.now().minusSeconds(5));
        serreRepository.save(serre);

        inactivityMonitor.checkInactivity();

        assertEquals(SerreStatus.INACTIVE, serreService.getSerre("S_INACT").orElseThrow().getStatut());
        assertTrue(alertService.hasActiveAlert("S_INACT", AlertType.AGENT_INACTIF));

        // Reprise de communication
        serreService.handleMesure(new Mesure("S_INACT", 22.0, 55.0, 50.0, LocalDateTime.now()));
        assertEquals(SerreStatus.NORMALE, serreService.getSerre("S_INACT").orElseThrow().getStatut());
        assertFalse(alertService.hasActiveAlert("S_INACT", AlertType.AGENT_INACTIF));
    }
}
