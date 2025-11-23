package com.rollerspeed.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.rollerspeed.model.Evento;

public interface EventoRepository extends JpaRepository<Evento, Long> {
}
