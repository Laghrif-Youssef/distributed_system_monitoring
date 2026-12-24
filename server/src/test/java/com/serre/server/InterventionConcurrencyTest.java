package com.serre.server;

import com.serre.common.model.Intervention;
import com.serre.common.model.InterventionStatus;
import com.serre.server.repository.EquipeRepository;
import com.serre.server.repository.InterventionRepository;
import com.serre.server.repository.RessourceRepository;
import com.serre.server.service.InterventionService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InterventionConcurrencyTest {

    private InterventionService createService() {
        return new InterventionService(
                new InterventionRepository(100),
                new EquipeRepository(),
                new RessourceRepository());
    }

    @Test
    void testConcurrentAssignmentOnSameIntervention() throws InterruptedException {
        InterventionService service = createService();
        Intervention intervention = service.create("SERRE_01", "Surchauffe", "Vérifier ventilation");
        List<String> equipes = List.of("EQ_01", "EQ_02", "EQ_03");

        int threads = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger failure = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            String equipe = equipes.get(i % equipes.size());
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    service.assign(intervention.getId(), equipe, null);
                    success.incrementAndGet();
                } catch (Exception e) {
                    failure.incrementAndGet();
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await();
        start.countDown();
        done.await();
        pool.shutdownNow();

        assertEquals(1, success.get());
        assertEquals(threads - 1, failure.get());
        assertEquals(InterventionStatus.AFFECTEE, service.getById(intervention.getId()).orElseThrow().getStatut());
    }

    @Test
    void testConcurrentAssignmentOnSameEquipe() throws InterruptedException {
        InterventionService service = createService();
        int threads = 6;
        List<Intervention> interventions = java.util.stream.IntStream.range(0, threads)
                .mapToObj(i -> service.create("SERRE_0" + i, "Incident " + i, "Desc"))
                .toList();

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger failure = new AtomicInteger();

        for (Intervention inter : interventions) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    service.assign(inter.getId(), "EQ_01", "RES_01");
                    success.incrementAndGet();
                } catch (Exception e) {
                    failure.incrementAndGet();
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await();
        start.countDown();
        done.await();
        pool.shutdownNow();

        assertEquals(1, success.get());
        assertEquals(threads - 1, failure.get());

        // Après clôture, l'équipe et la ressource redeviennent disponibles
        Intervention assigned = service.getAll().stream()
                .filter(i -> i.getStatut() == InterventionStatus.AFFECTEE)
                .findFirst().orElseThrow();
        service.start(assigned.getId(), "tech1");
        service.close(assigned.getId(), "Résolu");

        Intervention other = service.getAll().stream()
                .filter(i -> i.getStatut() == InterventionStatus.EN_ATTENTE)
                .findFirst().orElseThrow();
        Intervention newlyAssigned = service.assign(other.getId(), "EQ_01", "RES_01");
        assertEquals(InterventionStatus.AFFECTEE, newlyAssigned.getStatut());
    }
}
