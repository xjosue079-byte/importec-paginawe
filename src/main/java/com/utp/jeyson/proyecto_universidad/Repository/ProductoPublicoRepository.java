package com.utp.jeyson.proyecto_universidad.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.utp.jeyson.proyecto_universidad.Producto;

public interface ProductoPublicoRepository extends JpaRepository<Producto, Long> {

    /**
     * Devuelve productos cuya columna `categoria` coincida exactamente.
     * El campo `categoria` debe existir en la entidad Producto.
     */
    List<Producto> findByCategoria(String categoria);
}

