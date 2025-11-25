package com.utp.jeyson.proyecto_universidad;

public class ItemCarrito {
    private Long id;
    private String nombre;
    private String descripcion;
    private String imagen;
    private double precio;
    private int cantidad;
    private double descuento; // 👈 Nuevo campo

    public ItemCarrito() {}

    public ItemCarrito(Long id, String nombre, String descripcion, String imagen,
                       double precio, int cantidad) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.imagen = imagen;
        this.precio = precio;
        this.cantidad = cantidad;
        this.descuento = 0.0; // por defecto sin descuento
    }

    // ✅ Nuevo constructor con descuento
    public ItemCarrito(Long id, String nombre, String descripcion, String imagen,
                       double precio, int cantidad, double descuento) {
        this(id, nombre, descripcion, imagen, precio, cantidad);
        this.descuento = descuento;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getImagen() { return imagen; }
    public double getPrecio() { return precio; }
    public int getCantidad() { return cantidad; }
    public double getDescuento() { return descuento; }

    public void setId(Long id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public void setPrecio(double precio) { this.precio = precio; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public void setDescuento(double descuento) { this.descuento = descuento; }

    // 🧮 Total sin aplicar IGV, con descuento ya incluido
    public double getTotal() {
        double precioConDescuento = precio * (1 - descuento);
        return precioConDescuento * cantidad;
    }
}
