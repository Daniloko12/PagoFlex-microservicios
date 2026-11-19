package com.pagoflex.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ClavesTest {

    @Test
    void normalizarRut_dejaPuntosYGuion() {
        assertEquals("15.834.207-3", Claves.normalizarRut("158342073"));
        assertEquals("16.248.317-K", Claves.normalizarRut("16248317-k"));
        assertEquals("1-9", Claves.normalizarRut("1-9"));
        assertEquals("9", Claves.normalizarRut(" 9 "));
    }

    @Test
    void hashClave_esElMismoAunqueElRutVengaEscritoDistinto() {
        String hash = Claves.hashClave("15.834.207-3", "Pago#2026");

        assertEquals(64, hash.length());
        assertEquals(hash, Claves.hashClave("158342073", "Pago#2026"));
        assertNotEquals(hash, Claves.hashClave("15.834.207-3", "Pago#2027"));
    }

    @Test
    void hashCodigo_dependeDelUsuarioYDelCodigo() {
        assertEquals(Claves.hashCodigo(1, "123456"), Claves.hashCodigo(1, "123456"));
        assertNotEquals(Claves.hashCodigo(1, "123456"), Claves.hashCodigo(2, "123456"));
    }

    @Test
    void claveSegura_exigeLosCincoRequisitos() {
        assertTrue(Claves.claveSegura("Pago#2026"));
        assertFalse(Claves.claveSegura(null));
        assertFalse(Claves.claveSegura("Pa#1"));
        assertFalse(Claves.claveSegura("Pago#20262026202620262026"));
        assertFalse(Claves.claveSegura("Pago #2026"));
        assertFalse(Claves.claveSegura("pago#2026"));
        assertFalse(Claves.claveSegura("PAGO#2026"));
        assertFalse(Claves.claveSegura("Pago#pago"));
        assertFalse(Claves.claveSegura("Pago2026x"));
    }
}
