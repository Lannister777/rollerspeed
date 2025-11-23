package com.rollerspeed.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.rollerspeed.model.Instructor;

public interface InstructorRepository extends JpaRepository<Instructor, Long> {
}
