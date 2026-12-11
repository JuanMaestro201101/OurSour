# Our Sour - Prueba 3

Desarrollo de Aplicaciones Móviles. Integrantes: Juan Serna y Bárbara.

Our Sour es una app para preparar cócteles en casa. El usuario guarda los ingredientes que tiene, la app le recomienda recetas según lo que tiene y también puede comprar las bases Our Sour en la tienda (carro, despacho y pago simulado).

## Carpetas

- `OurSourApp/` proyecto Android (Kotlin + Jetpack Compose)
- `OurSourBackend/` backend en Spring Boot (JWT + H2)
- `postman/` colección para probar el backend
- `video/` video de presentación
- `apk/OurSour.apk` APK release firmado
- `qr/` códigos QR que lee la app

## Qué hace cada parte

La app está conectada al backend con Retrofit (paquete `network/`):

| Funcionalidad | Dónde vive el dato |
|---|---|
| Registro e inicio de sesión | Backend (`/api/auth`), devuelve un token JWT |
| Catálogo de productos | Backend (`GET /api/products`) |
| Catálogo de ingredientes | Backend (`GET /api/ingredients`) |
| Recetas y recomendador (% de compatibilidad) | Backend (`GET /api/recipes`, `POST /api/recipes/recommend`) |
| Crear pedido (calcula envío, total y descuenta stock) | Backend (`POST /api/orders`, con token) |
| Historial de pedidos | Backend (`GET /api/orders/me`, con token), con copia en Room |
| Mi despensa, carro y favoritos | Room (base de datos local del celular) |
| Lector QR | CameraX + ZXing en el celular |

El flujo de datos es: la pantalla (`view`) llama al `viewmodel`, este al `repository`, y el repository usa Retrofit (backend) o un DAO (Room).

El backend tiene seguridad por roles: el catálogo se puede ver sin sesión, para comprar hay que tener token, y crear, editar o borrar productos, ingredientes o recetas solo lo puede hacer un ADMIN. Los errores se devuelven como JSON `{"message": "..."}`.

## Cómo probarlo

1. Levantar el backend (Java 17):
   ```
   cd OurSourBackend
   .\mvnw.cmd spring-boot:run
   ```
   En Mac/Linux es `./mvnw spring-boot:run`.
2. Abrir la app en un emulador de Android Studio (o instalar `apk/OurSour.apk` en el emulador). La app se conecta a `http://10.0.2.2:8080/`, que es el `localhost` del PC visto desde el emulador.
3. Iniciar sesión con un usuario de prueba o registrarse:
   - Cliente: `cliente@oursour.cl` / `123456`
   - Admin: `admin@oursour.cl` / `admin123`
4. Para el QR: entrar a "Escanear Botella / Código QR" y apuntar a una imagen de la carpeta `qr`. En el emulador están los botones de prueba debajo de la cámara.

La base de datos del backend es H2 en memoria: al reiniciar el backend se vuelve a cargar con los datos de prueba.

### Celular físico

El celular y el PC deben estar en la misma red Wi-Fi. Se genera el APK apuntando a la IP del PC:
```
cd OurSourApp
.\gradlew.bat assembleRelease -PapiUrl=http://IP_DEL_PC:8080/
```

## Backend

- Swagger: http://localhost:8080/swagger-ui/index.html
- H2: http://localhost:8080/h2-console (URL `jdbc:h2:mem:oursourdb`, usuario `sa`, sin clave)
- Tests: `.\mvnw.cmd test` (6 tests: el recomendador y el flujo de login, pedido y seguridad)
- Postman: ejecutar primero "Login de Consumidor"; el token queda guardado y se usa en los pedidos.

## APK release

El APK se firma con `OurSourApp/keystore/oursour-release.jks`. Las claves están en `OurSourApp/keystore.properties`. Esos dos archivos no se suben a GitHub. Para volver a generarlo:
```
cd OurSourApp
.\gradlew.bat assembleRelease
```
Queda en `OurSourApp/app/build/outputs/apk/release/app-release.apk`. Funciona desde Android 8.0 (minSdk 26).
