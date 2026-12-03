package com.unihousing.web;

import com.unihousing.model.EstadoPublicacion;
import com.unihousing.model.TipoUsuario;
import com.unihousing.service.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Todo /admin/** exige ROLE_ADMINISTRADOR (ver SecurityConfig). */
@Controller
@RequestMapping("/admin")
public class AdminController {
    private static final int POR_PAGINA = 10;

    private final UsuarioService usuarios;
    private final AlojamientoService alojamientos;
    private final ReporteService reportes;
    private final EstadisticasService estadisticas;

    public AdminController(UsuarioService usuarios, AlojamientoService alojamientos, ReporteService reportes,
                           EstadisticasService estadisticas) {
        this.usuarios = usuarios;
        this.alojamientos = alojamientos;
        this.reportes = reportes;
        this.estadisticas = estadisticas;
    }

    /** Contadores del menú lateral, disponibles en todas las páginas del panel. */
    @ModelAttribute("menuPendientes")
    public long menuPendientes() { return alojamientos.contarPendientes(); }

    @ModelAttribute("menuReportes")
    public long menuReportes() { return reportes.pendientes(); }

    @GetMapping
    public String panel(Model m) {
        m.addAttribute("r", estadisticas.admin());
        m.addAttribute("porRevisar", alojamientos.listarAdmin(EstadoPublicacion.PENDIENTE).stream().limit(5).toList());
        m.addAttribute("ultimosReportes", reportes.listar(com.unihousing.model.EstadoReporte.PENDIENTE).stream().limit(5).toList());
        m.addAttribute("ultimosUsuarios", usuarios.buscar(null, null, null, null,
                PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "idUsuario"))).getContent());
        m.addAttribute("seccion", "panel");
        return "admin/panel";
    }

    /* ---------------- Usuarios ---------------- */

    @GetMapping("/usuarios")
    public String listaUsuarios(@RequestParam(required = false) String q,
                                @RequestParam(required = false) String tipo,
                                @RequestParam(required = false) String estado,
                                @RequestParam(defaultValue = "1") int page, Model m) {
        TipoUsuario t = null;
        if (tipo != null && !tipo.isBlank()) {
            try { t = TipoUsuario.valueOf(tipo); } catch (IllegalArgumentException ignored) { }
        }
        Boolean activo = "ACTIVO".equals(estado) ? Boolean.TRUE : "SUSPENDIDO".equals(estado) ? Boolean.FALSE : null;
        Boolean verificado = "NO_VERIFICADO".equals(estado) ? Boolean.FALSE : null;
        if ("NO_VERIFICADO".equals(estado)) activo = null;
        var resultado = usuarios.buscar(q, t, activo, verificado,
                PageRequest.of(Math.max(page, 1) - 1, POR_PAGINA, Sort.by("idUsuario")));
        String base = PaginaVista.base("/admin/usuarios", "q", q, "tipo", tipo, "estado", estado);
        m.addAttribute("pagina", PaginaVista.de(resultado, base));
        m.addAttribute("q", q);
        m.addAttribute("tipoSel", tipo);
        m.addAttribute("estadoSel", estado);
        m.addAttribute("tipos", TipoUsuario.values());
        m.addAttribute("seccion", "usuarios");
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/activo")
    public String activo(@PathVariable Integer id, @RequestParam boolean valor, RedirectAttributes ra) {
        usuarios.cambiarActivo(id, valor);
        ra.addFlashAttribute("ok", valor ? "Usuario reactivado." : "Usuario suspendido.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/verificado")
    public String verificado(@PathVariable Integer id, @RequestParam boolean valor, RedirectAttributes ra) {
        usuarios.cambiarVerificado(id, valor);
        ra.addFlashAttribute("ok", valor ? "Cuenta marcada como verificada." : "Se quitó la verificación de la cuenta.");
        return "redirect:/admin/usuarios";
    }

    /* ---------------- Publicaciones ---------------- */

    @GetMapping("/publicaciones")
    public String publicaciones(@RequestParam(required = false) String estado,
                                @RequestParam(required = false) String q,
                                @RequestParam(defaultValue = "1") int page, Model m) {
        EstadoPublicacion e = null;
        if (estado != null && !estado.isBlank()) {
            try { e = EstadoPublicacion.valueOf(estado); } catch (IllegalArgumentException ignored) { }
        }
        var lista = alojamientos.listarAdmin(e, q);
        String base = PaginaVista.base("/admin/publicaciones", "estado", e == null ? null : e.name(), "q", q);
        m.addAttribute("pagina", PaginaVista.de(lista, page, POR_PAGINA, base));
        m.addAttribute("estadoSel", e == null ? "" : e.name());
        m.addAttribute("q", q);
        m.addAttribute("cTodas", alojamientos.listarAdmin(null).size());
        m.addAttribute("cPendientes", alojamientos.contar(EstadoPublicacion.PENDIENTE));
        m.addAttribute("cAprobadas", alojamientos.contar(EstadoPublicacion.APROBADA));
        m.addAttribute("cRechazadas", alojamientos.contar(EstadoPublicacion.RECHAZADA));
        m.addAttribute("seccion", "publicaciones");
        return "admin/publicaciones";
    }

    @PostMapping("/publicaciones/{id}/estado")
    public String estado(@PathVariable Integer id, @RequestParam EstadoPublicacion estado, RedirectAttributes ra) {
        alojamientos.cambiarEstadoPublicacion(id, estado);
        ra.addFlashAttribute("ok", "Publicación actualizada: " + estado + ".");
        return "redirect:/admin/publicaciones";
    }

    /* ---------------- Reportes ---------------- */

    @GetMapping("/reportes")
    public String listaReportes(@RequestParam(required = false) String estado, Model m) {
        com.unihousing.model.EstadoReporte e = null;
        if (estado != null && !estado.isBlank()) {
            try { e = com.unihousing.model.EstadoReporte.valueOf(estado); } catch (IllegalArgumentException ignored) { }
        }
        m.addAttribute("reportes", reportes.listar(e));
        m.addAttribute("estadoSel", e == null ? "" : e.name());
        m.addAttribute("seccion", "reportes");
        return "admin/reportes";
    }

    @PostMapping("/reportes/{id}/resolver")
    public String resolver(@PathVariable Integer id, @RequestParam String accion, RedirectAttributes ra) {
        reportes.resolver(id, accion);
        ra.addFlashAttribute("ok", switch (accion) {
            case "RECHAZAR_PUBLICACION" -> "Reporte resuelto: la publicación fue rechazada.";
            case "SUSPENDER_USUARIO" -> "Reporte resuelto: el usuario fue suspendido.";
            default -> "Reporte descartado y marcado como revisado.";
        });
        return "redirect:/admin/reportes";
    }

    @PostMapping("/reportes/{id}/revisado")
    public String revisado(@PathVariable Integer id, RedirectAttributes ra) {
        reportes.marcarRevisado(id);
        ra.addFlashAttribute("ok", "Reporte marcado como revisado.");
        return "redirect:/admin/reportes";
    }
}
