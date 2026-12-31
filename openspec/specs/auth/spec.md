# auth Specification

## Purpose
Como se entra en la aplicacion con email y contrasena, que se le cuenta a quien no consigue entrar
y que se exige a una contrasena nueva.

## Requirements

### Requirement: Unas credenciales incorrectas responden 401
El login SHALL responder 401 cuando el email no corresponde a ninguna cuenta o la contrasena no es
la de esa cuenta. Las dos respuestas MUST ser iguales en codigo y cuerpo, para que no se pueda saber
cual de los dos datos ha fallado. El cuerpo SHALL llevar el motivo en el campo `error`. Es
siempre-activa: no depende de ningun modulo.

#### Scenario: Contrasena incorrecta
- **WHEN** se inicia sesion con el email de una cuenta activa y una contrasena que no es la suya
- **THEN** la respuesta es 401 con `{"error": "Credenciales incorrectas."}`

#### Scenario: Email que no existe
- **WHEN** se inicia sesion con un email que no corresponde a ninguna cuenta
- **THEN** la respuesta es la misma que con una contrasena incorrecta

### Requirement: Que una cuenta esta desactivada solo lo sabe quien acierta su contrasena
El login SHALL avisar de que la cuenta esta desactivada solo cuando la contrasena es correcta. Con
una contrasena incorrecta, una cuenta desactivada MUST responder igual que una cuenta activa.

#### Scenario: Cuenta desactivada con la contrasena incorrecta
- **WHEN** se inicia sesion en una cuenta desactivada con una contrasena que no es la suya
- **THEN** la respuesta es 401 con `{"error": "Credenciales incorrectas."}`

#### Scenario: Cuenta desactivada con la contrasena correcta
- **WHEN** se inicia sesion en una cuenta desactivada con su contrasena
- **THEN** la respuesta es 400 con `{"error": "La cuenta se encuentra desactivada."}`

### Requirement: Una contrasena nueva tiene al menos 8 caracteres
El sistema SHALL rechazar con 400 una contrasena nueva de menos de 8 caracteres, tanto al
registrarse o crear un usuario como al restablecerla y al editar un usuario. La respuesta SHALL
llevar el motivo en el campo `password`. El login MUST NOT exigir una longitud minima, para no
dejar fuera a quien ya tenia una contrasena mas corta.

#### Scenario: Registro con 7 caracteres
- **WHEN** alguien se registra con una contrasena de 7 caracteres
- **THEN** la respuesta es 400, dice que hacen falta al menos 8 y la cuenta no se crea

#### Scenario: Registro con 8 caracteres
- **WHEN** alguien se registra con una contrasena de 8 caracteres
- **THEN** la cuenta se crea

#### Scenario: Restablecer o editar con 7 caracteres
- **WHEN** se restablece una contrasena, o se cambia al editar un usuario, con una de 7 caracteres
- **THEN** la respuesta es 400 y la contrasena anterior sigue siendo la valida

#### Scenario: Contrasena anterior mas corta
- **WHEN** alguien cuya contrasena tiene menos de 8 caracteres inicia sesion con ella
- **THEN** entra con normalidad
