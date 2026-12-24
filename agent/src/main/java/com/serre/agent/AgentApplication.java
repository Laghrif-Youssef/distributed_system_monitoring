package com.serre.agent;

import com.serre.agent.config.AgentConfig;
import com.serre.agent.control.AgentControlHttpServer;
import com.serre.agent.network.TcpEventClient;
import com.serre.agent.network.UdpSenderThread;
import com.serre.agent.simulation.SensorSimulatorThread;

public class AgentApplication {
    public static void main(String[] args) throws Exception {
        AgentConfig config = AgentConfig.fromEnv();
        TcpEventClient tcpClient = new TcpEventClient(config);
        SensorSimulatorThread simulator = new SensorSimulatorThread(config, tcpClient);
        UdpSenderThread udpSender = new UdpSenderThread(config, simulator);
        AgentControlHttpServer controlServer = new AgentControlHttpServer(config, simulator, udpSender, tcpClient);

        tcpClient.start();
        simulator.start();
        udpSender.start();
        controlServer.start();

        System.out.println("[AGENT] Démarré : " + config.getSerreId() + " (" + config.getNom() + ") -> "
                + config.getServerHost() + " UDP:" + config.getUdpPort() + " TCP:" + config.getTcpPort());

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            controlServer.stop();
            udpSender.shutdown();
            simulator.shutdown();
            tcpClient.shutdown();
        }));
    }
}
