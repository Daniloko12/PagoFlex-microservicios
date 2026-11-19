package com.pagoflex.compromisos.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pagoflex.compromisos.dto.ActualizacionCompromisos;
import com.pagoflex.compromisos.dto.ActualizacionReporte;
import com.pagoflex.compromisos.dto.CambioEstadoRecomendacion;
import com.pagoflex.compromisos.dto.RegistroAnulacion;
import com.pagoflex.compromisos.dto.RegistroCompromiso;
import com.pagoflex.compromisos.dto.RegistroRecomendacion;
import com.pagoflex.compromisos.dto.RegistroReporte;
import com.pagoflex.compromisos.model.Anulacion;
import com.pagoflex.compromisos.model.Boleta;
import com.pagoflex.compromisos.model.Compromiso;
import com.pagoflex.compromisos.model.ContactoRecomendacion;
import com.pagoflex.compromisos.model.EmpresaCliente;
import com.pagoflex.compromisos.model.HistorialRecomendacion;
import com.pagoflex.compromisos.model.Recomendacion;
import com.pagoflex.compromisos.model.Reporte;
import com.pagoflex.compromisos.model.Rubro;
import com.pagoflex.compromisos.service.CompromisoService;
import com.pagoflex.compromisos.service.OrganizacionService;
import com.pagoflex.compromisos.service.RecomendacionService;
import com.pagoflex.compromisos.service.ReporteService;
import java.util.List;
import org.junit.jupiter.api.Test;

class ControladoresTest {

    @Test
    void compromisos_cadaRutaUsaElServicio() {
        CompromisoService servicio = mock(CompromisoService.class);
        CompromisoController controlador = new CompromisoController(servicio);
        Compromiso compromiso = new Compromiso();
        Boleta boleta = new Boleta();
        Anulacion anulacion = new Anulacion();
        RegistroCompromiso registro = new RegistroCompromiso(compromiso, null, List.of());
        ActualizacionCompromisos actualizacion = new ActualizacionCompromisos(List.of(compromiso), List.of());
        RegistroAnulacion registroAnulacion = new RegistroAnulacion(anulacion, null, List.of());
        when(servicio.listar()).thenReturn(List.of(compromiso));
        when(servicio.obtener(102)).thenReturn(compromiso);
        when(servicio.registrar(registro)).thenReturn(compromiso);
        when(servicio.actualizar(actualizacion)).thenReturn(List.of(compromiso));
        when(servicio.boletaDe(102)).thenReturn(boleta);
        when(servicio.anulaciones()).thenReturn(List.of(anulacion));
        when(servicio.anular(registroAnulacion)).thenReturn(anulacion);

        assertEquals(List.of(compromiso), controlador.listar());
        assertEquals(compromiso, controlador.obtener(102));
        assertEquals(compromiso, controlador.registrar(registro));
        assertEquals(List.of(compromiso), controlador.actualizar(actualizacion));
        assertEquals(boleta, controlador.boleta(102));
        assertEquals(List.of(anulacion), controlador.anulaciones());
        assertEquals(anulacion, controlador.anular(registroAnulacion));
    }

    @Test
    void organizaciones_cadaRutaUsaElServicio() {
        OrganizacionService servicio = mock(OrganizacionService.class);
        OrganizacionController controlador = new OrganizacionController(servicio);
        List<EmpresaCliente> empresas = List.of(new EmpresaCliente());
        List<Rubro> rubros = List.of(new Rubro());
        when(servicio.empresas()).thenReturn(empresas);
        when(servicio.rubros()).thenReturn(rubros);

        assertEquals(empresas, controlador.empresas());
        assertEquals(rubros, controlador.rubros());
    }

    @Test
    void reportes_cadaRutaUsaElServicio() {
        ReporteService servicio = mock(ReporteService.class);
        ReporteController controlador = new ReporteController(servicio);
        Reporte reporte = new Reporte();
        RegistroReporte registro = new RegistroReporte(reporte, null, List.of());
        ActualizacionReporte actualizacion = new ActualizacionReporte(reporte, null, List.of());
        when(servicio.listar()).thenReturn(List.of(reporte));
        when(servicio.registrar(registro)).thenReturn(reporte);
        when(servicio.actualizar(5, actualizacion)).thenReturn(reporte);

        assertEquals(List.of(reporte), controlador.listar());
        assertEquals(reporte, controlador.registrar(registro));
        assertEquals(reporte, controlador.actualizar(5, actualizacion));
    }

    @Test
    void recomendaciones_cadaRutaUsaElServicio() {
        RecomendacionService servicio = mock(RecomendacionService.class);
        RecomendacionController controlador = new RecomendacionController(servicio);
        Recomendacion recomendacion = new Recomendacion();
        RegistroRecomendacion registro = new RegistroRecomendacion(recomendacion, null);
        CambioEstadoRecomendacion cambio = new CambioEstadoRecomendacion(recomendacion, new HistorialRecomendacion(), null);
        when(servicio.listar()).thenReturn(List.of(recomendacion));
        when(servicio.contactos()).thenReturn(List.of(new ContactoRecomendacion()));
        when(servicio.historial()).thenReturn(List.of(new HistorialRecomendacion()));
        when(servicio.registrar(registro)).thenReturn(recomendacion);
        when(servicio.cambiarEstado(1, cambio)).thenReturn(recomendacion);

        assertEquals(List.of(recomendacion), controlador.listar());
        assertEquals(1, controlador.contactos().size());
        assertEquals(1, controlador.historial().size());
        assertEquals(recomendacion, controlador.registrar(registro));
        assertEquals(recomendacion, controlador.cambiarEstado(1, cambio));
    }
}
