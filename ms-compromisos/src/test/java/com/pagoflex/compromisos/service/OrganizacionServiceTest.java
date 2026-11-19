package com.pagoflex.compromisos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pagoflex.compromisos.dto.MovimientoDto;
import com.pagoflex.compromisos.model.EmpresaCliente;
import com.pagoflex.compromisos.model.Rubro;
import com.pagoflex.compromisos.repository.EmpresaClienteRepository;
import com.pagoflex.compromisos.repository.RubroRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrganizacionServiceTest {

    @Test
    void empresasYRubros_vienenOrdenadosDelRepositorio() {
        EmpresaClienteRepository empresas = mock(EmpresaClienteRepository.class);
        RubroRepository rubros = mock(RubroRepository.class);
        List<EmpresaCliente> listaEmpresas = List.of(new EmpresaCliente());
        List<Rubro> listaRubros = List.of(new Rubro());
        when(empresas.findAllByOrderByIdEmpresaAsc()).thenReturn(listaEmpresas);
        when(rubros.findAllByOrderByIdRubroAsc()).thenReturn(listaRubros);
        OrganizacionService servicio = new OrganizacionService(empresas, rubros);

        assertEquals(listaEmpresas, servicio.empresas());
        assertEquals(listaRubros, servicio.rubros());
    }

    @Test
    void validaciones_ayudanATodosLosServicios() {
        assertTrue(Validaciones.vacio(null));
        assertTrue(Validaciones.vacio(" "));
        assertTrue(Validaciones.sinId(null));
        assertTrue(Validaciones.sinId(0));
        assertEquals(List.of(), Validaciones.conCompromiso(null, 102));
        MovimientoDto sinCompromiso = new MovimientoDto(null, "A", LocalDateTime.of(2026, 10, 6, 10, 0), 1, 1, null, "a");
        assertEquals(102, Validaciones.conCompromiso(List.of(sinCompromiso), 102).get(0).idCompromiso());
    }
}
