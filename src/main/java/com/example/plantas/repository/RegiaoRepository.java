package com.example.plantas.repository;

import com.example.plantas.entity.Regiao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RegiaoRepository extends JpaRepository<Regiao, Long> {
    @Query("select distinct r.uf from Regiao r order by r.uf")
    List<String> findDistinctUfs();

    List<Regiao> findByUfIgnoreCaseOrderByCidadeAsc(String uf);

    Optional<Regiao> findByCodigoIbge(String codigoIbge);
}
