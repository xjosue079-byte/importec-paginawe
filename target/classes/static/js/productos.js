/* ─────────────────────────
   Funciones de carrito
   ───────────────────────── */
function actualizarContador() {
  fetch('/api/carrito')
    .then(res => res.json())
    .then(data => {
      const contadorSpan = document.querySelector('.cart-count');
      if (contadorSpan) contadorSpan.innerText = data.length;
    });
}

function actualizarCarritoFlotante() {
  fetch('/api/carrito')
    .then(res => res.json())
    .then(data => {
      const cartItemsDiv = document.getElementById('cartItems');
      cartItemsDiv.innerHTML = '';
      let subtotal = 0;

      data.forEach(item => {
        subtotal += item.precio * item.cantidad;
        cartItemsDiv.insertAdjacentHTML('beforeend', `
          <div class="d-flex justify-content-between align-items-center mb-2">
            <img src="${item.imagen}" width="50" height="50" alt="${item.nombre}">
            <div class="flex-grow-1 ms-2">
              <p class="mb-1 fw-bold">${item.nombre}</p>
              <p class="mb-0">x${item.cantidad} = S/${(item.precio * item.cantidad).toFixed(2)}</p>
            </div>
            <button class="btn btn-sm btn-danger ms-2" onclick="eliminarDelCarrito(${item.id})">
              <i class="bi bi-trash"></i>
            </button>
          </div>
        `);
      });

      document.getElementById('cartSubtotal').innerText = `S/${subtotal.toFixed(2)}`;
      document.getElementById('cartDiscount').innerText = `S/0.00`;
      document.getElementById('cartTotal').innerText = `S/${subtotal.toFixed(2)}`;
    });
}

function eliminarDelCarrito(id) {
  fetch(`/api/carrito/${id}`, { method: 'DELETE' })
    .then(() => {
      actualizarContador();
      actualizarCarritoFlotante();
    });
}

function toggleCart(opening = true) {
  const cart = document.getElementById('floatingCart');
  if (opening) {
    fetch('/api/carrito')
      .then(res => res.json())
      .then(data => {
        if (data.length === 0) {
          new bootstrap.Modal(document.getElementById('emptyCartModal')).show();
          return;
        }
        cart.style.display = (cart.style.display === 'none' || cart.style.display === '') ? 'block' : 'none';
      });
  } else {
    cart.style.display = 'none';
  }
}

function scrollCarousel(direction, carouselID = 'productCarousel') {
  const container = document.getElementById(carouselID);
  container.scrollLeft += (direction === 'left' ? -320 : 320);
}

/* ─────────────────────────
   Lógica principal
   ───────────────────────── */
document.addEventListener('DOMContentLoaded', () => {
  const modal      = new bootstrap.Modal(document.getElementById('productModal'));
  const modalTitle = document.getElementById('modalProductTitle');
  const modalDesc  = document.getElementById('modalProductDescription');
  const modalPrice = document.getElementById('modalProductPrice');
  const modalImg   = document.getElementById('modalProductImage');

  /* Abrir modal con datos */
  document.querySelectorAll('.add-button').forEach(button => {
    button.addEventListener('click', e => {
      if (typeof usuarioLogueado !== 'undefined' && !usuarioLogueado) {
        e.preventDefault();
        new bootstrap.Modal(document.getElementById('loginModal')).show();
        return;
      }

      modalTitle.textContent = button.dataset.title;
      modalDesc.textContent  = button.dataset.description;
      modalPrice.textContent = button.dataset.price;
      modalImg.src           = button.dataset.img;
      modalImg.alt           = button.dataset.title;

      modal.show();
    });
  });

  /* Confirmar “Agregar al carrito” */
  const confirmBtn = document.getElementById('confirmAddToCart');
  if (confirmBtn) {
    confirmBtn.addEventListener('click', () => {
      console.log('⚡ click confirm — se ejecuta JS');

      if (typeof usuarioLogueado !== 'undefined' && !usuarioLogueado) {
        new bootstrap.Modal(document.getElementById('loginModal')).show();
        return;
      }

      const nombre      = modalTitle.textContent.trim();
      const descripcion = modalDesc.textContent.trim();
      const precio      = parseFloat(modalPrice.textContent.replace('S/', '').replace(',', '').trim());
      const imagen      = modalImg.src;

      fetch('/api/carrito/agregar', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ nombre, descripcion, imagen, precio, cantidad: 1 })
      })
      .then(res => {
        if (!res.ok) throw new Error(`status ${res.status}`);
        actualizarContador();
        actualizarCarritoFlotante();
        modal.hide();
      })
      .catch(err => console.error('🚨 Error en el fetch:', err));
    });
  }

  /* ✅ Al cargar productos.html, repintar carrito flotante desde sesión */
  actualizarContador();
  actualizarCarritoFlotante();
});

/* ─────────────────────────
   Exponer funciones globales
   ───────────────────────── */
window.actualizarContador         = actualizarContador;
window.actualizarCarritoFlotante = actualizarCarritoFlotante;
window.eliminarDelCarrito        = eliminarDelCarrito;
window.toggleCart                = toggleCart;



