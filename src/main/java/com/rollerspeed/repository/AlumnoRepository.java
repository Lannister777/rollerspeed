package com.rollerspeed.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.rollerspeed.model.Alumno;

public interface AlumnoRepository extends JpaRepository<Alumno, Long> {
}
