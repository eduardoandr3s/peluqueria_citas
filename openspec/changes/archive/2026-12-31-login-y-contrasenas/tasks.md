# Tasks

Ningun test de este cambio agenda citas, asi que no entra en juego el calendario.

## 1. Tests en rojo

- [x] 1.1 En `AuthControllerTest`, esperar `CredencialesIncorrectasException` con email inexistente y con contrasena incorrecta, dar por buena la contrasena en el caso de cuenta desactivada y anadir el de cuenta desactivada con contrasena incorrecta. Se verifica con la clase sin compilar, porque la excepcion aun no existe.
- [x] 1.2 En `AuthIntegrationTest`, anadir un test del login fallido contra la API: contrasena incorrecta, email inexistente y cuenta desactivada con contrasena incorrecta responden lo mismo, y la desactivada con la correcta lo dice. Se verifica con el test en rojo sobre el codigo anterior.
- [x] 1.3 En `AuthIntegrationTest`, anadir un test de la longitud: con 7 caracteres fallan registro, restablecer y editar y la contrasena anterior sigue valiendo; con 8 el registro funciona; y una contrasena anterior mas corta sigue entrando. Se verifica con el test en rojo sobre el codigo anterior.

## 2. Login

- [x] 2.1 Crear `CredencialesIncorrectasException` y su respuesta 401 en `GlobalExceptionHandler`. Se verifica con 1.1 compilando.
- [x] 2.2 En `AuthController.login`, comprobar la contrasena antes que el estado de la cuenta y lanzar la excepcion nueva en los dos casos de credenciales. Se verifica con 1.1 y 1.2 en verde.

## 3. Longitud de la contrasena

- [x] 3.1 Subir el minimo a 8 en `UsuarioRequestDTO`, `UsuarioUpdateDTO` y `ResetPasswordRequestDTO` con una sola constante. Se verifica con 1.3 en verde y con un `grep` de `min = 6` que no devuelve nada.

## 4. Documentacion y conjunto

- [x] 4.1 Ejecutar la suite completa segun AGENTS.md. Se verifica con 0 fallos.
- [x] 4.2 Actualizar en `README.md` y `README.es.md` los contadores (total, unitarios e integracion) y las filas de `AuthControllerTest` y `AuthIntegrationTest`. Se verifica con las cifras iguales a las de 4.1 y un `grep` de las anteriores que no devuelve nada.

## 5. Entrega

- [x] 5.1 Abrir la PR indicando el orden de publicacion (antes el frontend). Se verifica con la PR abierta y su CI en verde.
