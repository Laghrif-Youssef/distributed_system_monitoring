package com.serre.server.service;

import com.serre.common.model.Equipe;
import com.serre.common.model.Intervention;
import com.serre.common.model.InterventionStatus;
import com.serre.common.model.Ressource;
import com.serre.server.repository.EquipeRepository;
import com.serre.server.repository.InterventionRepository;
import com.serre.server.repository.RessourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Gestion des interventions avec un verrou global ReentrantLock protégeant
 * toute l'opération d'affectation (unicité de l'intervention, de l'équipe et de la ressource).
 */
@Service
public class InterventionService {
    private final InterventionRepository interventionRepository;
    private final EquipeRepository equipeRepository;
    private final RessourceRepository ressourceRepository;
    private final NotificationService notificationService;
    private final ReentrantLock assignmentLock = new ReentrantLock(true);

    public InterventionService(InterventionRepository interventionRepository,
                               EquipeRepository equipeRepository,
                               RessourceRepository ressourceRepository) {
        this(interventionRepository, equipeRepository, ressourceRepository, new NotificationService(null));
    }

    @Autowired
    public InterventionService(InterventionRepository interventionRepository,
                               EquipeRepository equipeRepository,
                               RessourceRepository ressourceRepository,
                               NotificationService notificationService) {
        this.interventionRepository = interventionRepository;
        this.equipeRepository = equipeRepository;
        this.ressourceRepository = ressourceRepository;
        this.notificationService = notificationService;
    }

    public Intervention create(String serreId, String titre, String description) {
        Intervention intervention = new Intervention(
                UUID.randomUUID().toString(), serreId, titre, description);
        Intervention saved = interventionRepository.save(intervention);
        notificationService.notify("INTERVENTION_CREEE", serreId, "Nouvelle intervention : " + titre);
        return saved;
    }

    public Intervention assign(String interventionId, String equipeId, String ressourceId) {
        assignmentLock.lock();
        try {
            Intervention intervention = interventionRepository.findById(interventionId)
                    .orElseThrow(() -> new IllegalArgumentException("Intervention introuvable : " + interventionId));

            if (intervention.getStatut() != InterventionStatus.EN_ATTENTE) {
                throw new IllegalStateException("Intervention déjà affectée ou clôturée : " + intervention.getStatut());
            }
            if (equipeId == null || equipeRepository.findById(equipeId).isEmpty()) {
                throw new IllegalArgumentException("Équipe introuvable : " + equipeId);
            }
            String cleanRessource = (ressourceId != null && !ressourceId.isBlank()) ? ressourceId : null;
            if (cleanRessource != null && ressourceRepository.findById(cleanRessource).isEmpty()) {
                throw new IllegalArgumentException("Ressource introuvable : " + cleanRessource);
            }

            for (Intervention other : interventionRepository.findAll()) {
                if (other.getStatut() == InterventionStatus.AFFECTEE || other.getStatut() == InterventionStatus.EN_COURS) {
                    if (equipeId.equals(other.getEquipeId())) {
                        throw new IllegalStateException("Équipe déjà occupée par l'intervention " + other.getId());
                    }
                    if (cleanRessource != null && cleanRessource.equals(other.getRessourceId())) {
                        throw new IllegalStateException("Ressource déjà occupée par l'intervention " + other.getId());
                    }
                }
            }

            intervention.setEquipeId(equipeId);
            intervention.setRessourceId(cleanRessource);
            intervention.setStatut(InterventionStatus.AFFECTEE);
            intervention.setDateAffectation(LocalDateTime.now());
            Intervention saved = interventionRepository.save(intervention);
            notificationService.notify("INTERVENTION_AFFECTEE", saved.getSerreId(),
                    "Intervention affectée à " + equipeId);
            return saved;
        } finally {
            assignmentLock.unlock();
        }
    }

    public Intervention start(String interventionId, String technicien) {
        assignmentLock.lock();
        try {
            Intervention intervention = interventionRepository.findById(interventionId)
                    .orElseThrow(() -> new IllegalArgumentException("Intervention introuvable : " + interventionId));
            if (intervention.getStatut() != InterventionStatus.AFFECTEE) {
                throw new IllegalStateException("L'intervention doit être AFFECTEE pour être prise en charge");
            }
            intervention.setStatut(InterventionStatus.EN_COURS);
            intervention.setTechnicien(technicien);
            intervention.setDatePriseEnCharge(LocalDateTime.now());
            return interventionRepository.save(intervention);
        } finally {
            assignmentLock.unlock();
        }
    }

    public Intervention close(String interventionId, String commentaire) {
        assignmentLock.lock();
        try {
            Intervention intervention = interventionRepository.findById(interventionId)
                    .orElseThrow(() -> new IllegalArgumentException("Intervention introuvable : " + interventionId));
            if (intervention.getStatut() == InterventionStatus.CLOTUREE) {
                throw new IllegalStateException("Intervention déjà clôturée");
            }
            intervention.setStatut(InterventionStatus.CLOTUREE);
            intervention.setCommentaireCloture(commentaire);
            intervention.setDateCloture(LocalDateTime.now());
            Intervention saved = interventionRepository.save(intervention);
            notificationService.notify("INTERVENTION_CLOTUREE", saved.getSerreId(),
                    "Intervention clôturée : " + saved.getTitre());
            return saved;
        } finally {
            assignmentLock.unlock();
        }
    }

    public List<Intervention> getAll() {
        return interventionRepository.findAll();
    }

    public Optional<Intervention> getById(String id) {
        return interventionRepository.findById(id);
    }

    public List<Intervention> getBySerre(String serreId) {
        return interventionRepository.findBySerreId(serreId);
    }

    public List<Equipe> getEquipes() {
        return equipeRepository.findAll();
    }

    public List<Ressource> getRessources() {
        return ressourceRepository.findAll();
    }
}
