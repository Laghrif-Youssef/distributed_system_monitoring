package com.serre.common.rmi;

import com.serre.common.model.Alert;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface AlertRmiService extends Remote {
    List<Alert> getActiveAlerts() throws RemoteException;
    List<Alert> getAllAlerts() throws RemoteException;
    List<Alert> getAlertsBySerre(String serreId) throws RemoteException;
    Alert resolveAlert(String alertId) throws RemoteException;
}
