# Sistema de Inventario de Activos Fijos
## Vanti S.A.S

**Evidencia:** AA2-EV01  
**Autores:** Steven Galeano - Andres Nino  
**Programa:** Analisis y Desarrollo de Software (ADSO)  
**Año:** 2024

---

## Descripcion

Sistema desarrollado en Java con conexion a base de datos MySQL mediante JDBC.
Permite registrar, consultar, actualizar y eliminar activos fijos de la empresa Vanti S.A.S.
La interfaz grafica usa Java Swing con los colores corporativos azul y gris claro.

---

## Estructura del proyecto

```
VantiInventarios/
├── src/
│   └── com/vanti/inventarios/
│       ├── Main.java
│       ├── conexion/
│       │   └── ConexionBD.java
│       ├── modelo/
│       │   ├── ActivoFijo.java
│       │   ├── Categoria.java
│       │   ├── Ubicacion.java
│       │   └── Responsable.java
│       ├── dao/
│       │   ├── IGenericoDAO.java
│       │   ├── ActivoFijoDAO.java
│       │   ├── CategoriaDAO.java
│       │   ├── UbicacionDAO.java
│       │   └── ResponsableDAO.java
│       ├── vista/
│       │   └── VentanaPrincipal.java
│       └── util/
│           ├── VantiColores.java
│           └── Validador.java
├── sql/
│   └── vanti_inventarios.sql
├── lib/
│   └── (agregar aqui mysql-connector-j-8.x.x.jar)
└── docs/
    └── REPOSITORIO.txt
```

---

## Pasos para ejecutar

**1. Crear la base de datos en MySQL:**
```sql
source sql/vanti_inventarios.sql
```

**2. Agregar el driver JDBC:**

Descargar desde https://dev.mysql.com/downloads/connector/j/ y colocar el .jar en la carpeta `lib/`.

**3. Configurar la conexion (si es necesario):**

Editar `src/com/vanti/inventarios/conexion/ConexionBD.java` y cambiar:
```java
private static final String USUARIO  = "root";
private static final String PASSWORD = "1234";
```

**4. Compilar:**
```bash
javac -cp lib/mysql-connector-j-8.x.x.jar -d out -sourcepath src src/com/vanti/inventarios/Main.java
```

**5. Ejecutar:**
```bash
java -cp "out:lib/mysql-connector-j-8.x.x.jar" com.vanti.inventarios.Main
```

---

## Funcionalidades

| Operacion  | Descripcion |
|------------|-------------|
| Insertar   | Registra un activo nuevo con todos sus datos |
| Consultar  | Muestra todos los activos; permite buscar por codigo, nombre o marca |
| Actualizar | Seleccionar un activo de la tabla, editar y guardar cambios |
| Eliminar   | Elimina el activo seleccionado con confirmacion previa |

---

## Estandares de codificacion aplicados

- **Paquetes:** minusculas con jerarquia  `com.vanti.inventarios.dao`
- **Clases:** PascalCase  `ActivoFijo`, `ConexionBD`, `VentanaPrincipal`
- **Metodos:** camelCase con verbo  `insertar()`, `cargarTabla()`, `leerFormulario()`
- **Variables:** camelCase descriptivo  `idSeleccionado`, `daoActivo`, `txtCodigo`
- **Constantes:** MAYUSCULAS_GUION_BAJO  `SQL_INSERTAR`, `AZUL_PRIMARIO`

---

## Enlace repositorio

Ver archivo: `docs/REPOSITORIO.txt`
