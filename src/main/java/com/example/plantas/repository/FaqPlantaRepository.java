package com.example.plantas.repository;

import com.example.plantas.entity.FaqPlanta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FaqPlantaRepository extends JpaRepository<FaqPlanta, Long> {
    List<FaqPlanta> findByPlantaId(Long plantaId);
}
