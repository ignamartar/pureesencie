package com.pureesencie.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pureesencie.dto.Periodo;
import com.pureesencie.dto.PuntoGrafico;
import com.pureesencie.dto.Resumen;
import com.pureesencie.dto.TotalPorNombre;
import com.pureesencie.repository.GastoRepository;
import com.pureesencie.repository.VentaItemRepository;
import com.pureesencie.repository.VentaRepository;

@Service
@Transactional(readOnly = true)
public class FinanzasService {

    private static final Locale URUGUAY = Locale.of("es", "UY");
    private static final DateTimeFormatter MES_CORTO = DateTimeFormatter.ofPattern("MMM yy", URUGUAY);
    private static final DateTimeFormatter SOLO_MES = DateTimeFormatter.ofPattern("MMM", URUGUAY);

    private final VentaRepository ventaRepository;
    private final VentaItemRepository ventaItemRepository;
    private final GastoRepository gastoRepository;

    public FinanzasService(VentaRepository ventaRepository,
            VentaItemRepository ventaItemRepository,
            GastoRepository gastoRepository) {
        this.ventaRepository = ventaRepository;
        this.ventaItemRepository = ventaItemRepository;
        this.gastoRepository = gastoRepository;
    }

    // ===== Números del período =====

    public Resumen resumen(LocalDate desde, LocalDate hasta) {
        BigDecimal subtotal = ceroSiNulo(ventaItemRepository.sumarSubtotal(desde, hasta));
        BigDecimal comisiones = ceroSiNulo(ventaRepository.sumarComisiones(desde, hasta));
        BigDecimal gastos = ceroSiNulo(gastoRepository.sumarMontos(desde, hasta));
        long cantidadVentas = ventaRepository.countByFechaBetween(desde, hasta);

        return new Resumen(subtotal.subtract(comisiones), gastos, cantidadVentas);
    }

    public List<TotalPorNombre> ventasPorCanal(LocalDate desde, LocalDate hasta) {
        return ventaItemRepository.totalesPorCanal(desde, hasta);
    }

    public List<TotalPorNombre> masVendidos(LocalDate desde, LocalDate hasta) {
        return ventaItemRepository.masVendidos(desde, hasta, PageRequest.of(0, 5));
    }

    public List<TotalPorNombre> gastosPorCategoria(LocalDate desde, LocalDate hasta) {
        return gastoRepository.totalesPorCategoria(desde, hasta);
    }

    // ===== Desde cuándo hay datos =====

    public int primerAnio() {
        int actual = Year.now().getValue();
        int primeraVenta = ventaRepository.findFirstByOrderByFechaAsc()
                .map(venta -> venta.getFecha().getYear())
                .orElse(actual);
        int primerGasto = gastoRepository.findFirstByOrderByFechaAsc()
                .map(gasto -> gasto.getFecha().getYear())
                .orElse(actual);
        return Math.min(primeraVenta, primerGasto);
    }

    // ===== Gráfico =====

    public List<PuntoGrafico> serie(Periodo periodo) {
        List<PuntoGrafico> puntos = new ArrayList<>();
        switch (periodo.vista()) {
            case MES -> {
                for (int i = 11; i >= 0; i--) {
                    YearMonth mes = periodo.mes().minusMonths(i);
                    puntos.add(punto(mes.format(MES_CORTO), mes.atDay(1), mes.atEndOfMonth()));
                }
            }
            case ANIO -> {
                for (int numero = 1; numero <= 12; numero++) {
                    YearMonth mes = YearMonth.of(periodo.anio(), numero);
                    puntos.add(punto(mes.format(SOLO_MES), mes.atDay(1), mes.atEndOfMonth()));
                }
            }
            case TODO -> {
                for (int anio = periodo.anio(); anio <= Year.now().getValue(); anio++) {
                    puntos.add(punto(String.valueOf(anio), LocalDate.of(anio, 1, 1), LocalDate.of(anio, 12, 31)));
                }
            }
        }
        return puntos;
    }

    private PuntoGrafico punto(String etiqueta, LocalDate desde, LocalDate hasta) {
        Resumen resumen = resumen(desde, hasta);
        return new PuntoGrafico(etiqueta, resumen.ingresos(), resumen.gastos());
    }

    private BigDecimal ceroSiNulo(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}