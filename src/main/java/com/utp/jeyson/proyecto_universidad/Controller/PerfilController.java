package com.utp.jeyson.proyecto_universidad.Controller;
import com.utp.jeyson.proyecto_universidad.Service.UsuarioService;
import com.utp.jeyson.proyecto_universidad.Usuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/usuario")
public class PerfilController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/perfil")
    public String mostrarPerfil(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }
        model.addAttribute("usuario", usuarioService.obtenerPorId(usuario.getId()));
        return "perfilUsuario";
    }

    @PostMapping("/actualizar")
    public String actualizarPerfil(@ModelAttribute("usuario") Usuario formUsuario, HttpSession session) {
        Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");

        if (usuarioSesion == null) {
            return "redirect:/";
        }

        Usuario usuarioBD = usuarioService.obtenerPorId(usuarioSesion.getId());

        usuarioBD.setNombre(formUsuario.getNombre());
        usuarioBD.setApellido(formUsuario.getApellido());
        usuarioBD.setCorreo(formUsuario.getCorreo());
        usuarioBD.setTelefono(formUsuario.getTelefono());
        usuarioBD.setDireccion(formUsuario.getDireccion());

        if (formUsuario.getPassword() != null && !formUsuario.getPassword().isBlank()) {
            usuarioBD.setPassword(passwordEncoder.encode(formUsuario.getPassword()));
        }

        usuarioService.guardar(usuarioBD);
        session.setAttribute("usuario", usuarioBD);

        return "redirect:/usuario/perfil?actualizado";
    }
}



