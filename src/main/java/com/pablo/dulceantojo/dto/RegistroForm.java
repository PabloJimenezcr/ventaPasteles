package com.pablo.dulceantojo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistroForm {
    @NotBlank(message = "Escriba su nombre")
    @Size(max = 40)
    private String nombre;

    @NotBlank(message = "Escriba sus apellidos")
    @Size(max = 60)
    private String apellidos;

    @NotBlank(message = "Escoja un nombre de usuario")
    @Size(max = 30)
    private String username;

    @NotBlank(message = "Escriba su correo")
    @Email(message = "Ingrese un correo válido")
    @Size(max = 75)
    private String correo;

    @NotBlank(message = "Escriba una contraseña")
    @Size(min = 8, max = 60, message = "La contraseña debe tener al menos 8 caracteres")
    private String password;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
