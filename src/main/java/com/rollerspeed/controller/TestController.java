package com.rollerspeed.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rollerspeed.repository.AlumnoRepository;
import com.rollerspeed.repository.ClaseRepository;
import com.rollerspeed.repository.InstructorRepository;

@RestController
@RequestMapping("/test")
public class TestController {

    private static final Logger logger = LoggerFactory.getLogger(TestController.class);
    
    private final AlumnoRepository alumnoRepository;
    private final InstructorRepository instructorRepository;
    private final ClaseRepository claseRepository;

    public TestController(
            AlumnoRepository alumnoRepository,
            InstructorRepository instructorRepository,
            ClaseRepository claseRepository) {
        this.alumnoRepository = alumnoRepository;
        this.instructorRepository = instructorRepository;
        this.claseRepository = claseRepository;
    }

    @GetMapping("/db")
    public ResponseEntity<String> testDatabase() {
        try {
            long alumnosCount = alumnoRepository.count();
            long instructoresCount = instructorRepository.count();
            long clasesCount = claseRepository.count();
            
            String result = String.format(
                "Conexión a base de datos: OK%n" +
                "Alumnos: %d%n" +
                "Instructores: %d%n" +
                "Clases: %d%n",
                alumnosCount, instructoresCount, clasesCount
            );
            
            logger.info("Test DB - Alumnos: {}, Instructores: {}, Clases: {}", 
                alumnosCount, instructoresCount, clasesCount);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error al probar la base de datos: ", e);
            return ResponseEntity.status(500)
                .body("Error: " + e.getMessage());
        }
    }
}

