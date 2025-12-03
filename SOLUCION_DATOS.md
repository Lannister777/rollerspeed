# Solución: Datos no se muestran en la aplicación

## Problema Identificado

La aplicación estaba configurada para usar **H2 (base de datos en memoria)** en lugar de **MySQL**. Si ejecutaste el script SQL en MySQL pero la aplicación usa H2, los datos no se mostrarán porque son bases de datos diferentes.

## Solución Aplicada

### 1. Configuración Actualizada

He actualizado `application.properties` para usar **MySQL** por defecto:

```properties
# Configuración para MySQL (Producción)
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/rollerspeed?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=none
```

### 2. Pasos para Verificar

#### Paso 1: Verificar que MySQL esté corriendo

```bash
# Windows (PowerShell)
Get-Service -Name MySQL*

# O verificar el puerto
netstat -ano | findstr :3306
```

#### Paso 2: Verificar que la base de datos existe

```sql
-- Conectarse a MySQL
mysql -u root -p

-- Verificar que la base de datos existe
SHOW DATABASES;

-- Usar la base de datos
USE rollerspeed;

-- Verificar que las tablas existen
SHOW TABLES;

-- Verificar que hay datos
SELECT COUNT(*) FROM alumnos;
SELECT COUNT(*) FROM instructores;
SELECT COUNT(*) FROM clases;
```

#### Paso 3: Ejecutar el script SQL (si no lo has hecho)

```bash
# Desde la línea de comandos
mysql -u root -p < rollerspeed/db/mysql/schema_seed.sql

# O desde dentro de MySQL
mysql> source rollerspeed/db/mysql/schema_seed.sql;
```

#### Paso 4: Verificar la configuración de la aplicación

Asegúrate de que `application.properties` tenga:
- URL de MySQL configurada
- Usuario y contraseña correctos
- `ddl-auto=none` (para usar el esquema existente)

#### Paso 5: Reiniciar la aplicación

```bash
# Detener la aplicación si está corriendo
# Luego ejecutar:
.\mvnw.cmd spring-boot:run
```

### 3. Verificar en los Logs

Al iniciar la aplicación, deberías ver en los logs:

```
HikariPool-1 - Starting...
HikariPool-1 - Start completed.
```

Si ves errores de conexión, verifica:
- MySQL está corriendo
- La base de datos `rollerspeed` existe
- El usuario y contraseña son correctos

### 4. Verificar en la Consola

Los controladores ahora tienen logging. Revisa los logs de la aplicación cuando accedas a:
- `/admin/alumnos` - Debería mostrar: "Total de alumnos encontrados: X"
- `/admin/instructores` - Debería mostrar: "Total de instructores encontrados: X"
- `/admin/clases` - Debería mostrar: "Total de clases encontradas: X"

### 5. Si Aún No Funciona

#### Opción A: Usar H2 temporalmente (para pruebas)

Si MySQL no está disponible, puedes cambiar a H2 comentando las líneas de MySQL y descomentando las de H2 en `application.properties`. **Nota:** Los datos se perderán al reiniciar.

#### Opción B: Verificar la conexión manualmente

```java
// Puedes crear un endpoint de prueba temporal
@GetMapping("/test-db")
@ResponseBody
public String testDB() {
    try {
        long count = alumnoRepository.count();
        return "Conexión OK. Alumnos: " + count;
    } catch (Exception e) {
        return "Error: " + e.getMessage();
    }
}
```

### 6. Configuración de Contraseña MySQL

Si tu MySQL tiene contraseña, actualiza `application.properties`:

```properties
spring.datasource.password=TU_CONTRASEÑA_AQUI
```

## Checklist de Verificación

- [ ] MySQL está corriendo
- [ ] La base de datos `rollerspeed` existe
- [ ] El script SQL se ejecutó correctamente
- [ ] `application.properties` está configurado para MySQL
- [ ] La aplicación se reinició después de cambiar la configuración
- [ ] Los logs no muestran errores de conexión
- [ ] Los logs muestran el conteo de registros al acceder a las páginas

## Notas Importantes

1. **ddl-auto=none**: Esto significa que Hibernate NO modificará el esquema. Usa el esquema que ya existe en la base de datos.

2. **Si cambias a H2**: Los datos se perderán cada vez que reinicies la aplicación porque H2 es en memoria.

3. **Si usas MySQL**: Los datos persisten entre reinicios de la aplicación.

4. **Logging**: Los controladores ahora registran cuántos registros encuentran, esto te ayudará a diagnosticar problemas.

