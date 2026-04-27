package com.hotelnova.service;

import com.hotelnova.config.AppConfig;
import com.hotelnova.model.Habitacion;
import com.hotelnova.model.Reserva;
import com.hotelnova.util.AppLogger;

import java.io.*;
import java.math.RoundingMode;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportService {

    private final AppConfig config = AppConfig.getInstance();
    private final AppLogger logger = AppLogger.getInstance();
    private final HabitacionService habitacionService;
    private final ReservaService reservaService;

    public ExportService(HabitacionService habitacionService,
                         ReservaService reservaService) {
        this.habitacionService = habitacionService;
        this.reservaService = reservaService;
    }

    private String getExportPath(String filename) {
        String dir = config.getExportDir();
        try {
            Files.createDirectories(Paths.get(dir));
        } catch (IOException e) {
            logger.error("ExportService", "No se pudo crear directorio: " + e.getMessage());
        }
        return dir + filename;
    }

    public String exportarHabitaciones() {
        String path = getExportPath("habitaciones_export.csv");
        List<Habitacion> habitaciones = habitacionService.listarTodas();

        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("ID,NUMERO,TIPO,CAPACIDAD,PRECIO_NOCHE,ESTADO,ACTIVA,CREADO");
            for (Habitacion h : habitaciones) {
                String precio = h.getPrecioPorNoche() != null
                        ? h.getPrecioPorNoche().setScale(2, RoundingMode.HALF_UP).toPlainString()
                        : "";
                pw.printf("%d,%s,%s,%d,%s,%s,%s,%s%n",
                        h.getId(),
                        h.getNumero(),
                        h.getTipo().name(),
                        h.getCapacidad(),
                        precio,
                        h.getEstado().name(),
                        h.isActiva() ? "SI" : "NO",
                        h.getCreatedAt() != null
                                ? h.getCreatedAt().format(
                                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                                : "N/A");
            }
            logger.httpLog("GET", "/export/habitaciones", 200,
                           "Exportadas: " + habitaciones.size() + " habitaciones");
        } catch (IOException e) {
            logger.error("ExportService.exportarHabitaciones", e.getMessage());
            throw new RuntimeException("Error al exportar habitaciones: " + e.getMessage(), e);
        }
        return path;
    }

    public String exportarReservasActivas() {
        String path = getExportPath("reservas_activas.csv");
        List<Reserva> reservas = reservaService.listarActivas();

        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("ID,HABITACION_ID,HUESPED_ID,CHECKIN,CHECKOUT,ESTADO,COSTO_TOTAL");
            for (Reserva r : reservas) {
                pw.printf("%d,%d,%d,%s,%s,%s,%s%n",
                        r.getId(),
                        r.getHabitacionId(),
                        r.getHuespedId(),
                        r.getFechaCheckin(),
                        r.getFechaCheckout(),
                        r.getEstado().name(),
                        r.getCostoTotal() != null
                                ? r.getCostoTotal().toPlainString()
                                : "PENDIENTE");
            }
            logger.httpLog("GET", "/export/reservas", 200,
                           "Exportadas: " + reservas.size() + " reservas activas");
        } catch (IOException e) {
            logger.error("ExportService.exportarReservasActivas", e.getMessage());
            throw new RuntimeException("Error al exportar reservas: " + e.getMessage(), e);
        }
        return path;
    }
}
