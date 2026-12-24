package com.serre.server.config;

import com.serre.common.rmi.AlertRmiService;
import com.serre.common.rmi.InterventionRmiService;
import com.serre.common.rmi.SerreRmiService;
import com.serre.common.rmi.ThresholdRmiService;
import com.serre.server.rmi.AlertRmiServiceImpl;
import com.serre.server.rmi.InterventionRmiServiceImpl;
import com.serre.server.rmi.SerreRmiServiceImpl;
import com.serre.server.rmi.ThresholdRmiServiceImpl;
import com.serre.server.service.AlertService;
import com.serre.server.service.InterventionService;
import com.serre.server.service.SerreService;
import com.serre.server.service.StatsService;
import com.serre.server.service.ThresholdService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.net.ServerSocket;
import java.rmi.Remote;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

/**
 * Configuration Java RMI : fixe le port du registry, le port des objets exportés
 * et java.rmi.server.hostname pour l'accès depuis la machine hôte / Docker.
 */
@Configuration
public class RmiConfig {
    private static final Logger log = LoggerFactory.getLogger(RmiConfig.class);

    @Value("${serre.rmi.registry-port:1099}")
    private int registryPort;

    @Value("${serre.rmi.object-port:1098}")
    private int objectPort;

    @Value("${serre.rmi.hostname:localhost}")
    private String hostname;

    private final SerreService serreService;
    private final StatsService statsService;
    private final AlertService alertService;
    private final ThresholdService thresholdService;
    private final InterventionService interventionService;

    private Registry registry;
    private int actualRegistryPort;
    private final List<Remote> exportedObjects = new ArrayList<>();

    public RmiConfig(SerreService serreService,
                     StatsService statsService,
                     AlertService alertService,
                     ThresholdService thresholdService,
                     InterventionService interventionService) {
        this.serreService = serreService;
        this.statsService = statsService;
        this.alertService = alertService;
        this.thresholdService = thresholdService;
        this.interventionService = interventionService;
    }

    @PostConstruct
    public void startRmi() throws Exception {
        if (hostname != null && !hostname.isBlank()) {
            System.setProperty("java.rmi.server.hostname", hostname);
        }
        actualRegistryPort = (registryPort == 0) ? findFreePort() : registryPort;
        registry = LocateRegistry.createRegistry(actualRegistryPort);

        exportAndBind("SerreRmiService", SerreRmiService.class,
                new SerreRmiServiceImpl(serreService, statsService));
        exportAndBind("AlertRmiService", AlertRmiService.class,
                new AlertRmiServiceImpl(alertService));
        exportAndBind("ThresholdRmiService", ThresholdRmiService.class,
                new ThresholdRmiServiceImpl(thresholdService));
        exportAndBind("InterventionRmiService", InterventionRmiService.class,
                new InterventionRmiServiceImpl(interventionService));

        log.info("[RMI] Registry démarré sur port {} (objets sur port {}, hostname={})",
                actualRegistryPort, objectPort, hostname);
    }

    private <T extends Remote> void exportAndBind(String name, Class<T> iface, T impl) throws Exception {
        Remote stub = UnicastRemoteObject.exportObject(impl, objectPort);
        exportedObjects.add(impl);
        registry.rebind(name, stub);
    }

    private int findFreePort() throws IOException {
        try (ServerSocket ss = new ServerSocket(0)) {
            return ss.getLocalPort();
        }
    }

    public int getActualRegistryPort() {
        return actualRegistryPort;
    }

    @PreDestroy
    public void stopRmi() {
        for (Remote obj : exportedObjects) {
            try {
                UnicastRemoteObject.unexportObject(obj, true);
            } catch (Exception ignored) {
            }
        }
        if (registry != null) {
            try {
                UnicastRemoteObject.unexportObject(registry, true);
            } catch (Exception ignored) {
            }
        }
    }
}
