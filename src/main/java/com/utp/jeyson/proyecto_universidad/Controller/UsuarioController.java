package com.utp.jeyson.proyecto_universidad.Controller;
import com.utp.jeyson.proyecto_universidad.Service.UsuarioService;
import com.utp.jeyson.proyecto_universidad.Usuario;


import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String listarUsuarios(Model model) {
        List<Usuario> usuarios = usuarioService.listarTodos();
        model.addAttribute("usuarios", usuarios);
        return "usuariosBD";
    }

    @GetMapping("/nuevo")
    public String nuevoUsuario(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "formUsuario";
    }

    @GetMapping("/editar/{id}")
    public String editarUsuario(@PathVariable Long id, Model model) {
        Usuario usuario = usuarioService.obtenerPorId(id);
        model.addAttribute("usuario", usuario);
        return "formUsuario";
    }

    @PostMapping("/guardar")
    public String guardarUsuario(@Valid @ModelAttribute Usuario usuario) {
        // Si es edición y el campo contraseña viene vacío, se conserva la actual
        if (usuario.getId() != null) {
            Usuario existente = usuarioService.obtenerPorId(usuario.getId());
            if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                usuario.setPassword(existente.getPassword());
            } else {
                String hash = new BCryptPasswordEncoder().encode(usuario.getPassword());
                usuario.setPassword(hash);
            }
        } else {
            // Es nuevo → siempre hashear contraseña
            String hash = new BCryptPasswordEncoder().encode(usuario.getPassword());
            usuario.setPassword(hash);
        }

        usuarioService.guardar(usuario);
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminar(id);
        return "redirect:/admin/usuarios";
    }
}




