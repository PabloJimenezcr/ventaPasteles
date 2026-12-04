package com.pablo.dulceantojo.service.impl;

import com.pablo.dulceantojo.domain.Rol;
import com.pablo.dulceantojo.domain.Usuario;
import com.pablo.dulceantojo.dto.RegistroForm;
import com.pablo.dulceantojo.repository.RolRepository;
import com.pablo.dulceantojo.repository.UsuarioRepository;
import com.pablo.dulceantojo.service.UsuarioService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;

@Service
public class UsuarioServiceImpl implements UsuarioService {
    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    @Value("${spring.mail.username:}") private String correoEmisor;
    @Value("${app.url:http://localhost:8087}") private String urlAplicacion;

    public UsuarioServiceImpl(UsuarioRepository usuarios, RolRepository roles,
                              PasswordEncoder passwordEncoder, JavaMailSender mailSender) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    @Override
    @Transactional
    public void registrar(RegistroForm formulario) {
        if (usuarios.existsByUsername(formulario.getUsername())) throw new IllegalArgumentException("Ese nombre de usuario ya está registrado.");
        if (usuarios.existsByCorreo(formulario.getCorreo())) throw new IllegalArgumentException("Ese correo ya está registrado.");
        Rol rolCliente = roles.findByNombre("CLIENTE").orElseThrow(() -> new IllegalStateException("No existe el rol CLIENTE. Importe primero el SQL."));
        Usuario usuario = new Usuario();
        usuario.setUsername(formulario.getUsername().trim());
        usuario.setNombre(formulario.getNombre().trim());
        usuario.setApellidos(formulario.getApellidos().trim());
        usuario.setCorreo(formulario.getCorreo().trim().toLowerCase());
        usuario.setPassword(passwordEncoder.encode(formulario.getPassword()));
        usuario.setActivo(false);
        usuario.setTokenActivacion(generarToken());
        usuario.setRoles(Set.of(rolCliente));
        usuarios.save(usuario);
        enviarActivacion(usuario);
    }

    private String generarToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private void enviarActivacion(Usuario usuario) {
        String enlace = urlAplicacion + "/registro/activar?token=" + usuario.getTokenActivacion();
        if (correoEmisor == null || correoEmisor.isBlank()) {
            System.out.println("[DULCE ANTOJO] Configure MAIL_USUARIO y MAIL_CLAVE para enviar correos. Enlace de activación local: " + enlace);
            return;
        }
        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, "UTF-8");
            helper.setTo(usuario.getCorreo());
            helper.setFrom(correoEmisor);
            helper.setSubject("Activa tu cuenta - Dulce Antojo");
            helper.setText("<h2>¡Gracias por registrarte!</h2><p>Para activar tu cuenta, abre este enlace:</p><p><a href='" + enlace + "'>Activar mi cuenta</a></p>", true);
            mailSender.send(mensaje);
        } catch (MessagingException ex) {
            throw new IllegalStateException("No fue posible preparar el correo de activación.", ex);
        }
    }

    @Override
    @Transactional
    public boolean activarCuenta(String token) {
        return usuarios.findByTokenActivacion(token).map(usuario -> {
            usuario.setActivo(true);
            usuario.setTokenActivacion(null);
            usuarios.save(usuario);
            return true;
        }).orElse(false);
    }

    @Override public List<Usuario> listarTodos() { return usuarios.findAll(); }
    @Override public Usuario buscar(Integer id) { return usuarios.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado")); }

    @Override
    @Transactional
    public void actualizarDesdeAdmin(Integer id, String nombre, String apellidos, String correo, String rolNombre) {
        Usuario usuario = buscar(id);
        usuario.setNombre(nombre.trim());
        usuario.setApellidos(apellidos.trim());
        usuario.setCorreo(correo.trim().toLowerCase());
        Rol rol = roles.findByNombre(rolNombre).orElseThrow(() -> new IllegalArgumentException("Rol inválido"));
        usuario.setRoles(Set.of(rol));
        usuarios.save(usuario);
    }

    @Override
    @Transactional
    public void cambiarEstado(Integer id) {
        Usuario usuario = buscar(id);
        usuario.setActivo(!usuario.isActivo());
        usuarios.save(usuario);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) { usuarios.delete(buscar(id)); }
}
