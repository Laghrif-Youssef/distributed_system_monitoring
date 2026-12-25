package com.serre.server;

import com.serre.common.model.Intervention;
import com.serre.server.service.InterventionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "serre.udp.port=0",
        "serre.tcp.port=0",
        "serre.rmi.registry-port=0",
        "serre.rmi.object-port=0"
})
class RestSecurityAndExportTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private InterventionService interventionService;

    @Test
    void testUnauthenticatedAccessIsRejected() throws Exception {
        mockMvc.perform(get("/api/serres"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testRoleRestrictionsAdminVsTechnicien() throws Exception {
        // Un technicien ne peut pas modifier les seuils ni affecter une intervention
        mockMvc.perform(put("/api/thresholds")
                        .with(httpBasic("tech", "tech123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tempMin\":10,\"tempMax\":33,\"humiditeAirMin\":35,\"humiditeAirMax\":85,\"humiditeSolMin\":25,\"humiditeSolMax\":80}"))
                .andExpect(status().isForbidden());

        Intervention inter = interventionService.create("SERRE_01", "Test rôle", "Desc");
        mockMvc.perform(post("/api/interventions/" + inter.getId() + "/assign")
                        .with(httpBasic("tech", "tech123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipeId\":\"EQ_01\"}"))
                .andExpect(status().isForbidden());

        // Un administrateur peut modifier les seuils et affecter
        mockMvc.perform(put("/api/thresholds")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tempMin\":10,\"tempMax\":33,\"humiditeAirMin\":35,\"humiditeAirMax\":85,\"humiditeSolMin\":25,\"humiditeSolMax\":80}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tempMax").value(33.0));

        mockMvc.perform(post("/api/interventions/" + inter.getId() + "/assign")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipeId\":\"EQ_01\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("AFFECTEE"));
    }

    @Test
    void testCsvExports() throws Exception {
        mockMvc.perform(get("/api/export/mesures").with(httpBasic("tech", "tech123")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));

        mockMvc.perform(get("/api/export/alerts").with(httpBasic("tech", "tech123")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));

        mockMvc.perform(get("/api/export/interventions").with(httpBasic("tech", "tech123")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));
    }
}
