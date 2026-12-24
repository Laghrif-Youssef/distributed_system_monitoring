package com.serre.server.rmi;

import com.serre.common.model.ThresholdConfig;
import com.serre.common.rmi.ThresholdRmiService;
import com.serre.server.service.ThresholdService;

import java.rmi.RemoteException;

public class ThresholdRmiServiceImpl implements ThresholdRmiService {
    private final ThresholdService thresholdService;

    public ThresholdRmiServiceImpl(ThresholdService thresholdService) {
        this.thresholdService = thresholdService;
    }

    @Override
    public ThresholdConfig getThresholds() throws RemoteException {
        return thresholdService.getThresholds();
    }

    @Override
    public void updateThresholds(ThresholdConfig config) throws RemoteException {
        thresholdService.updateThresholds(config);
    }
}
