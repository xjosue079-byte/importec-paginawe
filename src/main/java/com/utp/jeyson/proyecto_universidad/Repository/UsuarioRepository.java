package com.utp.jeyson.proyecto_universidad.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.utp.jeyson.proyecto_universidad.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
   Usuario findByCorreo(String correo);
}
