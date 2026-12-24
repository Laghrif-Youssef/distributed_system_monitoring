package com.serre.common.rmi;

import com.serre.common.dto.StatsDto;
import com.serre.common.model.Mesure;
import com.serre.common.model.Serre;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface SerreRmiService extends Remote {
    List<Serre> getAllSerres() throws RemoteException;
    Serre getSerre(String id) throws RemoteException;
    List<Mesure> getMesureHistory(String serreId) throws RemoteException;
    StatsDto getStats() throws RemoteException;
}
