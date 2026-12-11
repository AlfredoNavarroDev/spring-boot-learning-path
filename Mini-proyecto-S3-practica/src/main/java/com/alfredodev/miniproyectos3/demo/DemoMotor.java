package com.alfredodev.miniproyectos3.demo;

import com.alfredodev.miniproyectos3.funcional.ComposicionPredicados;
import com.alfredodev.miniproyectos3.modelo.Cliente;
import com.alfredodev.miniproyectos3.modelo.Transaccion;
import com.alfredodev.miniproyectos3.motor.MotorValidacion;
import com.alfredodev.miniproyectos3.reglas.ReglasFraude;
import com.alfredodev.miniproyectos3.repositorio.CatalogoClientes;
import com.alfredodev.miniproyectos3.streams.ReporteTransacciones;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Disparador: corre cada Paso ya implementado contra el mismo historial de 10
 * transacciones. Arranca con solo el bloque PASO 2 activo — descomentá el
 * resto a medida que completes cada Paso (ver README).
 */
public class DemoMotor {

    public static void main(String[] args) {
        CatalogoClientes catalogo = catalogo();
        List<Transaccion> historial = historial();

        // ===== PASO 2: Optional (CatalogoClientes.buscar) =====
        System.out.println("===== OPTIONAL: catálogo de clientes =====");
        System.out.println("buscar(\"María\") -> " + catalogo.buscar("María")
                .map(c -> c.nombre() + (c.esVip() ? " (VIP)" : ""))
                .orElse("No encontrado"));
        System.out.println("buscar(\"Nadie\") -> " + catalogo.buscar("Nadie")
                .map(Cliente::nombre)
                .orElse("No encontrado"));
        // ===== FIN PASO 2 =====

        // TODO: descomentá este bloque completo cuando termines los Pasos 4 y 5 (ver README)
        /*
        // ===== PASO 4-5: MotorValidacion + ReglasFraude =====
        MotorValidacion motor = new MotorValidacion(
                ReglasFraude.montoSobreLimite(),
                ReglasFraude.paisBloqueado(),
                ReglasFraude.horarioInusual(),
                ReglasFraude.velocityCheck(historial));

        System.out.println();
        System.out.println("===== MOTOR DE VALIDACIÓN (10 transacciones) =====");
        for (Transaccion tx : historial) {
            List<String> motivos = motor.evaluar(tx);
            System.out.printf("%-8s | %-4s | %8.2f | %s%n",
                    tx.cliente(), tx.pais(), tx.monto(),
                    motivos.isEmpty() ? "APROBADA" : "RECHAZADA: " + motivos);
        }
        // ===== FIN PASO 4-5 =====
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 3 (requiere también los Pasos 4-5 ya hechos, ver README)
        /*
        // ===== PASO 3: ComposicionPredicados.alertaManual =====
        Predicate<Transaccion> alerta = ComposicionPredicados.alertaManual(catalogo);
        Transaccion sospechosa = historial.get(1); // Carlos, 12000, PE
        System.out.println();
        System.out.println("===== PREDICATE COMPUESTO: alertaManual =====");
        System.out.println(sospechosa.cliente() + " dispara alerta? -> " + alerta.test(sospechosa));
        // ===== FIN PASO 3 =====
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 6 (ver README)
        /*
        // ===== PASO 6: ReporteTransacciones (Stream API) =====
        System.out.println();
        System.out.println("===== STREAM API: total por cliente =====");
        Map<String, Double> totales = ReporteTransacciones.totalPorCliente(historial);
        totales.forEach((cliente, total) ->
                System.out.printf("%-8s -> %.2f%n", cliente, total));
        // ===== FIN PASO 6 =====
        */
    }

    private static CatalogoClientes catalogo() {
        return new CatalogoClientes(Map.of(
                "María", new Cliente("María", true),
                "Carlos", new Cliente("Carlos", false),
                "Lucía", new Cliente("Lucía", false),
                "Pedro", new Cliente("Pedro", false)));
    }

    private static List<Transaccion> historial() {
        return List.of(
                new Transaccion(500, "PE", LocalDateTime.of(2026, 9, 15, 10, 30), "María", "web"),
                new Transaccion(12_000, "PE", LocalDateTime.of(2026, 9, 15, 11, 0), "Carlos", "app"),
                new Transaccion(2_000, "PRK", LocalDateTime.of(2026, 9, 15, 11, 5), "Lucía", "web"),
                new Transaccion(3_000, "PE", LocalDateTime.of(2026, 9, 15, 2, 10), "Pedro", "app"),
                new Transaccion(800, "PE", LocalDateTime.of(2026, 9, 15, 10, 30, 15), "María", "web"),
                new Transaccion(900, "PE", LocalDateTime.of(2026, 9, 15, 10, 30, 30), "María", "app"),
                new Transaccion(950, "PE", LocalDateTime.of(2026, 9, 15, 10, 30, 45), "María", "web"),
                new Transaccion(7_000, "PE", LocalDateTime.of(2026, 9, 15, 13, 45), "Carlos", "web"),
                new Transaccion(1_500, "SYR", LocalDateTime.of(2026, 9, 15, 16, 20), "Lucía", "app"),
                new Transaccion(2_200, "PE", LocalDateTime.of(2026, 9, 15, 18, 5), "Pedro", "web"));
    }
}
