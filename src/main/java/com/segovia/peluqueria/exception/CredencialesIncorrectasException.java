package com.segovia.peluqueria.exception;

/**
 * El login ha fallado porque el email no existe o la contrasena no es la suya. El handler global
 * la mapea a 401.
 *
 * <p>El mensaje es fijo a proposito: si cada caso pudiera poner el suyo, bastaria comparar las
 * respuestas para saber que emails tienen cuenta.
 */
public class CredencialesIncorrectasException extends RuntimeException {
    public CredencialesIncorrectasException() {
        super("Credenciales incorrectas.");
    }
}
