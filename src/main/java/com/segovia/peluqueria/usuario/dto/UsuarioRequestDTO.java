package com.segovia.peluqueria.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UsuarioRequestDTO {

    /**
     * Minimo de una contrasena nueva. Lo comparten el alta, la edicion y el restablecimiento: si
     * uno se quedara atras, seria la puerta para poner una corta. El login no lo aplica, porque
     * hay cuentas anteriores con contrasenas mas cortas.
     */
    public static final int PASSWORD_MIN = 8;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe ser válido")
    private String email;

    @Size(min = 9, max = 15, message = "El teléfono debe tener entre 9 y 15 caracteres")
    private String telefono;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = PASSWORD_MIN, message = "La contraseña debe tener al menos {min} caracteres")
    private String password;
}
