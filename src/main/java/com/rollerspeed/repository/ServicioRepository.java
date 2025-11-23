package com.rollerspeed.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.rollerspeed.model.Servicio;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {
}
