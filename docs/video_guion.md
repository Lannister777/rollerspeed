# Guion de Video (≤5 min)

Objetivo: Evidenciar instalación, configuración y ejecución del PMV.

## 1) Presentación (10-15s)
- Nombre del grupo y participantes.
- Objetivo del sistema (breve).

## 2) Instalación del entorno (45-60s)
- Mostrar `java -version` (Java 17).
- VS Code con extensiones: Extension Pack for Java, Spring Boot Tools.
- (Opcional) Mostrar MySQL instalado.

## 3) Creación/estructura del proyecto (45-60s)
- Mencionar uso de Spring Initializr (Spring Boot 3.4.1, Maven, Java 17, Web, Thymeleaf, JPA, MySQL, DevTools).
- Mostrar `pom.xml` y estructura: controllers, templates, config de seguridad.

## 4) Configuración (30-45s)
- `application.properties` (mostrar plantillas y/o credenciales si ya configuradas).
- `db/mysql/init.sql` (BD, usuario, permisos).

## 5) Ejecución (45-60s)
- Ejecutar: `mvnw spring-boot:run`.
- Navegar por `/`, `/mision`, `/vision`, `/valores`, `/servicios`, `/eventos`.

## 6) Seguridad Fase 1 (30-45s)
- Acceder a `/admin`, `/instructor`, `/alumno` y mostrar login.
- Credenciales demo: admin/admin123, instructor/instructor123, alumno/alumno123.

## 7) Cierre (10-15s)
- Mencionar que el código está en GitHub.
- Próximos pasos (Fase 2: usuarios/roles en MySQL y módulos funcionales).
