package com.vidasalud.catalog.repository;

import com.vidasalud.catalog.model.ClinicalService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClinicalServiceRepository extends JpaRepository<ClinicalService, Long> {

    /** Descuenta un cupo solo si queda alguno. Devuelve 1 si se descontó, 0 si no había cupos o no existe. */
    @Modifying
    @Query("update ClinicalService s set s.cuposDisponibles = s.cuposDisponibles - 1 "
            + "where s.id = :id and s.cuposDisponibles > 0")
    int reservarCupo(@Param("id") Long id);

    /** Devuelve un cupo. Devuelve 1 si la prestación existe, 0 si no. */
    @Modifying
    @Query("update ClinicalService s set s.cuposDisponibles = s.cuposDisponibles + 1 where s.id = :id")
    int liberarCupo(@Param("id") Long id);
}
