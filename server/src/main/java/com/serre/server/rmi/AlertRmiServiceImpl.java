package com.serre.server.rmi;

import com.serre.common.model.Alert;
import com.serre.common.rmi.AlertRmiService;
import com.serre.server.service.AlertService;

import java.rmi.RemoteException;
import java.util.List;

public class AlertRmiServiceImpl implements AlertRmiService {
    private final AlertService alertService;

    public AlertRmiServiceImpl(AlertService alertService) {
        this.alertService = alertService;
    }

    @Override
    public List<Alert> getActiveAlerts() throws RemoteException {
        return alertService.getActiveAlerts();
    }

    @Override
    public List<Alert> getAllAlerts() throws RemoteException {
        return alertService.getAllAlerts();
    }

    @Override
    public List<Alert> getAlertsBySerre(String serreId) throws RemoteException {
        return alertService.getAlertsBySerre(serreId);
    }

    @Override
    public Alert resolveAlert(String alertId) throws RemoteException {
        return alertService.resolveById(alertId).orElse(null);
    }
}
