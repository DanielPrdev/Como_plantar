package com.example.plantas.repository;

import com.example.plantas.entity.Planta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PlantaRepository extends JpaRepository<Planta, Long> {
    List<Planta> findByAtivoTrue();

    @Query(value = "SELECT p.* FROM plantas p JOIN plantas_ambientes a ON a.planta_id = p.id "
        + "WHERE p.ativo = TRUE AND a.ambiente = :ambiente", nativeQuery = true)
    List<Planta> findAtivasPorAmbiente(@Param("ambiente") String ambiente);
}
