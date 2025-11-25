package com.utp.jeyson.proyecto_universidad.Service;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.utp.jeyson.proyecto_universidad.Producto;
import com.utp.jeyson.proyecto_universidad.Repository.ProductoPublicoRepository;


@Service
public class ProductoPublicoServiceImpl implements ProductoPublicoService {

    @Autowired
    private ProductoPublicoRepository productoPublicoRepository;

    @Override
    public List<Producto> listarTodos() {
        return productoPublicoRepository.findAll();
    }

    @Override
    public List<Producto> listarPorCategoria(String categoria) {
        return productoPublicoRepository.findByCategoria(categoria);
    }
}




