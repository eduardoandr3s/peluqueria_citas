# Proposal

## Why

El login responde 400 cuando el email o la contrasena no son correctos. La app movil espera un
401 para decir «Email o contrasena incorrectos», asi que a quien se equivoca al teclear le dice
«Error de conexion» y le hace mirar la red en vez de la contrasena.

Ademas, el login comprueba si la cuenta esta desactivada **antes** que la contrasena: cualquiera
puede saber, solo con el email, que alguien tiene cuenta y que esta desactivada. Y las contrasenas
nuevas se aceptan desde 6 caracteres, que es poco para una cuenta que puede ser la del
administrador.

## What Changes

- El login con un email que no existe o una contrasena incorrecta responde **401** en vez de 400,
  con el mismo cuerpo que antes: `{"error": "Credenciales incorrectas."}`.
- El aviso de cuenta desactivada solo se da a quien acierta la contrasena. Quien no la acierta
  recibe el mismo 401 que cualquiera.
- **BREAKING**: una contrasena nueva tiene que tener al menos **8 caracteres** (antes 6). Vale para
  el registro, para restablecerla con el enlace del correo y para cambiarla al editar un usuario.
- Las contrasenas que ya existen siguen sirviendo para entrar, tengan la longitud que tengan.

**Modulos**: es **siempre-activa**. La autenticacion no va detras de ningun modulo.

## Capabilities

### New Capabilities
- `auth`: como se entra en la aplicacion y que se exige a una contrasena. En este cambio recoge que
  responde el login cuando falla y la longitud minima de una contrasena nueva.

### Modified Capabilities
(ninguna: `negocio` y `servicio` no se tocan)

## Impact

- **API**: cambia el codigo de estado de `POST /api/auth/login` cuando las credenciales no valen, y
  la validacion de `POST /api/auth/registro`, `POST /api/auth/reset`, `POST /api/usuarios` y
  `PUT /api/usuarios/{id}`.
- **Clientes ya publicados**: el panel ensena el mensaje que llega, sin mirar el codigo. La app
  movil ya instalada pasa a decir «Email o contrasena incorrectos» sin actualizarla. Los
  formularios anteriores siguen pidiendo 6 caracteres; ver design.md.
- **Base de datos**: ninguna migracion.
- **Documentacion**: los contadores de tests de los dos README y las filas que describen los tests
  de autenticacion.
