package com.serre.server.service;

import com.serre.common.model.Alert;
import com.serre.common.model.Intervention;
import com.serre.common.model.Mesure;
import org.springframework.stereotype.Service;

@Service
public class CsvExportService {
    private final SerreService serreService;
    private final AlertService alertService;
    private final InterventionService interventionService;

    public CsvExportService(SerreService serreService,
                            AlertService alertService,
                            InterventionService interventionService) {
        this.serreService = serreService;
        this.alertService = alertService;
        this.interventionService = interventionService;
    }

    public String exportMesuresCsv(String serreId) {
        StringBuilder sb = new StringBuilder("serreId,temperature,humiditeAir,humiditeSol,timestamp\n");
        for (Mesure m : serreService.getMesureHistory(serreId)) {
            sb.append(csv(m.getSerreId())).append(',')
                    .append(m.getTemperature()).append(',')
                    .append(m.getHumiditeAir()).append(',')
                    .append(m.getHumiditeSol()).append(',')
                    .append(m.getTimestamp()).append('\n');
        }
        return sb.toString();
    }

    public String exportAlertsCsv() {
        StringBuilder sb = new StringBuilder("id,serreId,capteur,type,statut,valeur,seuil,message,dateCreation,dateResolution\n");
        for (Alert a : alertService.getAllAlerts()) {
            sb.append(csv(a.getId())).append(',')
                    .append(csv(a.getSerreId())).append(',')
                    .append(a.getCapteur()).append(',')
                    .append(a.getType()).append(',')
                    .append(a.getStatut()).append(',')
                    .append(a.getValeur()).append(',')
                    .append(a.getSeuil()).append(',')
                    .append(csv(a.getMessage())).append(',')
                    .append(a.getDateCreation()).append(',')
                    .append(a.getDateResolution()).append('\n');
        }
        return sb.toString();
    }

    public String exportInterventionsCsv() {
        StringBuilder sb = new StringBuilder("id,serreId,titre,statut,equipeId,ressourceId,technicien,dateCreation,dateCloture\n");
        for (Intervention i : interventionService.getAll()) {
            sb.append(csv(i.getId())).append(',')
                    .append(csv(i.getSerreId())).append(',')
                    .append(csv(i.getTitre())).append(',')
                    .append(i.getStatut()).append(',')
                    .append(csv(i.getEquipeId())).append(',')
                    .append(csv(i.getRessourceId())).append(',')
                    .append(csv(i.getTechnicien())).append(',')
                    .append(i.getDateCreation()).append(',')
                    .append(i.getDateCloture()).append('\n');
        }
        return sb.toString();
    }

    private String csv(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
