/*  carrito.js
 *  ➜  Carga y gestiona el carrito usando la API /api/carrito
 *  –  Reutiliza la misma lógica para la tabla "grande" y el carrito flotante.
 *  –  Requiere Bootstrap 5 e Icons (ya incluidos en carrito.html).
 */

document.addEventListener("DOMContentLoaded", () => {
  cargarCarrito();

  // Delegación de eventos: cambiar cantidad o borrar
  document.getElementById("cartTableBody").addEventListener("input", e => {
    if (e.target.classList.contains("qty-input")) {
      const id = e.target.dataset.id;
      const nuevaCant = parseInt(e.target.value, 10) || 1;
      actualizarCantidad(id, nuevaCant);
    }
  });

  document.getElementById("cartTableBody").addEventListener("click", e => {
    if (e.target.closest(".btn-remove")) {
      const id = e.target.closest(".btn-remove").dataset.id;
      eliminarItem(id);
    }
  });
});

/* ---------- API ---------- */

async function fetchAPI(url, options = {}) {
  const resp = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    credentials: "include",
    ...options
  });
  if (!resp.ok) throw new Error("Error en la API");
  return resp.json();
}

function cargarCarrito() {
  fetchAPI("/api/carrito")
    .then(datos => {
      renderizarTabla(datos);
      renderizarFlotante(datos);
      actualizarResumen(datos);
    })
    .catch(console.error);
}

function actualizarCantidad(id, cantidad) {
  fetchAPI(`/api/carrito/${id}`, {
    method: "PUT",
    body: JSON.stringify({ cantidad })
  }).then(cargarCarrito);
}

function eliminarItem(id) {
  fetchAPI(`/api/carrito/${id}`, { method: "DELETE" }).then(cargarCarrito);
}

/* ---------- Render ---------- */

function renderizarTabla(items) {
  const tbody = document.getElementById("cartTableBody");
  if (!tbody) return;

  tbody.innerHTML = items
    .map(
      (it, idx) => `
      <tr>
        <td>${idx + 1}</td>
        <td>
          <img src="${it.imagen}" alt="${it.nombre}" width="40" class="me-2">
          ${it.nombre}
        </td>
        <td>${it.descripcion}</td>
        <td>S/. ${it.precio.toFixed(2)}</td>
        <td style="max-width:90px">
          <input type="number" min="1" class="form-control qty-input" data-id="${it.id}" value="${it.cantidad}">
        </td>
        <td>S/. ${(it.precio * it.cantidad).toFixed(2)}</td>
        <td>
          <button class="btn btn-outline-danger btn-sm btn-remove" data-id="${it.id}">
            <i class="bi bi-trash"></i>
          </button>
        </td>
      </tr>`
    )
    .join("");
}

function renderizarFlotante(items) {
  const cont = document.getElementById("cartItems");
  if (!cont) return;

  cont.innerHTML =
    items.length === 0
      ? "<p class='text-center'>El carrito está vacío.</p>"
      : items
          .map(
            it => `
    <div class="d-flex justify-content-between align-items-center mb-2">
      <div>
        <strong>${it.nombre}</strong><br>
        <small>x${it.cantidad} — S/. ${(it.precio * it.cantidad).toFixed(2)}</small>
      </div>
      <button class="btn btn-sm btn-outline-light btn-remove" data-id="${it.id}">
        <i class="bi bi-trash"></i>
      </button>
    </div>`
          )
          .join("");
  // actualizar badge del header
  document.querySelectorAll(".cart-count").forEach(badge => {
    badge.textContent = items.length;
  });
}

function actualizarResumen(items) {
  const subtotal = items.reduce((acc, it) => acc + it.precio * it.cantidad, 0);
  const descuento = 0; // lógica de cupones / promos va aquí
  const igv = +(subtotal * 0.18).toFixed(2);
  const total = +(subtotal - descuento + igv).toFixed(2);

  asignarValor("subtotal", subtotal);
  asignarValor("descuento", descuento);
  asignarValor("igv", igv);
  asignarValor("totalPagar", total);
  document.getElementById("cartSubtotal").textContent = `S/ ${subtotal.toFixed(2)}`;
  document.getElementById("cartDiscount").textContent = `S/ ${descuento.toFixed(2)}`;
  document.getElementById("cartTotal").textContent = `S/ ${total.toFixed(2)}`;
}

function asignarValor(id, valor) {
  const el = document.getElementById(id);
  if (el) el.value = `S/. ${valor.toFixed(2)}`;
}

/* ---------- Carrito flotante ---------- */

window.toggleCart = function (mostrar = true) {
  const cart = document.getElementById("floatingCart");
  if (!cart) return;
  cart.classList.toggle("d-none", !mostrar);
  if (mostrar) cargarCarrito();
};

