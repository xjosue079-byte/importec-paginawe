package com.utp.jeyson.proyecto_universidad.Service;

import java.util.List;
import com.utp.jeyson.proyecto_universidad.Producto;

public interface ProductoService {

    List<Producto> listarTodos();

    Producto obtenerPorId(Long id);

    void guardar(Producto producto);

    void eliminar(Long id);
}


