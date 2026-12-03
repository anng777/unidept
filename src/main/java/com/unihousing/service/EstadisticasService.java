package com.unihousing.service;

import com.unihousing.model.*;
import com.unihousing.repository.*;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cifras para el perfil de cada usuario y para el panel del administrador. */
@Service
@Transactional(readOnly = true)
public class EstadisticasService {

    /** Un dato para una tarjeta de estadística (etiqueta, valor, icono Font Awesome y color Bootstrap). */
    public record Dato(String etiqueta, long valor, String icono, String color) {}

    public record ResumenAdmin(
            long usuarios, long estudiantes, long arrendadores, long administradores,
            long activos, long suspendidos, long verificados, long noVerificados,
            long alojamientos, long aprobadas, long pendientes, long rechazadas, long disponibles, long ocupadas,
            long solPendientes, long solAceptadas, long solRechazadas,
            long reportesPendientes, long reportesRevisados,
            double promedio, long calificaciones) {}

    private final UsuarioRepository usuarios;
    private final AlojamientoRepository alojamientos;
    private final SolicitudRepository solicitudes;
    private final ReporteRepository reportes;
    private final CalificacionRepository calificaciones;

    public EstadisticasService(UsuarioRepository usuarios, AlojamientoRepository alojamientos, SolicitudRepository solicitudes,
                               ReporteRepository reportes, CalificacionRepository calificaciones) {
        this.usuarios = usuarios;
        this.alojamientos = alojamientos;
        this.solicitudes = solicitudes;
        this.reportes = reportes;
        this.calificaciones = calificaciones;
    }

    public ResumenAdmin admin() {
        long aprobadas = alojamientos.countByEstadoPublicacion(EstadoPublicacion.APROBADA);
        long disponibles = alojamientos.countByEstadoPublicacionAndDisponible(EstadoPublicacion.APROBADA, true);
        long verificados = usuarios.countByVerificado(true);
        long total = usuarios.count();
        Double prom = calificaciones.promedioGeneral();
        return new ResumenAdmin(
                total,
                usuarios.countByTipoUsuario(TipoUsuario.ESTUDIANTE),
                usuarios.countByTipoUsuario(TipoUsuario.ARRENDADOR),
                usuarios.countByTipoUsuario(TipoUsuario.ADMINISTRADOR),
                usuarios.countByActivo(true), usuarios.countByActivo(false),
                verificados, total - verificados,
                alojamientos.count(), aprobadas,
                alojamientos.countByEstadoPublicacion(EstadoPublicacion.PENDIENTE),
                alojamientos.countByEstadoPublicacion(EstadoPublicacion.RECHAZADA),
                disponibles, aprobadas - disponibles,
                solicitudes.countByEstado(EstadoSolicitud.PENDIENTE),
                solicitudes.countByEstado(EstadoSolicitud.ACEPTADA),
                solicitudes.countByEstado(EstadoSolicitud.RECHAZADA),
                reportes.countByEstado(EstadoReporte.PENDIENTE),
                reportes.countByEstado(EstadoReporte.REVISADO),
                prom == null ? 0 : Math.round(prom * 10) / 10.0,
                calificaciones.count());
    }

    /** Cifras visibles para otros usuarios (sin pendientes ni rechazos: solo lo que ayuda a conocer a la persona). */
    public List<Dato> publico(Usuario u) {
        List<Dato> l = new ArrayList<>();
        if (u.getTipoUsuario() == TipoUsuario.ESTUDIANTE) {
            l.add(new Dato("Reservas aceptadas", solicitudes.countByEstudianteAndEstado(u, EstadoSolicitud.ACEPTADA), "fa-circle-check", "success"));
            l.add(new Dato("Solicitudes enviadas", solicitudes.countByEstudiante(u), "fa-paper-plane", "primary"));
        } else if (u.getTipoUsuario() == TipoUsuario.ARRENDADOR) {
            l.add(new Dato("Publicaciones activas", alojamientos.countByArrendadorAndEstadoPublicacion(u, EstadoPublicacion.APROBADA), "fa-house", "primary"));
            l.add(new Dato("Reservas aceptadas", solicitudes.countByAlojamientoArrendadorAndEstado(u, EstadoSolicitud.ACEPTADA), "fa-calendar-check", "success"));
        }
        return l;
    }

    /** Tarjetas de estadísticas del perfil según el rol. */
    public List<Dato> perfil(Usuario u) {
        List<Dato> l = new ArrayList<>();
        if (u.getTipoUsuario() == TipoUsuario.ESTUDIANTE) {
            l.add(new Dato("Solicitudes enviadas", solicitudes.countByEstudiante(u), "fa-paper-plane", "primary"));
            l.add(new Dato("Pendientes", solicitudes.countByEstudianteAndEstado(u, EstadoSolicitud.PENDIENTE), "fa-hourglass-half", "warning"));
            l.add(new Dato("Aceptadas", solicitudes.countByEstudianteAndEstado(u, EstadoSolicitud.ACEPTADA), "fa-circle-check", "success"));
            l.add(new Dato("Rechazadas", solicitudes.countByEstudianteAndEstado(u, EstadoSolicitud.RECHAZADA), "fa-circle-xmark", "secondary"));
        } else if (u.getTipoUsuario() == TipoUsuario.ARRENDADOR) {
            l.add(new Dato("Publicaciones", alojamientos.countByArrendador(u), "fa-house", "primary"));
            l.add(new Dato("Aprobadas", alojamientos.countByArrendadorAndEstadoPublicacion(u, EstadoPublicacion.APROBADA), "fa-circle-check", "success"));
            l.add(new Dato("Solicitudes por responder", solicitudes.countByAlojamientoArrendadorAndEstado(u, EstadoSolicitud.PENDIENTE), "fa-hourglass-half", "warning"));
            l.add(new Dato("Reservas aceptadas", solicitudes.countByAlojamientoArrendadorAndEstado(u, EstadoSolicitud.ACEPTADA), "fa-calendar-check", "info"));
        }
        return l;
    }
}
