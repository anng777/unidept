// Gráficos del panel (Chart.js) y modal de detalle de usuario.
(function () {
  if (window.Chart) {
    document.querySelectorAll('canvas[data-chart]').forEach(function (c) {
      var valores = c.getAttribute('data-valores').split(',').map(Number);
      var tipo = c.getAttribute('data-chart');
      new Chart(c, {
        type: tipo,
        data: { labels: c.getAttribute('data-labels').split(','), datasets: [{ data: valores, backgroundColor: c.getAttribute('data-colores').split(','), borderWidth: 0 }] },
        options: {
          responsive: true, maintainAspectRatio: false,
          plugins: { legend: { display: tipo === 'doughnut', position: 'bottom' } },
          scales: tipo === 'bar' ? { y: { beginAtZero: true, ticks: { precision: 0 } } } : {}
        }
      });
    });
  }

  var modal = document.getElementById('modalUsuario');
  if (modal) {
    modal.addEventListener('show.bs.modal', function (e) {
      var b = e.relatedTarget; if (!b) return;
      ['nombre', 'usuario', 'dni', 'email', 'telefono', 'rol', 'estado', 'registro'].forEach(function (k) {
        var el = document.getElementById('mu-' + k);
        if (el) el.textContent = b.getAttribute('data-' + k) || '—';
      });
    });
  }
})();
