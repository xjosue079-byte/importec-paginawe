
document.addEventListener("DOMContentLoaded", function() {
  const searchBox = document.querySelector('.search-box');
  if (!searchBox) return; // Evita errores si no existe la barra de búsqueda

  searchBox.addEventListener('submit', function(e) {
    e.preventDefault();
    const searchTerm = document.getElementById('catalogSearch').value.trim().toLowerCase();
    let anyMatch = false;

    document.querySelectorAll('.carousel-container').forEach(container => {
      let hasVisibleProduct = false;

      container.querySelectorAll('.product-card').forEach(card => {
        const title = card.querySelector('.product-title').textContent.toLowerCase();
        const match = title.includes(searchTerm);
        card.style.display = match ? '' : 'none';
        if (match) hasVisibleProduct = true;
      });

      container.closest('.carousel-section').style.display = hasVisibleProduct ? '' : 'none';

      if (hasVisibleProduct) anyMatch = true;
    });

    if (!anyMatch) {
      alert(`No se encontraron productos para: "${searchTerm}"`);
    }
  });
});
