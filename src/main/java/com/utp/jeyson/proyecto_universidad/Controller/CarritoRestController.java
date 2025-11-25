package com.utp.jeyson.proyecto_universidad.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.utp.jeyson.proyecto_universidad.ItemCarrito;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/carrito")
public class CarritoRestController {

    /* 1️⃣ Obtener carrito completo */
    @GetMapping
    @SuppressWarnings("unchecked")
    public List<ItemCarrito> obtenerCarrito(HttpSession session) {
        List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute("carrito");
        return carrito != null ? carrito : new ArrayList<>();
    }

    /* 2️⃣ Agregar producto */
    @PostMapping("/agregar")
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> agregarProducto(@RequestBody Map<String, Object> payload,
            HttpSession session) {

        Long id = payload.get("id") != null ? Long.valueOf(payload.get("id").toString()) : null;
        String nombre = (String) payload.get("nombre");
        String descripcion = (String) payload.getOrDefault("descripcion", "");
        String imagen = (String) payload.get("imagen");
        double precio = Double.parseDouble(payload.get("precio").toString());
        int cantidad = Integer.parseInt(payload.get("cantidad").toString());

        if (id == null) {
            id = (long) nombre.hashCode();
        }
        if (nombre == null || imagen == null) {
            return ResponseEntity.badRequest().body("Faltan datos del producto");
        }

        /*  ▶️ Calcular/leer descuento  */
        double descuento = 0.0; // valor entre 0‑1
        // 2a. Si el frontend envía descuento explícito
        if (payload.containsKey("descuento")) {
            descuento = Double.parseDouble(payload.get("descuento").toString());
        } else {
            // 2b. Si el nombre contiene DESCUENTO_XX
            if (nombre.toUpperCase().contains("DESCUENTO_20")) {
                descuento = 0.20;
            } else if (nombre.toUpperCase().contains("DESCUENTO_30")) {
                descuento = 0.30;
            }
        }

        List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute("carrito");
        if (carrito == null) {
            carrito = new ArrayList<>();
        }

        boolean encontrado = false;
        for (ItemCarrito item : carrito) {
            if (item.getId().equals(id)) {
                item.setCantidad(item.getCantidad() + cantidad);
                encontrado = true;
                break;
            }
        }

        if (!encontrado) {
            // Constructor con descuento (añádelo en ItemCarrito)
            carrito.add(new ItemCarrito(id, nombre, descripcion, imagen, precio, cantidad, descuento));
        }

        session.setAttribute("carrito", carrito);
        return ResponseEntity.ok().build();
    }

    /* 3️⃣ Actualizar cantidad */
    @PutMapping("/{id}")
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> actualizarCantidad(@PathVariable Long id,
            @RequestBody Map<String, Integer> payload,
            HttpSession session) {

        int nuevaCantidad = payload.getOrDefault("cantidad", 1);
        List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute("carrito");

        if (carrito != null) {
            carrito.stream()
                    .filter(i -> i.getId().equals(id))
                    .findFirst()
                    .ifPresent(i -> i.setCantidad(nuevaCantidad));

            session.setAttribute("carrito", carrito);
        }
        return ResponseEntity.ok().build();
    }

    /* 4️⃣ Eliminar producto */
    @DeleteMapping("/{id}")
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> eliminarItem(@PathVariable Long id, HttpSession session) {
        List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute("carrito");

        if (carrito != null) {
            carrito.removeIf(item -> item.getId().equals(id));
            session.setAttribute("carrito", carrito);
        }
        return ResponseEntity.ok().build();
    }
}

