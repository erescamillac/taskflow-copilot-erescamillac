package com.taskflow.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BusquedaTareasIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser
    void buscarTareas_conConsultaEnMinusculas_devuelveCoincidenciasDeLaSemillaEnOrden() throws Exception {
        mockMvc.perform(get("/tasks/search").param("q", "api"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(9))
                .andExpect(jsonPath("$[1].id").value(5));
    }

    @Test
    @WithMockUser
    void buscarTareas_conConsultaEnMayusculas_devuelveCoincidenciasDeLaSemillaEnOrden() throws Exception {
        mockMvc.perform(get("/tasks/search").param("q", "API"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(9))
                .andExpect(jsonPath("$[1].id").value(5));
    }

    @Test
    @WithMockUser
    void buscarTareas_sinCoincidencias_devuelveListaVacia() throws Exception {
        mockMvc.perform(get("/tasks/search").param("q", "zzz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser
    void buscarTareas_conConsultaEnBlanco_devuelve400Uniforme() throws Exception {
        mockMvc.perform(get("/tasks/search").param("q", "  "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El parámetro 'q' es obligatorio."));
    }

    @Test
    @WithMockUser
    void buscarTareas_sinConsulta_devuelve400Uniforme() throws Exception {
        mockMvc.perform(get("/tasks/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El parámetro 'q' es obligatorio."));
    }

    @Test
    void buscarTareas_sinToken_devuelve401() throws Exception {
        mockMvc.perform(get("/tasks/search").param("q", "api"))
                .andExpect(status().isUnauthorized());
    }
}
