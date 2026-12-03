(function () {
  var n = document.getElementById('nueva'), c = document.getElementById('confirmar');
  if (n && c) {
    function revisar() { c.setCustomValidity(c.value && c.value !== n.value ? 'no coincide' : ''); }
    n.addEventListener('input', revisar); c.addEventListener('input', revisar);
  }
  var tel = document.getElementById('telefono');
  if (tel) tel.addEventListener('input', function () { tel.value = tel.value.replace(/\D/g, '').slice(0, 9); });
})();
