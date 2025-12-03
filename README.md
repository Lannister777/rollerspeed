# Roller Speed - Sistema de Gestión de Escuela de Patinaje

Sistema web monolítico desarrollado con Spring Boot para la gestión integral de la escuela de patinaje "Roller Speed" ubicada en Santa Marta, Colombia.

## 📋 Tabla de Contenidos

- [Descripción](#descripción)
- [Características](#características)
- [Tecnologías Utilizadas](#tecnologías-utilizadas)
- [Requisitos Previos](#requisitos-previos)
- [Instalación y Configuración](#instalación-y-configuración)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Funcionalidades Implementadas](#funcionalidades-implementadas)
- [Usuarios y Roles](#usuarios-y-roles)
- [Rutas de la Aplicación](#rutas-de-la-aplicación)
- [Base de Datos](#base-de-datos)
- [Ejecución](#ejecución)
- [Desarrollo](#desarrollo)

## 🎯 Descripción

Roller Speed es una plataforma web que automatiza y optimiza la gestión de la escuela de patinaje, facilitando el acceso a la información para administradores, instructores y alumnos. El sistema permite la inscripción en línea de nuevos aspirantes, gestión de pagos, control de asistencia y consulta de horarios.

## ✨ Características

### Páginas Públicas
- **Página de Inicio**: Presentación de la escuela
- **Valores Corporativos**: 
  - Página Corporativo con información institucional
  - Misión, Visión y Valores de la escuela
- **Servicios**: Información sobre las clases y programas ofrecidos
- **Eventos**: Calendario de actividades y eventos de la escuela

### Sistema de Registro
- **Registro de Estudiantes**: Formulario en línea para inscripción de nuevos alumnos
- **Registro de Instructores**: Formulario para solicitud de instructores

### Módulo de Clases
- **Clases Disponibles**: Visualización de todas las clases con sus detalles
- **Listado de Estudiantes**: Tabla con estudiantes y sus clases inscritas
- **Calendario/Horario**: Vista de horarios de todas las clases

### Panel de Administración
- Gestión de Alumnos
- Gestión de Instructores
- Gestión de Clases
- Gestión de Inscripciones
- Control de Asistencia
- Gestión de Eventos
- Gestión de Pagos
- Gestión de Servicios

## 🛠 Tecnologías Utilizadas

- **Backend**:
  - Java 17
  - Spring Boot 3.4.1
  - Spring Security (Autenticación y Autorización)
  - Spring Data JPA (Persistencia)
  - Hibernate (ORM)

- **Frontend**:
  - Thymeleaf (Motor de plantillas)
  - Bootstrap 5.3.3 (Framework CSS)
  - HTML5, CSS3, JavaScript

- **Base de Datos**:
  - MySQL 8.0 / MariaDB (Producción)
  - H2 Database (Desarrollo/Testing)

- **Herramientas**:
  - Maven (Gestión de dependencias)
  - Spring Boot DevTools (Recarga en caliente)

## 📦 Requisitos Previos

- **Java 17** o superior
  - Verificar instalación: `java -version`
- **Maven 3.6+** (incluido en el proyecto como Maven Wrapper)
- **MySQL 8.0+** o **MariaDB** (opcional, se puede usar H2 para desarrollo)
- **IDE recomendado**: 
  - IntelliJ IDEA
  - Eclipse
  - VS Code con extensiones Java

## 🚀 Instalación y Configuración

### 1. Clonar el Repositorio

```bash
git clone https://github.com/TU_USUARIO/rollerspeed.git
cd rollerspeed/rollerspeed
```

### 2. Configurar Base de Datos

#### Opción A: Usar H2 (Base de datos en memoria - Recomendado para desarrollo)

La aplicación está configurada por defecto para usar H2. No requiere configuración adicional.

#### Opción B: Usar MySQL/MariaDB

1. Crear la base de datos:
```sql
CREATE DATABASE rollerspeed CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Editar `src/main/resources/application.properties`:
```properties
# Descomentar y configurar para MySQL
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/rollerspeed?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=TU_CONTRASEÑA
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# Comentar las líneas de H2
```

3. (Opcional) Ejecutar script de inicialización:
```bash
mysql -u root -p rollerspeed < db/mysql/schema_seed.sql
```

### 3. Compilar el Proyecto

```bash
# Windows
.\mvnw.cmd clean install

# Linux/Mac
./mvnw clean install
```

## 📁 Estructura del Proyecto

```
rollerspeed/
├── src/
│   ├── main/
│   │   ├── java/com/rollerspeed/
│   │   │   ├── RollerspeedApplication.java    # Clase principal
│   │   │   ├── InfoController.java            # Controlador de páginas públicas
│   │   │   ├── AuthController.java            # Controlador de autenticación
│   │   │   ├── SecureAreasController.java     # Controlador de áreas protegidas
│   │   │   ├── controller/
│   │   │   │   ├── RegistroController.java    # Controlador de registros
│   │   │   │   ├── ClasesController.java      # Controlador de clases
│   │   │   │   └── Admin*Controller.java     # Controladores de administración
│   │   │   ├── model/                         # Entidades JPA
│   │   │   │   ├── Alumno.java
│   │   │   │   ├── Instructor.java
│   │   │   │   ├── Clase.java
│   │   │   │   ├── Inscripcion.java
│   │   │   │   ├── Pago.java
│   │   │   │   ├── Asistencia.java
│   │   │   │   ├── Evento.java
│   │   │   │   └── Servicio.java
│   │   │   ├── repository/                   # Repositorios JPA
│   │   │   └── config/
│   │   │       ├── SecurityConfig.java        # Configuración de seguridad
│   │   │       └── CustomAuthSuccessHandler.java
│   │   └── resources/
│   │       ├── application.properties         # Configuración de la aplicación
│   │       └── templates/                    # Plantillas Thymeleaf
│   │           ├── home.html
│   │           ├── corporativo.html
│   │           ├── mision.html
│   │           ├── vision.html
│   │           ├── valores.html
│   │           ├── servicios.html
│   │           ├── eventos.html
│   │           ├── login.html
│   │           ├── registro-estudiante.html
│   │           ├── registro-instructor.html
│   │           ├── clases-estudiantes.html
│   │           ├── clases-listar.html
│   │           ├── clases-calendario.html
│   │           └── admin*.html
│   └── test/
├── db/
│   └── mysql/
│       └── schema_seed.sql                    # Script SQL de inicialización
├── pom.xml                                    # Configuración Maven
└── README.md                                  # Este archivo
```

## 🎨 Funcionalidades Implementadas

### Navegación Principal

El sistema cuenta con un navbar mejorado con dropdowns:

- **Valores Corporativos**:
  - Corporativo
  - Misión
  - Visión
  - Valores

- **Servicios**: Información sobre servicios ofrecidos

- **Eventos**: Calendario de eventos

- **Registro**:
  - Inscripción de Estudiantes
  - Inscripción de Instructor

- **Clases**:
  - Estudiantes (Clases disponibles)
  - Listar Estudiantes
  - Calendario u Horario de Clases

### Registro de Estudiantes

- Formulario completo con validación
- Campos: nombres, apellidos, fecha de nacimiento, género, email, teléfono
- Validación de email duplicado
- Mensajes de éxito/error

### Registro de Instructores

- Formulario para solicitud de instructores
- Campos: nombres, apellidos, email, teléfono, fecha de contratación
- Validación de email duplicado

### Gestión de Clases

- Visualización de clases disponibles con detalles (nivel, horario, cupo)
- Listado de estudiantes con sus clases inscritas
- Calendario/horario de todas las clases

## 👥 Usuarios y Roles

El sistema utiliza Spring Security con usuarios en memoria para la fase de desarrollo:

| Usuario     | Contraseña      | Rol        | Acceso                          |
|-------------|-----------------|------------|---------------------------------|
| admin       | admin123        | ADMIN      | Panel de administración completo |
| instructor  | instructor123   | INSTRUCTOR | Panel de instructor             |
| alumno      | alumno123       | ALUMNO     | Panel de alumno                 |

## 🛣 Rutas de la Aplicación

### Públicas (Sin autenticación)

- `GET /` - Página de inicio
- `GET /home` - Alias de inicio
- `GET /corporativo` - Información corporativa
- `GET /mision` - Misión de la escuela
- `GET /vision` - Visión de la escuela
- `GET /valores` - Valores corporativos
- `GET /servicios` - Servicios ofrecidos
- `GET /eventos` - Eventos de la escuela
- `GET /registro/estudiante` - Formulario de registro de estudiantes
- `POST /registro/estudiante` - Procesar registro de estudiantes
- `GET /registro/instructor` - Formulario de registro de instructores
- `POST /registro/instructor` - Procesar registro de instructores
- `GET /clases/estudiantes` - Clases disponibles
- `GET /clases/listar` - Listado de estudiantes
- `GET /clases/calendario` - Calendario de clases

### Protegidas (Requieren autenticación)

- `GET /login` - Página de inicio de sesión
- `POST /login` - Procesar login
- `POST /logout` - Cerrar sesión

#### Rutas de Administrador (ROLE_ADMIN)
- `GET /admin` - Panel de administración
- `GET /admin/alumnos` - Gestión de alumnos
- `GET /admin/instructores` - Gestión de instructores
- `GET /admin/clases` - Gestión de clases
- `GET /admin/inscripciones` - Gestión de inscripciones
- `GET /admin/asistencia` - Control de asistencia
- `GET /admin/eventos` - Gestión de eventos
- `GET /admin/pagos` - Gestión de pagos
- `GET /admin/servicios` - Gestión de servicios

#### Rutas de Instructor (ROLE_INSTRUCTOR)
- `GET /instructor` - Panel de instructor
- `GET /instructores` - Alias del panel

#### Rutas de Alumno (ROLE_ALUMNO)
- `GET /alumno` - Panel de alumno
- `GET /alumnos` - Alias del panel

## 💾 Base de Datos

### Modelos de Datos

- **Alumno**: Información de estudiantes
- **Instructor**: Información de instructores
- **Clase**: Clases de patinaje con horarios y niveles
- **Inscripcion**: Relación entre alumnos y clases
- **Pago**: Registro de pagos de alumnos
- **Asistencia**: Control de asistencia a clases
- **Evento**: Eventos de la escuela
- **Servicio**: Servicios ofrecidos

### Configuración de Base de Datos

La aplicación soporta dos modos:

1. **H2 (Desarrollo)**: Base de datos en memoria, se reinicia en cada ejecución
2. **MySQL/MariaDB (Producción)**: Base de datos persistente

## ▶️ Ejecución

### Ejecutar la Aplicación

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

La aplicación estará disponible en: **http://localhost:8080**

### Acceso a la Consola H2 (Solo si usas H2)

Si estás usando H2, puedes acceder a la consola de base de datos en:
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:rollerspeed`
- Usuario: `sa`
- Contraseña: (vacía)

## 🔧 Desarrollo

### Principios SOLID

El código sigue los principios SOLID:
- **S**ingle Responsibility: Cada controlador tiene una responsabilidad específica
- **O**pen/Closed: Extensible mediante herencia e interfaces
- **L**iskov Substitution: Uso correcto de interfaces y abstracciones
- **I**nterface Segregation: Interfaces específicas por funcionalidad
- **D**ependency Inversion: Inyección de dependencias mediante Spring

### Recarga en Caliente

Con Spring Boot DevTools activo, los cambios en el código se reflejan automáticamente sin reiniciar la aplicación.

### Compilar y Empaquetar

```bash
# Compilar
.\mvnw.cmd clean compile

# Ejecutar tests
.\mvnw.cmd test

# Crear JAR ejecutable
.\mvnw.cmd clean package

# Ejecutar JAR
java -jar target/rollerspeed-0.0.1-SNAPSHOT.jar
```

## 📝 Notas Adicionales

- Las contraseñas en memoria están sin cifrar (solo para desarrollo)
- En producción, se debe implementar un sistema de usuarios en base de datos
- El sistema está preparado para escalar con más funcionalidades
- Se recomienda usar HTTPS en producción

## 🤝 Contribuciones

Este es un proyecto académico desarrollado para la gestión de la escuela de patinaje Roller Speed.

## 📄 Licencia

Este proyecto es de uso educativo/académico.

---

