package com.serre.agent;

import com.serre.agent.config.AgentConfig;
import com.serre.agent.network.TcpEventClient;
import com.serre.agent.simulation.SensorSimulatorThread;
import com.serre.common.model.ThresholdConfig;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SensorSimulatorTest {

    @Test
    void testScenariosVaryAroundTarget() throws Exception {
        for (String scenario : new String[]{"NORMAL", "CANICULE", "SECHERESSE"}) {
            AgentConfig config = new AgentConfig(
                    "S_SIM", "Test", "Site", 100.0, "localhost",
                    9876, 9877, 1000, 30, 8099, scenario, new ThresholdConfig());
            TcpEventClient tcp = new TcpEventClient(config);
            tcp.setCommunicationCut(true);
            SensorSimulatorThread sim = new SensorSimulatorThread(config, tcp);
            sim.start();
            Set<Double> temps = new HashSet<>();
            for (int i = 0; i < 12; i++) {
                Thread.sleep(40);
                if (sim.getLatestMesure() != null) {
                    temps.add(sim.getLatestMesure().getTemperature());
                }
            }
            sim.shutdown();
            tcp.shutdown();
            assertTrue(temps.size() > 1, "Le scénario " + scenario + " doit faire varier la température");
        }
    }
}
