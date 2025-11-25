package com.utp.jeyson.proyecto_universidad.Controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.utp.jeyson.proyecto_universidad.Usuario;
import com.utp.jeyson.proyecto_universidad.Service.UsuarioService;
import com.utp.jeyson.proyecto_universidad.Service.JwtService;

import java.util.List;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/login")
    public String login(@ModelAttribute AuthRequest request, RedirectAttributes redirectAttrs, HttpSession session) {
        System.out.println("[LOGIN] Correo ingresado: " + request.getCorreo());
        System.out.println("[LOGIN] Password ingresada: " + request.getPassword());

        Usuario usuario = usuarioService.buscarPorCorreo(request.getCorreo());
        if (usuario == null) {
            System.out.println("[LOGIN] Usuario NO encontrado con el correo: " + request.getCorreo());
            redirectAttrs.addFlashAttribute("errorLogin", "Credenciales inválidas");
            return "redirect:/";
        }

        System.out.println("[LOGIN] Usuario encontrado: " + usuario.getCorreo());
        System.out.println("[LOGIN] Password almacenada en BD: " + usuario.getPassword());

        boolean passwordOk = usuarioService.verificarPassword(request.getPassword(), usuario.getPassword());
        System.out.println("[LOGIN] ¿Password coincide?: " + passwordOk);

        if (!passwordOk) {
            redirectAttrs.addFlashAttribute("errorLogin", "Credenciales inválidas");
            return "redirect:/";
        }

        // ✅ Generar JWT con JwtService
        String token;
        try {
            token = jwtService.generateToken(usuario);
        } catch (Exception e) {
            System.err.println("[LOGIN] Error generando el JWT: " + e.getMessage());
            redirectAttrs.addFlashAttribute("errorLogin", "Error al generar el token");
            return "redirect:/";
        }

        System.out.println("[LOGIN] JWT generado: " + token);

        // ✅ Guardar datos en la sesión (INCLUYE el objeto completo del usuario)
        session.setAttribute("usuarioNombre", usuario.getNombre());
        session.setAttribute("usuarioRol", usuario.getRol());
        session.setAttribute("jwtToken", token);
        session.setAttribute("usuario", usuario); // ✅ Esto permite usar el perfil

        // ✅ Registrar autenticación en Spring Security
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                usuario.getCorreo(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().toUpperCase()))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        System.out.println("[LOGIN] Login exitoso. Usuario autenticado: " + usuario.getNombre() + ", Rol: " + usuario.getRol());

        return "redirect:/";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("usuario") Usuario usuario, RedirectAttributes redirectAttrs) {
        if (usuarioService.correoExiste(usuario.getCorreo())) {
            redirectAttrs.addFlashAttribute("errorRegistro", "El correo ya está registrado");
            return "redirect:/";
        }

        // ✅ Rol por defecto si no se asigna
        if (usuario.getRol() == null || usuario.getRol().isBlank()) {
            usuario.setRol("USUARIO");
        }

        usuarioService.registrarUsuario(usuario);
        redirectAttrs.addFlashAttribute("mensajeRegistro", "Usuario registrado exitosamente");
        return "redirect:/";
    }
}


