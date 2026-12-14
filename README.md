# Sistema de subastas online

Aplicación cliente-servidor desarrollada en Java que permite registrar usuarios, iniciar sesión, consultar artículos en
subasta y realizar pujas en tiempo real.

## Tecnologías utilizadas

- Java 20.
- Sockets TCP para la comunicación cliente-servidor.
- Hilos (`Thread`) para atender a varios clientes simultáneamente.
- `synchronized` para controlar el acceso concurrente a las pujas.
- `ObjectInputStream` y `ObjectOutputStream` para intercambiar objetos y datos.
- `java.util.logging` para registrar la auditoría de las pujas.

## Funcionalidades

- Registro de usuarios con validación de datos.
- Inicio y cierre de sesión.
- Protección de contraseñas mediante hash PBKDF2WithHmacSHA256 y salt aleatorio.
- Consulta del catálogo de artículos en subasta.
- Realización de pujas con validación del importe.
- Comprobación de firmas digitales para verificar la autenticidad e integridad de las pujas.
- Generación de identificadores únicos para las transacciones.
- Gestión de pujas aceptadas, superadas y rechazadas.
- Control de concurrencia para evitar que dos clientes sobrescriban simultáneamente el precio de un artículo.
- Registro de las operaciones en el fichero de auditoría `auditoria_pujas.log`.

## Seguridad adicional

Se ha implementado una conexión segura mediante SSL/TLS utilizando `SSLServerSocket` y `SSLSocket`.

También se han generado certificados digitales y almacenes de claves propios para configurar la conexión segura entre
cliente y servidor.

Los ficheros necesarios se encuentran en:

`src/FicherosSeguridad/`

## Ejecución

1. Abrir el proyecto en IntelliJ IDEA.
2. Comprobar que se utiliza Java 20.
3. Ejecutar primero la clase `Servidor`.
4. Ejecutar la clase `Cliente` para conectarse al servidor.
5. Se pueden ejecutar varias instancias del cliente para probar la conexión simultánea de distintos usuarios.

El servidor escucha en el puerto `6000` y utiliza `127.0.0.1` como dirección del servidor.

Es importante ejecutar la aplicación desde la raíz del proyecto para que se encuentren correctamente los ficheros de
seguridad.

## Usuarios de prueba

La aplicación incluye los siguientes usuarios iniciales:

| Usuario  | Contraseña |
|----------|------------|
| Usuario1 | Usuario1+  |
| Usuario2 | Usuario2+  |
| Usuario3 | Usuario3+  |

También es posible registrar nuevos usuarios desde el menú principal.

## Auditoría

Las operaciones de puja quedan registradas en el fichero `auditoria_pujas.log`, que conserva los registros anteriores al
volver a ejecutar el servidor.