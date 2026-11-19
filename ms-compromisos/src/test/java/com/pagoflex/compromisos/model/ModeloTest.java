package com.pagoflex.compromisos.model;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ModeloTest {

    @Test
    void anulacion_guardaSusDatos() {
        Anulacion anulacion = new Anulacion();
        anulacion.setIdCompromiso(101);
        anulacion.setIdAdministrador(102);
        anulacion.setMotivo("valor 3");
        anulacion.setComentario("valor 4");
        anulacion.setFecha(LocalDateTime.of(2026, 10, 6, 10, 5));

        assertEquals(101, anulacion.getIdCompromiso());
        assertEquals(102, anulacion.getIdAdministrador());
        assertEquals("valor 3", anulacion.getMotivo());
        assertEquals("valor 4", anulacion.getComentario());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 5), anulacion.getFecha());
    }

    @Test
    void boleta_guardaSusDatos() {
        Boleta boleta = new Boleta();
        boleta.setIdCompromiso(106);
        boleta.setImagen(new byte[]{1, 2, 3});
        boleta.setFechaRegistro(LocalDateTime.of(2026, 10, 6, 10, 8));

        assertEquals(106, boleta.getIdCompromiso());
        assertArrayEquals(new byte[]{1, 2, 3}, boleta.getImagen());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 8), boleta.getFechaRegistro());
    }

    @Test
    void compromiso_guardaSusDatos() {
        Compromiso compromiso = new Compromiso();
        compromiso.setIdCompromiso(109);
        compromiso.setFolio("valor 10");
        compromiso.setIdUsuarioFinal(111);
        compromiso.setIdEmpresa(112);
        compromiso.setConcepto("valor 13");
        compromiso.setNumeroCuota(114);
        compromiso.setTotalCuotas(115);
        compromiso.setMonto(116);
        compromiso.setFechaVencimiento(LocalDate.of(2026, 10, 18));
        compromiso.setEstado("valor 18");
        compromiso.setRecargoAplicado(119);
        compromiso.setFechaCambioEstado(LocalDateTime.of(2026, 10, 6, 10, 20));
        compromiso.setIdAdminRegistro(121);
        compromiso.setFechaRegistro(LocalDateTime.of(2026, 10, 6, 10, 22));

        assertEquals(109, compromiso.getIdCompromiso());
        assertEquals("valor 10", compromiso.getFolio());
        assertEquals(111, compromiso.getIdUsuarioFinal());
        assertEquals(112, compromiso.getIdEmpresa());
        assertEquals("valor 13", compromiso.getConcepto());
        assertEquals(114, compromiso.getNumeroCuota());
        assertEquals(115, compromiso.getTotalCuotas());
        assertEquals(116, compromiso.getMonto());
        assertEquals(LocalDate.of(2026, 10, 18), compromiso.getFechaVencimiento());
        assertEquals("valor 18", compromiso.getEstado());
        assertEquals(119, compromiso.getRecargoAplicado());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 20), compromiso.getFechaCambioEstado());
        assertEquals(121, compromiso.getIdAdminRegistro());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 22), compromiso.getFechaRegistro());
    }

    @Test
    void contactoRecomendacion_guardaSusDatos() {
        ContactoRecomendacion contactoRecomendacion = new ContactoRecomendacion();
        contactoRecomendacion.setIdRecomendacion(123);
        contactoRecomendacion.setNombre("valor 24");
        contactoRecomendacion.setCorreo("valor 25");
        contactoRecomendacion.setTelefono("valor 26");
        contactoRecomendacion.setAutorizaContacto(true);

        assertEquals(123, contactoRecomendacion.getIdRecomendacion());
        assertEquals("valor 24", contactoRecomendacion.getNombre());
        assertEquals("valor 25", contactoRecomendacion.getCorreo());
        assertEquals("valor 26", contactoRecomendacion.getTelefono());
        assertTrue(contactoRecomendacion.getAutorizaContacto());
    }

    @Test
    void empresaCliente_guardaSusDatos() {
        EmpresaCliente empresaCliente = new EmpresaCliente();
        empresaCliente.setIdEmpresa(128);
        empresaCliente.setCodigo("valor 29");
        empresaCliente.setRazonSocial("valor 30");
        empresaCliente.setNombreFantasia("valor 31");
        empresaCliente.setRut("valor 32");
        empresaCliente.setIdRubro(133);
        empresaCliente.setCorreoAtencion("valor 34");
        empresaCliente.setTelefonoAtencion("valor 35");
        empresaCliente.setRecargoAtraso(136);
        empresaCliente.setActiva(true);

        assertEquals(128, empresaCliente.getIdEmpresa());
        assertEquals("valor 29", empresaCliente.getCodigo());
        assertEquals("valor 30", empresaCliente.getRazonSocial());
        assertEquals("valor 31", empresaCliente.getNombreFantasia());
        assertEquals("valor 32", empresaCliente.getRut());
        assertEquals(133, empresaCliente.getIdRubro());
        assertEquals("valor 34", empresaCliente.getCorreoAtencion());
        assertEquals("valor 35", empresaCliente.getTelefonoAtencion());
        assertEquals(136, empresaCliente.getRecargoAtraso());
        assertTrue(empresaCliente.getActiva());
    }

    @Test
    void historialRecomendacion_guardaSusDatos() {
        HistorialRecomendacion historialRecomendacion = new HistorialRecomendacion();
        historialRecomendacion.setIdHistorial(138);
        historialRecomendacion.setIdRecomendacion(139);
        historialRecomendacion.setEstado("valor 40");
        historialRecomendacion.setIdAdministrador(141);
        historialRecomendacion.setFecha(LocalDateTime.of(2026, 10, 6, 10, 42));
        historialRecomendacion.setMotivo("valor 43");

        assertEquals(138, historialRecomendacion.getIdHistorial());
        assertEquals(139, historialRecomendacion.getIdRecomendacion());
        assertEquals("valor 40", historialRecomendacion.getEstado());
        assertEquals(141, historialRecomendacion.getIdAdministrador());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 42), historialRecomendacion.getFecha());
        assertEquals("valor 43", historialRecomendacion.getMotivo());
    }

    @Test
    void recomendacion_guardaSusDatos() {
        Recomendacion recomendacion = new Recomendacion();
        recomendacion.setIdRecomendacion(144);
        recomendacion.setNumero("valor 45");
        recomendacion.setIdUsuarioFinal(146);
        recomendacion.setNombreOrganizacion("valor 47");
        recomendacion.setRutOrganizacion("valor 48");
        recomendacion.setIdRubro(149);
        recomendacion.setIdComuna(150);
        recomendacion.setFecha(LocalDateTime.of(2026, 10, 6, 10, 51));
        recomendacion.setEstado("valor 52");

        assertEquals(144, recomendacion.getIdRecomendacion());
        assertEquals("valor 45", recomendacion.getNumero());
        assertEquals(146, recomendacion.getIdUsuarioFinal());
        assertEquals("valor 47", recomendacion.getNombreOrganizacion());
        assertEquals("valor 48", recomendacion.getRutOrganizacion());
        assertEquals(149, recomendacion.getIdRubro());
        assertEquals(150, recomendacion.getIdComuna());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 51), recomendacion.getFecha());
        assertEquals("valor 52", recomendacion.getEstado());
    }

    @Test
    void reporte_guardaSusDatos() {
        Reporte reporte = new Reporte();
        reporte.setIdReporte(153);
        reporte.setNumero("valor 54");
        reporte.setIdCompromiso(155);
        reporte.setMotivo("valor 56");
        reporte.setComentario("valor 57");
        reporte.setFechaCreacion(LocalDateTime.of(2026, 10, 6, 10, 58));
        reporte.setEstado("valor 59");
        reporte.setIdAdministrador(160);
        reporte.setFechaToma(LocalDateTime.of(2026, 10, 6, 10, 1));
        reporte.setRespuesta("valor 62");
        reporte.setFechaResolucion(LocalDateTime.of(2026, 10, 6, 10, 3));

        assertEquals(153, reporte.getIdReporte());
        assertEquals("valor 54", reporte.getNumero());
        assertEquals(155, reporte.getIdCompromiso());
        assertEquals("valor 56", reporte.getMotivo());
        assertEquals("valor 57", reporte.getComentario());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 58), reporte.getFechaCreacion());
        assertEquals("valor 59", reporte.getEstado());
        assertEquals(160, reporte.getIdAdministrador());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 1), reporte.getFechaToma());
        assertEquals("valor 62", reporte.getRespuesta());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 3), reporte.getFechaResolucion());
    }

    @Test
    void rubro_guardaSusDatos() {
        Rubro rubro = new Rubro();
        rubro.setIdRubro(164);
        rubro.setNombre("valor 65");

        assertEquals(164, rubro.getIdRubro());
        assertEquals("valor 65", rubro.getNombre());
    }
}
