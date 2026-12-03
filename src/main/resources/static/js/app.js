// Notificaciones (campanita): consulta periódicamente mensajes sin leer y solicitudes pendientes.
(function () {
  var nav = document.querySelector('nav[data-auth="true"]');
  if (!nav) return;
  var url = nav.getAttribute('data-url');
  function pintar(id, n) {
    var el = document.getElementById(id);
    if (!el) return;
    el.textContent = n;
    el.classList.toggle('d-none', !(n > 0));
  }
  function consultar() {
    fetch(url, { credentials: 'same-origin' })
      .then(function (r) { return r.ok ? r.json() : null; })
      .then(function (d) { if (d) { pintar('badge-msg', d.mensajes); pintar('badge-sol', d.solicitudes); } })
      .catch(function () {});
  }
  consultar();
  setInterval(consultar, 20000);
})();


// ---------- Componentes Bootstrap compartidos ----------
(function () {
  // Popovers y tooltips
  if (window.bootstrap) {
    document.querySelectorAll('[data-bs-toggle="popover"]').forEach(function (el) { new bootstrap.Popover(el); });
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(function (el) { new bootstrap.Tooltip(el); });
  }

  // Validación de formularios de Bootstrap (clase .needs-validation + novalidate)
  document.querySelectorAll('form.needs-validation').forEach(function (f) {
    f.addEventListener('submit', function (e) {
      if (!f.checkValidity()) { e.preventDefault(); e.stopPropagation(); }
      f.classList.add('was-validated');
    });
  });

  // Mostrar/ocultar contraseña: <button data-ver-clave="#idDelInput">
  document.querySelectorAll('[data-ver-clave]').forEach(function (b) {
    b.addEventListener('click', function () {
      var i = document.querySelector(b.getAttribute('data-ver-clave'));
      if (!i) return;
      var ver = i.type === 'password';
      i.type = ver ? 'text' : 'password';
      b.querySelector('i').className = ver ? 'fa-regular fa-eye-slash' : 'fa-regular fa-eye';
    });
  });

  // Confirmación con modal: <form data-confirm="¿Seguro?">
  var modalEl = document.getElementById('modalConfirmar');
  if (!modalEl || !window.bootstrap) return;
  var modal = new bootstrap.Modal(modalEl), pendiente = null;
  document.addEventListener('submit', function (e) {
    var f = e.target;
    if (!f.getAttribute || !f.getAttribute('data-confirm') || f.__confirmado) return;
    if (e.defaultPrevented) return;            // la validación ya lo detuvo
    e.preventDefault();
    pendiente = f;
    document.getElementById('modalConfirmarTexto').textContent = f.getAttribute('data-confirm');
    modal.show();
  });
  document.getElementById('modalConfirmarOk').addEventListener('click', function () {
    if (!pendiente) return;
    pendiente.__confirmado = true;
    modal.hide();
    pendiente.submit();
  });
})();
