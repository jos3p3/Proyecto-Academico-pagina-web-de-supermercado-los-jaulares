# Los Jaulares — Supermercado en línea

Proyecto del curso **SC-305 Desarrollo Web y Patrones** (Grupo 4). Es la tienda en línea del supermercado
**Los Jaulares**, construida a partir del prototipo de Figma `G4_SC305_KN Wireframes` y siguiendo la misma
estructura del repositorio del curso (`aaiello-tienda-q3-26`): proyecto Spring Boot por capas
(**Controller → Service → Repository → Domain**) con vistas **Thymeleaf + Bootstrap** y persistencia con
**Hibernate/JPA** sobre **MySQL**.

![Prototipo (izquierda) vs. implementación (derecha)](docs/capturas/00-prototipo-vs-implementacion.png)

---

## 1. Descripción

El cliente puede navegar el catálogo por categorías, ver ofertas (descuentos y 2x1), buscar productos,
ver el detalle de cada producto, armar un carrito, pagar (pago simulado), seguir el estado de sus pedidos,
administrar su perfil, cambiar el idioma y pedir ayuda en la sección de soporte. El administrador cuenta
con mantenimientos (CRUD) de categorías, productos, ofertas, usuarios y pedidos.

Todas las pantallas del prototipo están implementadas y conectadas según el mapa del sitio del prototipo
([docs/mapa-del-sitio.png](docs/mapa-del-sitio.png)):

| Pantalla del prototipo | Ruta | Acceso |
|---|---|---|
| menu (inicio: categorías, carrusel de ofertas, productos) | `/` | Público |
| Barra de búsqueda | `/buscar?q=...` | Público |
| General / Opción 1 / Opción 2 (categoría con pestañas) | `/tienda/categoria/{id}?sub=...` | Público |
| Ofertas: General / 2X1 / Descuentos ("Ver más") | `/tienda/ofertas?tipo=2x1\|descuentos` | Público |
| Vista del producto (Descripción / Características) | `/tienda/producto/{id}` | Público |
| Carrito | `/carrito/listado` | Público |
| Información de pago / Confirmación de compra | `/pago/informacion` | Usuario autenticado |
| Mis pedidos (Pedidos / Pedidos anteriores, detalle y cancelar) | `/pedido/mis-pedidos` | Usuario autenticado |
| Ajustes | `/ajustes` | Público (opciones según sesión) |
| Perfil (actualizar, cambiar imagen, borrar cuenta) | `/perfil` | Usuario autenticado |
| Idioma | `/idioma` | Público |
| Política de privacidad | `/politicas` | Público |
| Soporte / FAQ / Redes sociales | `/soporte`, `/soporte/faq`, `/soporte/redes` | Público |
| Chat de soporte | `/soporte/chat` | Usuario autenticado |
| Registro / Inicio de sesión | `/registro/nuevo`, `/login` | Público |
| Recuperar contraseña / Código de verificación | `/registro/recordar`, `/registro/verificar` | Público |
| Mantenimientos (CRUD) | `/categoria/listado`, `/producto/listado`, `/oferta/listado`, `/usuario/listado`, `/pedido/listado` | Rol **ADMIN** |

## 2. Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 21 | Lenguaje |
| Spring Boot | 4.1.1 | Web MVC, Data JPA, Validation, Security, DevTools |
| Hibernate / JPA | (incluido en Spring Boot) | Mapeo objeto-relacional |
| MySQL | 8.x | Base de datos `losjaulares` |
| Thymeleaf | (incluido en Spring Boot) | Vistas y fragmentos reutilizables |
| Bootstrap | 5.3.8 (WebJar) | Grid, modales, carrusel, pestañas, toasts, tablas, formularios |
| Font Awesome | 7.3.0 (WebJar) | Íconos |
| Lombok | 1.18.48 | Getters/setters y constructores |
| Spring Security | (incluido en Spring Boot) | Inicio de sesión, roles ADMIN/USER, BCrypt, CSRF |

## 3. Estructura del proyecto

```
los-jaulares-tienda/
├── README.md
├── docs/                         # mapa del sitio del prototipo y capturas
└── losJaulares/                  # proyecto Maven (abrir esta carpeta en NetBeans)
    ├── pom.xml
    └── src/main/
        ├── java/com/tienda/
        │   ├── TiendaApplication.java
        │   ├── ProjectConfig.java          # i18n, seguridad, recursos /uploads
        │   ├── controller/                 # 13 controladores + GlobalControllerAdvice
        │   ├── service/                    # reglas de negocio con @Transactional
        │   ├── repository/                 # Spring Data JPA (consultas derivadas, JPQL y SQL nativo)
        │   └── domain/                     # entidades JPA y clases del dominio
        └── resources/
            ├── application.properties
            ├── creaTablas.sql              # crea la BD, el usuario, las tablas y los datos de ejemplo
            ├── messages*.properties        # textos en es, en, fr, de, zh, ja
            ├── static/ (css, js, img, fav)
            └── templates/                  # vistas Thymeleaf por módulo (listado.html + fragmentos.html)
```

**Capas**

- **Domain**: `Categoria`, `Producto`, `Oferta`, `Usuario`, `Rol`, `Pedido`, `DetallePedido`, `Mensaje` (entidades JPA) y
  `CarritoItem`, `DatosPago`, enumeraciones `EstadoPedido`, `TipoOferta`, `TipoEntrega`, `MetodoPago`.
- **Repository**: interfaces `JpaRepository` con consultas derivadas (ej. `findByCategoria_IdCategoriaAndActivoTrue...`),
  consultas **JPQL** (búsqueda y ofertas vigentes) y **SQL nativo** (subcategorías de una categoría).
- **Service**: `CategoriaService`, `ProductoService`, `OfertaService`, `UsuarioService`, `UsuarioDetailsService`,
  `CarritoService`, `PedidoService`, `MensajeService`, `LocalStorageService` (subida de imágenes).
- **Controller**: un controlador por módulo + `GlobalControllerAdvice` (usuario en sesión, contador del carrito).

**Modelo de datos** (`creaTablas.sql`): `categoria`, `producto`, `oferta`, `usuario`, `rol`, `usuario_rol`,
`pedido`, `detalle_pedido`, `mensaje`.

## 4. Requisitos de ejecución

- **JDK 21**
- **Maven 3.9+** (NetBeans ya lo incluye)
- **MySQL 8** y MySQL Workbench (o cualquier cliente de MySQL). También funciona con el MySQL de **XAMPP**
  (MariaDB 10.4): se inicia con *Start* en el XAMPP Control Panel y Workbench se conecta con *Continue Anyway*.
- Conexión a Internet la primera vez (Maven descarga las dependencias; las fuentes Inter/Roboto se cargan de Google Fonts)

## 5. Cómo ejecutarlo

1. **Crear la base de datos**: abrir `losJaulares/src/main/resources/creaTablas.sql` en MySQL Workbench con el
   usuario `root` y ejecutarlo completo. Crea la base `losjaulares`, el usuario `usuario_jaulares` / `Jaulares_Clave.`
   (para `'%'` y `'localhost'`), las tablas y los datos de ejemplo. Volver a ejecutarlo deja los datos como al inicio.
2. **Revisar la conexión** en `losJaulares/src/main/resources/application.properties`
   (`spring.datasource.url`, `username`, `password`).
3. **Ejecutar**:
   - NetBeans: *File → Open Project* → carpeta `losJaulares` → *Run* (clase principal `com.tienda.TiendaApplication`).
   - Consola: `cd losJaulares` y `mvn spring-boot:run`
4. Abrir **http://localhost** (puerto 80, igual que el proyecto del curso). Si el puerto 80 está ocupado o se usa
   Linux, cambiar `server.port=8080` y abrir http://localhost:8080.

**Cuentas de prueba**

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | ADMIN + USER (mantenimientos) |
| `andres` | `andres123` | USER (tiene pedidos de ejemplo) |
| `maria` | `maria123` | USER |

Tarjeta de prueba para el pago simulado: `4242 4242 4242 4242`, vencimiento futuro (ej. `12/30`), CVC `123`.

## 6. Estado del avance

**Completado**

- [x] Proyecto Spring Boot organizado en capas Controller, Service, Repository y Domain, con vistas Thymeleaf.
- [x] Conexión a MySQL mediante Hibernate/JPA (script `creaTablas.sql` con datos de ejemplo).
- [x] CRUD de **categorías**, **productos** (con imagen), **ofertas** y **usuarios** (con roles e imagen);
      mantenimiento de **pedidos** (cambio de estado y eliminación). Ventanas modales de agregar/editar y confirmación de eliminación.
- [x] Interfaz con Bootstrap fiel al prototipo: paleta y tipografías del Figma, carrusel de ofertas, pestañas,
      tarjetas, modales, toasts, formularios con validación y diseño responsivo (celular, tablet y escritorio).
- [x] Navegación coherente con el prototipo y su mapa del sitio (flecha de regreso, migas de pan, menú de Ajustes, pie de página).
- [x] Carrito en sesión con ofertas aplicadas (descuento por porcentaje y 2x1), control de existencias.
- [x] Compra: envío a domicilio o recoger en tienda, pago con tarjeta o efectivo; crea el pedido y rebaja existencias.
- [x] Mis pedidos con barra de seguimiento (Confirmado → Preparando → Enviando → Entregado), detalle y cancelación
      (devuelve las existencias). El administrador cambia el estado y el cliente lo ve actualizado.
- [x] Registro, inicio y cierre de sesión con Spring Security (contraseñas BCrypt, roles ADMIN/USER, protección CSRF).
- [x] Recuperar contraseña con código de verificación de 5 dígitos.
- [x] Perfil: actualizar datos, cambiar imagen y dar de baja la cuenta.
- [x] Soporte: FAQ, chat con respuestas automáticas guardadas en la base de datos, llamada y redes sociales.
- [x] Internacionalización: español, español (México), inglés, alemán, chino, japonés y francés.
- [x] Ejecutado y probado en Windows con Apache NetBeans 30 y el MySQL de XAMPP: compra completa, cancelación,
      CRUD de categorías/productos/ofertas/usuarios con imágenes, registro, recuperación de contraseña, perfil, chat e idiomas.

**Pendiente para próximas entregas**

- [ ] Envío real de correos (hoy el código de verificación se muestra en pantalla en "modo demostración").
- [ ] Pasarela de pago real (hoy el pago es simulado: se valida la tarjeta con el algoritmo de Luhn y solo se guardan los últimos 4 dígitos).
- [ ] Inicio de sesión con Google, Apple y Facebook (los botones muestran "próximamente").
- [ ] Rutas y permisos administrados desde la base de datos, como en el proyecto del curso.
- [ ] Almacenamiento de imágenes en la nube (Firebase); hoy se guardan en la carpeta local `uploads/`.
- [ ] Pruebas automatizadas y publicación en la nube.

## 7. Guía para la demostración (funcionamiento real)

1. **Catálogo**: en el inicio, entrar a *Carnes y pescados* → pestañas *Carnes / Pescado*; usar la barra de búsqueda (ej. `leche`).
2. **Ofertas**: *Ver más* → pestañas *2X1* y *Descuentos*. *Comprar oferta* agrega el producto al carrito.
3. **Carrito**: agregar *Yogurt* (2x1) con cantidad 2 y ver que se cobra una sola unidad; subir/bajar cantidades y eliminar.
4. **Compra**: *Finalizar compra* → pide iniciar sesión (`andres` / `andres123`) → completar envío y pago →
   aparece "Su compra se realizó con éxito" y la orden nueva en *Mis pedidos*. En el CRUD de productos se ve que bajaron las existencias.
5. **Seguimiento**: con `admin` entrar a *Administración → Pedidos* y cambiar el estado a *Enviando*; con `andres` la barra se actualiza.
6. **Cancelar**: cancelar una orden en estado Confirmado y ver que pasa a *Pedidos anteriores* y que las existencias se devuelven.
7. **CRUD**: como `admin`, agregar un producto con imagen (ej. en *Farmacia*), marcarlo como *Destacado* y verlo en el inicio;
   editarlo y eliminarlo. Repetir con categorías, ofertas y usuarios. Intentar eliminar una categoría con productos muestra el error controlado.
8. **Cuenta**: registrarse con un usuario nuevo, actualizar el perfil y cambiar la imagen; probar *Contraseña olvidada* con el código.
9. **Idioma y soporte**: *Ajustes → Idioma → English* cambia toda la interfaz; en *Soporte → Chat* enviar un mensaje (queda guardado).
10. **Seguridad**: con un usuario sin rol ADMIN abrir `/producto/listado` → *Acceso denegado*.

## 8. Capturas

| | |
|---|---|
| ![Inicio](docs/capturas/01-inicio.png) | ![Categoría](docs/capturas/02-categoria.png) |
| ![Producto](docs/capturas/03-producto.png) | ![Carrito](docs/capturas/04-carrito.png) |
| ![Pago](docs/capturas/05-pago.png) | ![Mis pedidos](docs/capturas/06-mis-pedidos.png) |
| ![Ajustes](docs/capturas/07-ajustes-admin.png) | ![CRUD productos](docs/capturas/08-crud-productos.png) |

*Capturas de las vistas Thymeleaf con los datos de `creaTablas.sql`.*

---

Prototipo: `G4_SC305_KN Wireframes` (Figma). Estructura basada en el repositorio del curso `aaiello7/aaiello-tienda-q3-26`.
Las imágenes de productos provienen del prototipo y se usan con fines académicos.
