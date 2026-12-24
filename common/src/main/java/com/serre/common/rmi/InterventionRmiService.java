package com.serre.common.rmi;

import com.serre.common.model.Equipe;
import com.serre.common.model.Intervention;
import com.serre.common.model.Ressource;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface InterventionRmiService extends Remote {
    List<Intervention> getAllInterventions() throws RemoteException;
    List<Equipe> getEquipes() throws RemoteException;
    List<Ressource> getRessources() throws RemoteException;
    Intervention createIntervention(String serreId, String titre, String description) throws RemoteException;
    Intervention assignIntervention(String interventionId, String equipeId, String ressourceId) throws RemoteException;
    Intervention startIntervention(String interventionId, String technicien) throws RemoteException;
    Intervention closeIntervention(String interventionId, String commentaire) throws RemoteException;
}
