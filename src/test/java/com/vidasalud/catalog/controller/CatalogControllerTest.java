package com.vidasalud.catalog.controller;

import com.vidasalud.catalog.model.ClinicalService;
import com.vidasalud.catalog.repository.ClinicalServiceRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Los builders de MockMvc y Mockito no declaran nulabilidad: se silencia ese aviso del IDE. */
@SuppressWarnings("null")
@WithMockUser
@org.springframework.context.annotation.Import({com.vidasalud.catalog.config.SecurityConfig.class, com.vidasalud.catalog.config.ValidacionJwtConfig.class})
@WebMvcTest(CatalogController.class)
class CatalogControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private ClinicalServiceRepository repo;

    @Test
    void reservarDescuentaUnCupo() throws Exception {
        when(repo.reservarCupo(1L)).thenReturn(1);

        mvc.perform(post("/api/catalog/services/1/reservar")).andExpect(status().isOk());
    }

    @Test
    void reservarSinCuposResponde409() throws Exception {
        when(repo.reservarCupo(1L)).thenReturn(0);
        when(repo.existsById(1L)).thenReturn(true);

        mvc.perform(post("/api/catalog/services/1/reservar")).andExpect(status().isConflict());
    }

    @Test
    void reservarUnaPrestacionInexistenteResponde404() throws Exception {
        when(repo.reservarCupo(9L)).thenReturn(0);
        when(repo.existsById(9L)).thenReturn(false);

        mvc.perform(post("/api/catalog/services/9/reservar")).andExpect(status().isNotFound());
    }

    @Test
    void liberarDevuelveUnCupo() throws Exception {
        when(repo.liberarCupo(1L)).thenReturn(1);

        mvc.perform(post("/api/catalog/services/1/liberar")).andExpect(status().isOk());
        verify(repo).liberarCupo(1L);
    }

    @Test
    void listaLasPrestaciones() throws Exception {
        when(repo.findAll()).thenReturn(List.of(prestacion(1L, "Medicina General")));

        mvc.perform(get("/api/catalog/services"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Medicina General"));
    }

    @Test
    void alCrearIgnoraElIdEnviado() throws Exception {
        when(repo.save(any(ClinicalService.class))).thenAnswer(inv -> inv.getArgument(0));

        mvc.perform(post("/api/catalog/services").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":99,\"nombre\":\"Nutrición\",\"precio\":18000,\"boxId\":7,\"cuposDisponibles\":5}"))
                .andExpect(status().isOk());

        ArgumentCaptor<ClinicalService> guardada = ArgumentCaptor.forClass(ClinicalService.class);
        verify(repo).save(guardada.capture());
        assertThat(guardada.getValue().getId()).isNull();
        assertThat(guardada.getValue().getNombre()).isEqualTo("Nutrición");
    }

    @Test
    void actualizarUnaPrestacionInexistenteResponde404() throws Exception {
        when(repo.findById(5L)).thenReturn(Optional.empty());

        mvc.perform(put("/api/catalog/services/5").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"X\"}"))
                .andExpect(status().isNotFound());
    }

    private ClinicalService prestacion(Long id, String nombre) {
        ClinicalService s = new ClinicalService();
        s.setId(id);
        s.setNombre(nombre);
        s.setPrecio(BigDecimal.valueOf(15000));
        s.setCuposDisponibles(6);
        return s;
    }

    @WithAnonymousUser
    @org.junit.jupiter.api.Test
    void sinTokenNoSePuedeConsultar() throws Exception {
        mvc.perform(get("/api/catalog/services")).andExpect(status().isUnauthorized());
    }
}
