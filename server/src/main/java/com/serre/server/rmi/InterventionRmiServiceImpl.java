package com.serre.server.rmi;

import com.serre.common.model.Equipe;
import com.serre.common.model.Intervention;
import com.serre.common.model.Ressource;
import com.serre.common.rmi.InterventionRmiService;
import com.serre.server.service.InterventionService;

import java.rmi.RemoteException;
import java.util.List;

public class InterventionRmiServiceImpl implements InterventionRmiService {
    private final InterventionService interventionService;

    public InterventionRmiServiceImpl(InterventionService interventionService) {
        this.interventionService = interventionService;
    }

    @Override
    public List<Intervention> getAllInterventions() throws RemoteException {
        return interventionService.getAll();
    }

    @Override
    public List<Equipe> getEquipes() throws RemoteException {
        return interventionService.getEquipes();
    }

    @Override
    public List<Ressource> getRessources() throws RemoteException {
        return interventionService.getRessources();
    }

    @Override
    public Intervention createIntervention(String serreId, String titre, String description) throws RemoteException {
        return interventionService.create(serreId, titre, description);
    }

    @Override
    public Intervention assignIntervention(String interventionId, String equipeId, String ressourceId) throws RemoteException {
        try {
            return interventionService.assign(interventionId, equipeId, ressourceId);
        } catch (RuntimeException e) {
            throw new RemoteException(e.getMessage(), e);
        }
    }

    @Override
    public Intervention startIntervention(String interventionId, String technicien) throws RemoteException {
        try {
            return interventionService.start(interventionId, technicien);
        } catch (RuntimeException e) {
            throw new RemoteException(e.getMessage(), e);
        }
    }

    @Override
    public Intervention closeIntervention(String interventionId, String commentaire) throws RemoteException {
        try {
            return interventionService.close(interventionId, commentaire);
        } catch (RuntimeException e) {
            throw new RemoteException(e.getMessage(), e);
        }
    }
}
