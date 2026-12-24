package com.serre.server.rmi;

import com.serre.common.dto.StatsDto;
import com.serre.common.model.Mesure;
import com.serre.common.model.Serre;
import com.serre.common.rmi.SerreRmiService;
import com.serre.server.service.SerreService;
import com.serre.server.service.StatsService;

import java.rmi.RemoteException;
import java.util.List;

public class SerreRmiServiceImpl implements SerreRmiService {
    private final SerreService serreService;
    private final StatsService statsService;

    public SerreRmiServiceImpl(SerreService serreService, StatsService statsService) {
        this.serreService = serreService;
        this.statsService = statsService;
    }

    @Override
    public List<Serre> getAllSerres() throws RemoteException {
        return serreService.getAllSerres();
    }

    @Override
    public Serre getSerre(String id) throws RemoteException {
        return serreService.getSerre(id).orElse(null);
    }

    @Override
    public List<Mesure> getMesureHistory(String serreId) throws RemoteException {
        return serreService.getMesureHistory(serreId);
    }

    @Override
    public StatsDto getStats() throws RemoteException {
        return statsService.getStats();
    }
}
