package com.serre.common.rmi;

import com.serre.common.model.ThresholdConfig;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ThresholdRmiService extends Remote {
    ThresholdConfig getThresholds() throws RemoteException;
    void updateThresholds(ThresholdConfig config) throws RemoteException;
}
