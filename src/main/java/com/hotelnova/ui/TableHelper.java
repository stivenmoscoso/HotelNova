package com.hotelnova.ui;

import com.hotelnova.model.Habitacion;
import com.hotelnova.model.Huesped;
import com.hotelnova.model.Reserva;
import com.hotelnova.model.Usuario;

import java.math.RoundingMode;
import java.util.List;

public class TableHelper {

    private TableHelper() {}

    public static String habitacionesTabla(List<Habitacion> lista) {
        if (lista.isEmpty()) return "  (Sin registros)";
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s %-8s %-10s %-5s %-12s %-12s %-10s%n",
                "ID", "NÚMERO", "TIPO", "CAP.", "PRECIO/NOCHE",
                "ESTADO", "ACTIVA"));
        sb.append("-".repeat(67)).append("\n");
        for (Habitacion h : lista) {
            String precio = h.getPrecioPorNoche() != null
                    ? h.getPrecioPorNoche().setScale(2, RoundingMode.HALF_UP).toPlainString()
                    : "N/A";
            sb.append(String.format("%-6d %-8s %-10s %-5d %-12s %-12s %-10s%n",
                    h.getId(),
                    h.getNumero(),
                    h.getTipo().name(),
                    h.getCapacidad(),
                    precio,
                    "[" + h.getEstado().name() + "]",
                    h.isActiva() ? "[ACTIVO]" : "[INACTIVO]"));
        }
        return sb.toString();
    }

    public static String huespedesTabla(List<Huesped> lista) {
        if (lista.isEmpty()) return "  (Sin registros)";
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s %-20s %-20s %-15s %-10s%n",
                "ID", "NOMBRE", "EMAIL", "DOCUMENTO", "ESTADO"));
        sb.append("-".repeat(73)).append("\n");
        for (Huesped h : lista) {
            sb.append(String.format("%-6d %-20s %-20s %-15s %-10s%n",
                    h.getId(),
                    truncar(h.getNombreCompleto(), 20),
                    truncar(h.getEmail(), 20),
                    h.getDocumento(),
                    h.isActivo() ? "[ACTIVO]" : "[INACTIVO]"));
        }
        return sb.toString();
    }

    public static String usuariosTabla(List<Usuario> lista) {
        if (lista.isEmpty()) return "  (Sin registros)";
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s %-20s %-15s %-10s%n",
                "ID", "USERNAME", "ROL", "ESTADO"));
        sb.append("-".repeat(53)).append("\n");
        for (Usuario u : lista) {
            sb.append(String.format("%-6d %-20s %-15s %-10s%n",
                    u.getId(),
                    u.getUsername(),
                    u.getRol().name(),
                    u.isActivo() ? "[ACTIVO]" : "[INACTIVO]"));
        }
        return sb.toString();
    }

    public static String reservasTabla(List<Reserva> lista) {
        if (lista.isEmpty()) return "  (Sin registros)";
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s %-8s %-8s %-12s %-12s %-12s %-12s%n",
                "ID", "HAB_ID", "HUE_ID", "CHECKIN",
                "CHECKOUT", "ESTADO", "COSTO"));
        sb.append("-".repeat(72)).append("\n");
        for (Reserva r : lista) {
            sb.append(String.format("%-6d %-8d %-8d %-12s %-12s %-12s %-12s%n",
                    r.getId(),
                    r.getHabitacionId(),
                    r.getHuespedId(),
                    r.getFechaCheckin(),
                    r.getFechaCheckout(),
                    r.getEstado().name(),
                    r.getCostoTotal() != null
                            ? "$" + r.getCostoTotal().toPlainString()
                            : "PENDIENTE"));
        }
        return sb.toString();
    }

    private static String truncar(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
