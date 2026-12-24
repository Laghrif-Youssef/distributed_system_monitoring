package com.serre.server;

import com.serre.common.dto.TcpEvent;
import com.serre.common.model.InterventionStatus;
import com.serre.common.model.Mesure;
import com.serre.common.model.ThresholdConfig;
import com.serre.common.rmi.AlertRmiService;
import com.serre.common.rmi.InterventionRmiService;
import com.serre.common.rmi.SerreRmiService;
import com.serre.common.rmi.ThresholdRmiService;
import com.serre.server.config.RmiConfig;
import com.serre.server.service.SerreService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "serre.udp.port=0",
        "serre.tcp.port=0",
        "serre.rmi.registry-port=0",
        "serre.rmi.object-port=0"
})
class RmiIntegrationTest {

    @Autowired private RmiConfig rmiConfig;
    @Autowired private SerreService serreService;

    @Test
    void testAllRmiServices() throws Exception {
        serreService.handleTcpEvent(TcpEvent.identification("SERRE_RMI", "Serre RMI", "Site R", 500.0));
        serreService.handleMesure(new Mesure("SERRE_RMI", 35.0, 50.0, 45.0, LocalDateTime.now()));

        Registry registry = LocateRegistry.getRegistry("localhost", rmiConfig.getActualRegistryPort());

        SerreRmiService serreRmi = (SerreRmiService) registry.lookup("SerreRmiService");
        AlertRmiService alertRmi = (AlertRmiService) registry.lookup("AlertRmiService");
        ThresholdRmiService thresholdRmi = (ThresholdRmiService) registry.lookup("ThresholdRmiService");
        InterventionRmiService interventionRmi = (InterventionRmiService) registry.lookup("InterventionRmiService");

        assertFalse(serreRmi.getAllSerres().isEmpty());
        assertFalse(serreRmi.getMesureHistory("SERRE_RMI").isEmpty());
        assertTrue(serreRmi.getStats().getTotalSerres() >= 1);

        assertFalse(alertRmi.getActiveAlerts().isEmpty());

        ThresholdConfig t = thresholdRmi.getThresholds();
        t.setTempMax(36.0);
        thresholdRmi.updateThresholds(t);
        assertEquals(36.0, thresholdRmi.getThresholds().getTempMax());

        var inter = interventionRmi.createIntervention("SERRE_RMI", "Panne RMI", "Test");
        inter = interventionRmi.assignIntervention(inter.getId(), "EQ_01", "RES_01");
        inter = interventionRmi.startIntervention(inter.getId(), "tech1");
        inter = interventionRmi.closeIntervention(inter.getId(), "OK");
        assertEquals(InterventionStatus.CLOTUREE, inter.getStatut());
    }
}
