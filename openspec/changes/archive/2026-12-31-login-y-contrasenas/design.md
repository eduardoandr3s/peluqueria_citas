# Design

## Context

El login vive en `AuthController`: busca la cuenta, mira si esta activa y despues compara la
contrasena. Los tres fallos lanzan `IllegalArgumentException`, que el manejador global convierte en
400. El 401 ya tiene un significado en la API, «no hay una sesion valida», y lo usan el punto de
entrada de Spring Security y `InvalidRefreshTokenException`.

La longitud de la contrasena se valida con `@Size` en tres DTOs: `UsuarioRequestDTO`,
`UsuarioUpdateDTO` y `ResetPasswordRequestDTO`. `LoginRequestDTO` solo pide que no este vacia.

## Goals / Non-Goals

**Goals:**
- Que el fallo mas comun del login se distinga por el codigo, sin leer el texto.
- Que las tres entradas de una contrasena nueva pidan lo mismo.

**Non-Goals:**
- Exigir mayusculas, numeros o simbolos. Alarga menos de lo que molesta; lo que cuenta es la
  longitud.
- Obligar a cambiar las contrasenas que ya existen. Solo se guarda su hash, asi que no se sabe
  cuales son cortas.
- Limitar los intentos de login.

## Decisions

### 1. Una excepcion propia, `CredencialesIncorrectasException`, que responde 401

Sigue el patron de `InvalidRefreshTokenException`: una clase en `exception` y su metodo en
`GlobalExceptionHandler`. El mensaje va fijo en la clase, asi las dos causas no pueden acabar
diciendo cosas distintas.

- *Descartado: seguir en 400 y cambiar solo la app.* Arreglaria las versiones nuevas, pero no las
  instaladas, que ya saben tratar un 401.
- *Descartado: `BadCredentialsException` de Spring Security.* El login no pasa por su cadena de
  autenticacion, y una excepcion suya lanzada desde el controlador confundiria sobre quien decide.

### 2. La cuenta desactivada sigue en 400

Con la contrasena correcta no es un problema de credenciales, y un 401 haria que la app dijera
«Email o contrasena incorrectos» a quien los ha puesto bien. Solo cambia el orden: primero la
contrasena y despues el estado.

- *Descartado: responder 401 tambien aqui y no avisar nunca.* Dejaria a quien tiene la cuenta
  desactivada probando contrasenas sin saber que tiene que llamar al negocio.

### 3. El minimo, en una constante compartida

Los tres `@Size` leen `UsuarioRequestDTO.PASSWORD_MIN`. Hoy son tres numeros sueltos, y el fallo
facil es subir dos y olvidar el tercero, que seria justo la puerta para poner una contrasena corta.

- *Descartado: una anotacion propia que agrupe la validacion.* Es mas codigo para el mismo efecto.

No hay modelo de datos que tocar ni cache que invalidar.

## Risks / Trade-offs

- [Los formularios anteriores siguen diciendo que bastan 6] → Con 6 o 7 caracteres, el panel y la
  web anteriores ensenan un motivo que despista al restablecer («el enlace no es valido»). Por eso
  se publica antes el frontend. La app instalada dira «Revisa los datos introducidos» al
  registrarse hasta que se actualice.
- [Algun cliente podria depender del 400 del login] → Los que hay son el panel, la app y
  `scripts/alta-cliente.sh`, y ninguno lo mira.

## Migration Plan

Sin migracion de datos. Se despliega solo al fusionar en `main`, despues de publicar el frontend con
el minimo nuevo. Para deshacerlo basta revertir el commit: las contrasenas creadas entretanto siguen
siendo validas.
