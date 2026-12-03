package com.unihousing.web;

import com.unihousing.model.Solicitud;
import com.unihousing.model.TipoUsuario;
import com.unihousing.model.Usuario;
import com.unihousing.security.SesionUtil;
import com.unihousing.service.AlojamientoService;
import com.unihousing.service.CalificacionService;
import com.unihousing.service.EstadisticasService;
import com.unihousing.service.ReglaNegocioException;
import com.unihousing.service.SolicitudService;
import com.unihousing.service.UsuarioService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PerfilController {
    private final UsuarioService usuarios;
    private final CalificacionService calificaciones;
    private final EstadisticasService estadisticas;
    private final SolicitudService solicitudes;
    private final AlojamientoService alojamientos;

    public PerfilController(UsuarioService usuarios, CalificacionService calificaciones,
                            EstadisticasService estadisticas, SolicitudService solicitudes,
                            AlojamientoService alojamientos) {
        this.usuarios = usuarios;
        this.calificaciones = calificaciones;
        this.estadisticas = estadisticas;
        this.solicitudes = solicitudes;
        this.alojamientos = alojamientos;
    }

    @GetMapping("/perfil")
    public String perfil(@RequestParam(defaultValue = "resumen") String tab, Model m) {
        Usuario u = usuarios.obtener(SesionUtil.requerido().getIdUsuario());
        m.addAttribute("perfil", u);
        m.addAttribute("tab", tab);
        m.addAttribute("resumen", calificaciones.resumen(u));
        m.addAttribute("distribucion", calificaciones.distribucion(u));
        m.addAttribute("resenas", calificaciones.deUsuario(u));
        m.addAttribute("resenasDadas", calificaciones.dadas(u));
        m.addAttribute("datos", estadisticas.perfil(u));
        List<Solicitud> actividad = List.of();
        if (u.getTipoUsuario() == TipoUsuario.ESTUDIANTE) actividad = solicitudes.delEstudiante(u.getIdUsuario());
        else if (u.getTipoUsuario() == TipoUsuario.ARRENDADOR) actividad = solicitudes.recibidas(u.getIdUsuario());
        m.addAttribute("actividad", actividad.stream().limit(5).toList());
        return "perfil";
    }

    /**
     * Perfil de OTRA persona (arrendador o estudiante), visible solo con sesión iniciada.
     * Muestra calificaciones, reseñas e historial general; nunca DNI, correo ni celular.
     */
    @GetMapping("/usuarios/{id:\\d+}")
    public String perfilPublico(@PathVariable Integer id, Model m) {
        Usuario yo = SesionUtil.requerido();
        if (yo.getIdUsuario().equals(id)) return "redirect:/perfil";
        Usuario u = usuarios.obtener(id);
        if (u.esAdmin() || !u.isActivo()) throw new ReglaNegocioException("Este perfil no está disponible.");
        m.addAttribute("p", u);
        m.addAttribute("resumen", calificaciones.resumen(u));
        m.addAttribute("distribucion", calificaciones.distribucion(u));
        m.addAttribute("resenas", calificaciones.deUsuario(u));
        m.addAttribute("datos", estadisticas.publico(u));
        m.addAttribute("esArrendador", u.getTipoUsuario() == TipoUsuario.ARRENDADOR);
        m.addAttribute("publicados", u.getTipoUsuario() == TipoUsuario.ARRENDADOR ? alojamientos.publicadosDe(u.getIdUsuario()) : List.of());
        return "perfil-publico";
    }

    @PostMapping("/perfil/usuario")
    public String cambiarUsuario(@RequestParam String nombreUsuario, RedirectAttributes ra) {
        usuarios.cambiarNombreUsuario(SesionUtil.requerido().getIdUsuario(), nombreUsuario);
        ra.addFlashAttribute("ok", "Nombre de usuario actualizado.");
        return "redirect:/perfil?tab=datos";
    }

    @PostMapping("/perfil/telefono")
    public String cambiarTelefono(@RequestParam String telefono, RedirectAttributes ra) {
        usuarios.cambiarTelefono(SesionUtil.requerido().getIdUsuario(), telefono);
        ra.addFlashAttribute("ok", "Celular actualizado.");
        return "redirect:/perfil?tab=datos";
    }

    @PostMapping("/perfil/password")
    public String cambiarPassword(@RequestParam String actual, @RequestParam String nueva,
                                  @RequestParam String confirmar, RedirectAttributes ra) {
        usuarios.cambiarPassword(SesionUtil.requerido().getIdUsuario(), actual, nueva, confirmar);
        ra.addFlashAttribute("ok", "Contraseña actualizada.");
        return "redirect:/perfil?tab=seguridad";
    }
}
