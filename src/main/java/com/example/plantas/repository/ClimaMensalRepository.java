package com.example.plantas.repository;

import com.example.plantas.entity.ClimaMensal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClimaMensalRepository extends JpaRepository<ClimaMensal, ClimaMensal.Id> {
    List<ClimaMensal> findByRegiaoIdOrderByMesAsc(Long regiaoId);
}
