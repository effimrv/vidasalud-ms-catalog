package com.vidasalud.catalog.controller;

import com.vidasalud.catalog.model.ClinicalService;
import com.vidasalud.catalog.repository.ClinicalServiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final ClinicalServiceRepository repo;

    public CatalogController(@NonNull ClinicalServiceRepository repo) {
        this.repo = Objects.requireNonNull(repo, "repo must not be null");
    }

    @GetMapping("/services")
    public List<ClinicalService> list() {
        return repo.findAll();
    }

    @PostMapping("/services")
    public ClinicalService create(@RequestBody @NonNull ClinicalService s) {
        s.setId(null);
        return repo.save(s);
    }

    /**
     * Descuenta un cupo al crear una solicitud. 409 si la prestación ya no tiene cupos, 404 si no existe.
     * Llamado por ms-appointments con el token del paciente.
     */
    @PostMapping("/services/{id}/reservar")
    @Transactional
    public void reservar(@PathVariable("id") @NonNull Long id) {
        if (repo.reservarCupo(id) == 1) {
            return;
        }
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestacion no encontrada");
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "No quedan cupos disponibles para esta prestacion");
    }

    /** Devuelve un cupo al cancelar una solicitud. */
    @PostMapping("/services/{id}/liberar")
    @Transactional
    public void liberar(@PathVariable("id") @NonNull Long id) {
        if (repo.liberarCupo(id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestacion no encontrada");
        }
    }

    @PutMapping("/services/{id}")
    public ClinicalService update(@PathVariable("id") @NonNull Long id, @RequestBody @NonNull ClinicalService cambios) {
        ClinicalService s = repo.findById(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestacion no encontrada"));
        s.setNombre(cambios.getNombre());
        s.setPrecio(cambios.getPrecio());
        s.setBoxId(cambios.getBoxId());
        s.setCuposDisponibles(cambios.getCuposDisponibles());
        return repo.save(s);
    }
}
