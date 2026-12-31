package com.segovia.peluqueria.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UsuarioUpdateDTO {

    private String nombre;
    @Email(message = "El email debe ser válido")
    private String email;

    private String telefono;

    @Size(min = UsuarioRequestDTO.PASSWORD_MIN, message = "La contraseña debe tener al menos {min} caracteres")
    private String password;
}
