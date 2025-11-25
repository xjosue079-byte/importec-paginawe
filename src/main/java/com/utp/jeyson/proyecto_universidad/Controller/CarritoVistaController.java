package com.utp.jeyson.proyecto_universidad.Controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.utp.jeyson.proyecto_universidad.ItemCarrito;

import jakarta.servlet.http.HttpSession;

@Controller
public class CarritoVistaController {

    @SuppressWarnings("unchecked")
    @GetMapping("/carrito")
    public String mostrarCarrito(Model model, HttpSession session) {
        List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute("carrito");
        if (carrito == null) {
            carrito = new ArrayList<>();
        }

        double subtotal = 0.0;
        double descuentoTotal = 0.0;

        for (ItemCarrito item : carrito) {
            double precioOriginal = item.getPrecio();
            double descuento = item.getDescuento(); // 0.20 = 20%
            double precioDescontado = precioOriginal * (1 - descuento);

            // Cálculo basado en precio original y descuento
            double totalDescuento = precioOriginal * descuento * item.getCantidad();
            descuentoTotal += totalDescuento;

            subtotal += precioDescontado * item.getCantidad();
        }

        double igv = subtotal * 0.18;
        double totalPagar = subtotal + igv;

        model.addAttribute("carrito", carrito);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("descuento", descuentoTotal);
        model.addAttribute("igv", igv);
        model.addAttribute("totalPagar", totalPagar);

        return "carrito"; // carrito.html
    }
}


