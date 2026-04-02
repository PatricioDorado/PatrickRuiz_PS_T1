package edu.pe.cibertec.infracciones.service;

import edu.pe.cibertec.infracciones.exception.InfractorBloqueadoException;
import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Infractor;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.model.Vehiculo;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.service.impl.MultaServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class MultaServiceTest {

    private MultaRepository multaRepository = mock(MultaRepository.class);
    private InfractorRepository infractorRepository = mock(InfractorRepository.class);
    private MultaServiceImpl multaService = new MultaServiceImpl(multaRepository, infractorRepository, null, null);

    @Test
    void transferirMulta() {

        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(1L);
        Infractor infractorA = new Infractor();
        infractorA.setId(1L);
        Infractor infractorB = new Infractor();
        infractorB.setId(2L);
        infractorB.setBloqueado(false);
        infractorB.setVehiculos(List.of(vehiculo));
        Multa multa = new Multa();
        multa.setId(1L);
        multa.setEstado(EstadoMulta.PENDIENTE);
        multa.setInfractor(infractorA);
        multa.setVehiculo(vehiculo);
        when(multaRepository.findById(1L)).thenReturn(Optional.of(multa));
        when(infractorRepository.findById(2L)).thenReturn(Optional.of(infractorB));
        multaService.transferirMulta(1L, 2L);
        ArgumentCaptor<Multa> captor = ArgumentCaptor.forClass(Multa.class);
        verify(multaRepository, times(1)).save(captor.capture());
        Multa multaGuardada = captor.getValue();
        assertEquals(2L, multaGuardada.getInfractor().getId());
    }

    @Test
    void transferirMultaBloqueado() {

        Infractor infractorA = new Infractor();
        infractorA.setId(1L);
        Infractor infractorB = new Infractor();
        infractorB.setId(2L);
        infractorB.setBloqueado(true);
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(1L);
        Multa multa = new Multa();
        multa.setId(1L);
        multa.setEstado(EstadoMulta.PENDIENTE);
        multa.setInfractor(infractorA);
        multa.setVehiculo(vehiculo);
        when(multaRepository.findById(1L)).thenReturn(Optional.of(multa));
        when(infractorRepository.findById(2L)).thenReturn(Optional.of(infractorB));
        assertThrows(InfractorBloqueadoException.class, () -> {
            multaService.transferirMulta(1L, 2L);
        });
        verify(multaRepository, never()).save(any());
        ArgumentCaptor<Multa> captor = ArgumentCaptor.forClass(Multa.class);
    }
}
