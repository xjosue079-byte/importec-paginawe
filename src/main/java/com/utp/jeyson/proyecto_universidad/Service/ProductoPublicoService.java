
package com.utp.jeyson.proyecto_universidad.Service;

import java.util.List;
import com.utp.jeyson.proyecto_universidad.Producto;

public interface ProductoPublicoService {

    // Devuelve todos los productos
    List<Producto> listarTodos();

    // Devuelve productos filtrados por categoría
    List<Producto> listarPorCategoria(String categoria);
}


