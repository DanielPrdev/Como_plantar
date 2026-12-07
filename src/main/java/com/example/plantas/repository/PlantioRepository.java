package com.example.plantas.repository;

import com.example.plantas.entity.Plantio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlantioRepository extends JpaRepository<Plantio, Long> {
    List<Plantio> findByUsuarioId(Long usuarioId);
}
