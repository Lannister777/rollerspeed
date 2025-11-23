# Roller Speed – Documentación del MVP (Spring Boot + Thymeleaf)

Aplicación monolítica para la escuela de patinaje "Roller Speed". Incluye páginas públicas (Misión, Visión, Valores, Servicios, Eventos), Bootstrap 5 y Fase 1 de seguridad con roles en memoria (ADMIN, INSTRUCTOR, ALUMNO). Preparada para MySQL/MariaDB (Laragon).

## 1) Entorno de desarrollo
- Java 17 (Temurin recomendado). Verificar:
  - `java -version`
  - `javac -version`
- VS Code + extensiones:
  - Extension Pack for Java (ms-vscode.vscode-java-pack)
  - Spring Boot Tools (vmware.vscode-spring-boot)
- Base de datos: MySQL/MariaDB con Laragon (host 127.0.0.1, puerto 3306, root). 
  - GUI: HeidiSQL (incluido en Laragon)
  - Cliente CLI: `mysql.exe`/`mariadb.exe` (ruta en `C:\laragon\bin\mysql...` o `C:\laragon\bin\mariadb...`)

## 2) Creación del proyecto
- Spring Initializr
  - Spring Boot: 3.4.1 (3.3.8 no es aceptado por Initializr actual)
  - Project: Maven, Java 17
  - Group: `com.rollerspeed`, Artifact/Name: `rollerspeed`
  - Dependencias: Spring Web, Thymeleaf, Spring Data JPA, MySQL Driver, Spring Boot DevTools, Spring Security
- Estructura principal:
  - `com.rollerspeed.RollerspeedApplication` (entry point)
  - `com.rollerspeed.InfoController` (rutas públicas)
  - `com.rollerspeed.SecureAreasController` (rutas protegidas)
  - `com.rollerspeed.config.SecurityConfig` (seguridad Fase 1)
  - `src/main/resources/templates/*.html` (vistas Thymeleaf)

## 3) Páginas públicas (MVP)
- Navbar y vistas Bootstrap 5 (CDN)
- Rutas:
  - `/` Inicio
  - `/mision`
  - `/vision`
  - `/valores`
  - `/servicios`
  - `/eventos`

## 4) Seguridad – Fase 1 (usuarios en memoria)
- Dependencia: `spring-boot-starter-security`
- Usuarios demo y roles:
  - admin / admin123 → ROLE_ADMIN
  - instructor / instructor123 → ROLE_INSTRUCTOR
  - alumno / alumno123 → ROLE_ALUMNO
- Rutas protegidas de ejemplo:
  - `/admin` → ADMIN
  - `/instructor` → INSTRUCTOR
  - `/alumno` → ALUMNO
- Login por formulario default de Spring Security.

## 5) Base de datos (Laragon)
- application.properties (config actual):
```
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/rollerspeed?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```
- Crear base de datos (HeidiSQL):
  - Crear nueva BD `rollerspeed` con collation `utf8mb4_unicode_ci`.
- Script SQL incluido (opcional para usuario dedicado): `db/mysql/init.sql`
  - Crea BD `rollerspeed`, usuario `rs_user/rs_pass` y privilegios.
  - Si usas CLI y estás en PowerShell:
    - Con contraseña: `Get-Content .\db\mysql\init.sql | mysql -u root -p`
    - Sin contraseña: `Get-Content .\db\mysql\init.sql | mysql -u root`
  - O desde CMD (soporta `<`): `cmd /c "mysql -u root < db\mysql\init.sql"`
- Nota MariaDB: puedes usar dialecto `org.hibernate.dialect.MariaDBDialect` si prefieres ser estricto.

## 6) Ejecución en desarrollo
```
# En la raíz del proyecto (contiene pom.xml)
.\mvnw spring-boot:run
```
- Ver en navegador:
  - Público: `http://localhost:8080/` (+ /mision, /vision, /valores, /servicios, /eventos)
  - Protegido: `/admin`, `/instructor`, `/alumno` (pedirá login)
- DevTools habilita recarga en caliente al guardar.

## 7) Git y GitHub
- Inicializar y publicar:
```
git init
git add .
git commit -m "feat: MVP Roller Speed (Thymeleaf, Bootstrap, Security Fase 1)"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/TU_REPO.git
git push -u origin main
```

## 8) Guías y entregables
- Guion de video (≤5 min): `docs/video_guion.md`
- Plantilla de documento de entrega: `docs/entrega_plantilla.md`
  - Portada (integrantes), introducción, conclusión, enlace público al video y al repo.

## 9) Mapeo con la rúbrica
- Instalación y configuración del entorno (40 pts)
  - Evidencias: Java 17, VS Code + extensiones, configuración BD, ejecución local (README + video).
- Repositorio GIT con el PMV (20 pts)
  - Evidencia: repo con navbar y páginas funcionales.
- Sustentación en grupo (40 pts)
  - Evidencia: video siguiendo `docs/video_guion.md` + documento `docs/entrega_plantilla.md`.

## 10) Problemas comunes y soluciones
- PowerShell no acepta `<` (redirección):
  - Usar `Get-Content ... | mysql ...` o `cmd /c "mysql ... < archivo.sql"`.
- `mysql` no reconocido:
  - Agregar al PATH el cliente de Laragon o usar la ruta completa, por ej.: `"C:\\laragon\\bin\\mysql\\mysql-8.x.x-winx64\\bin\\mysql.exe"`.
- VS Code "not on the classpath":
  - Abrir la carpeta raíz del proyecto (donde está `pom.xml`).
  - Paleta: "Java: Import Java Projects" o "Maven: Reload Project".
  - "Java: Clean Java Language Server Workspace" y compilar: `.\mvnw -q -DskipTests compile`.

## 11) Próximos pasos (sugeridos – Fase 2)
- Persistencia de usuarios/roles con Spring Security + JPA (contraseñas cifradas).
- Módulos: registro de aspirantes, gestión de alumnos, instructores, clases, pagos y asistencia.
