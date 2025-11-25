

package com.utp.jeyson.proyecto_universidad.Controller;

import com.utp.jeyson.proyecto_universidad.Service.ProductoPublicoService;
import com.utp.jeyson.proyecto_universidad.Repository.CompraRepository;
import com.utp.jeyson.proyecto_universidad.Repository.TarjetaRepository;
import com.utp.jeyson.proyecto_universidad.Producto;
import com.utp.jeyson.proyecto_universidad.Tarjeta;
import com.utp.jeyson.proyecto_universidad.Usuario;
import com.utp.jeyson.proyecto_universidad.Compra;
import com.utp.jeyson.proyecto_universidad.ItemCarrito;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.*;

@Controller
public class MainController {

    @Autowired
    private ProductoPublicoService productoPublicoService;

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private TarjetaRepository tarjetaRepository;

    private final DecimalFormat df = new DecimalFormat("#0.00");

    @GetMapping("/")
    public String mostrarIndex(HttpSession session, Model model) {
        prepararModeloConUsuario(session, model);
        model.addAttribute("origen", "/");
        return "index";
    }

    @GetMapping("/productos")
    public String mostrarProductosConDatos(HttpSession session, Model model) {
        prepararModeloConUsuario(session, model);
        List<Producto> listComp = productoPublicoService.listarPorCategoria("Computadoras");
        List<Producto> listKey = productoPublicoService.listarPorCategoria("Teclados");

        model.addAttribute("computadoras", listComp);
        model.addAttribute("teclados", listKey);
        model.addAttribute("origen", "/productos");
        return "productos";
    }

    @GetMapping("/nosotros")
    public String mostrarNosotros(HttpSession session, Model model) {
        prepararModeloConUsuario(session, model);
        return "acerca";
    }

    @GetMapping("/contacto")
    public String mostrarContacto(HttpSession session, Model model) {
        prepararModeloConUsuario(session, model);
        return "contacto";
    }

    @SuppressWarnings("unchecked")
    @GetMapping("/boleta")
    public String mostrarBoleta(HttpSession session, Model model) {
        List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute("carritoPagado");

        if (carrito == null || carrito.isEmpty()) {
            return "redirect:/productos";
        }

        double subtotal = carrito.stream().mapToDouble(ItemCarrito::getTotal).sum();
        double descuento = subtotal > 200 ? subtotal * 0.1 : 0.0;
        double igv = (subtotal - descuento) * 0.18;
        double total = subtotal - descuento + igv;

        model.addAttribute("carrito", carrito);
        model.addAttribute("subtotal", df.format(subtotal));
        model.addAttribute("descuento", df.format(descuento));
        model.addAttribute("igv", df.format(igv));
        model.addAttribute("totalPagar", df.format(total));

        // MOSTRAR NOMBRE DEL TITULAR DE TARJETA
        String nombreTitular = (String) session.getAttribute("nombreTitular");
        model.addAttribute("nombreCliente", nombreTitular != null ? nombreTitular : "Cliente Anónimo");

        model.addAttribute("fechaCompra", LocalDateTime.now());

        return "boleta";
    }

    @PostMapping("/procesar-pago")
    public String procesarPago(@RequestParam String nombres,
                               @RequestParam String numero,
                               @RequestParam String fecha,
                               @RequestParam String cvv,
                               @RequestParam double total,
                               HttpSession session,
                               Model model) {
        Optional<Tarjeta> tarjetaOp = tarjetaRepository.findByNumeroAndFechaCaducidadAndCodSeguridad(numero, fecha, cvv);

        if (tarjetaOp.isPresent()) {
            Tarjeta tarjeta = tarjetaOp.get();

            if (tarjeta.getNombre().equalsIgnoreCase(nombres) && tarjeta.getSaldo() >= total) {
                tarjeta.setSaldo(tarjeta.getSaldo() - total);
                tarjetaRepository.save(tarjeta);

                // GUARDAR EN SESIÓN EL NOMBRE DEL TITULAR
                session.setAttribute("nombreTitular", tarjeta.getNombre());

                @SuppressWarnings("unchecked")
                List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute("carrito");
                session.setAttribute("carritoPagado", carrito);  // guardar carrito pagado
                session.setAttribute("carrito", new ArrayList<>());  // limpiar carrito original

                return "redirect:/boleta";
            }
        }

        model.addAttribute("error", "Datos de tarjeta inválidos o saldo insuficiente.");
        return "carrito";
    }

    @PostMapping("/finalizar-compra")
    public String guardarCompra(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute("carritoPagado");

        // OBTENER NOMBRE DESDE TARJETA
        String nombreCliente = (String) session.getAttribute("nombreTitular");
        if (nombreCliente == null || nombreCliente.isBlank()) {
            nombreCliente = "Cliente Anónimo";
        }

        if (carrito != null && !carrito.isEmpty()) {
            for (ItemCarrito item : carrito) {
                Compra compra = new Compra();
                compra.setNombreCliente(nombreCliente);
                compra.setFecha(LocalDateTime.now());
                compra.setProducto(item.getNombre());
                compra.setDescripcion(item.getDescripcion());
                compra.setPrecio(item.getPrecio());
                compra.setCantidad(item.getCantidad());
                compra.setTotal(item.getTotal());

                compraRepository.save(compra);
            }
            session.removeAttribute("carritoPagado");
            session.removeAttribute("nombreTitular"); // limpiar después de guardar
        }

        return "redirect:/";
    }

    private void prepararModeloConUsuario(HttpSession session, Model model) {
        Object usuarioNombreObj = session.getAttribute("usuarioNombre");
        if (usuarioNombreObj instanceof String usuarioNombre && !usuarioNombre.isBlank()) {
            model.addAttribute("usuarioNombre", usuarioNombre);
        }

        Object usuarioRolObj = session.getAttribute("usuarioRol");
        if (usuarioRolObj instanceof String usuarioRol && !usuarioRol.isBlank()) {
            model.addAttribute("usuarioRol", usuarioRol);
        }

        if (!model.containsAttribute("usuario")) {
            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setRol("USUARIO");
            model.addAttribute("usuario", nuevoUsuario);
        }
    }
}
