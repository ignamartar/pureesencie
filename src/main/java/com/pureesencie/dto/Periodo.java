package com.pureesencie.dto;

import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public record Periodo(Vista vista, YearMonth mes, int anio, LocalDate desde, LocalDate hasta) {

    public enum Vista {
        MES, ANIO, TODO
    }

    private static final DateTimeFormatter MES_LARGO = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.of("es", "UY"));

    public static Periodo delMes(YearMonth mes) {
        return new Periodo(Vista.MES, mes, mes.getYear(), mes.atDay(1), mes.atEndOfMonth());
    }

    public static Periodo delAnio(int anio) {
        return new Periodo(Vista.ANIO, null, anio, LocalDate.of(anio, 1, 1), LocalDate.of(anio, 12, 31));
    }

    public static Periodo todo(int primerAnio) {
        return new Periodo(Vista.TODO, null, primerAnio, LocalDate.of(primerAnio, 1, 1), LocalDate.now());
    }

    public boolean esMes() {
        return vista == Vista.MES;
    }

    public boolean esAnio() {
        return vista == Vista.ANIO;
    }

    public boolean esTodo() {
        return vista == Vista.TODO;
    }

    public boolean esActual() {
        return switch (vista) {
            case MES -> mes.equals(YearMonth.now());
            case ANIO -> anio == Year.now().getValue();
            case TODO -> true;
        };
    }

    public String etiqueta() {
        return switch (vista) {
            case MES -> capitalizar(mes.format(MES_LARGO));
            case ANIO -> String.valueOf(anio);
            case TODO -> "Desde " + anio;
        };
    }

    public String tituloGrafico() {
        return switch (vista) {
            case MES -> "Últimos 12 meses";
            case ANIO -> "Mes a mes en " + anio;
            case TODO -> "Año a año";
        };
    }

    private static String capitalizar(String texto) {
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }
}