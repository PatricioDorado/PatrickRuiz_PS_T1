package edu.pe.cibertec.infracciones.service;

import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Infractor;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.model.Vehiculo;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.VehiculoRepository;
import edu.pe.cibertec.infracciones.service.impl.InfractorServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class InfractorServiceTest {

    private InfractorRepository infractorRepository = mock(InfractorRepository.class);
    private VehiculoRepository vehiculoRepository = mock(VehiculoRepository.class);
    private MultaRepository multaRepository = mock(MultaRepository.class);
    private InfractorServiceImpl service = new InfractorServiceImpl(infractorRepository, vehiculoRepository, multaRepository);

    @Test
    void calcularDeuda() {

        Multa m1 = new Multa();
        m1.setMonto(200.0);
        m1.setEstado(EstadoMulta.PENDIENTE);
        Multa m2 = new Multa();
        m2.setMonto(300.0);
        m2.setEstado(EstadoMulta.VENCIDA);
        when(multaRepository.findByInfractor_Id(1L)).thenReturn(List.of(m1, m2));
        double deuda = service.calcularDeuda(1L);
        assertEquals(545.0, deuda);
    }

    @Test
    void desasignarVehiculo() {

        Infractor infractor = new Infractor();
        infractor.setId(1L);
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(1L);
        List<Vehiculo> listaVehiculos = new ArrayList<>();
        listaVehiculos.add(vehiculo);
        infractor.setVehiculos(listaVehiculos);
        when(infractorRepository.findById(1L)).thenReturn(Optional.of(infractor));
        when(multaRepository.findByVehiculo_IdAndEstado(1L, EstadoMulta.PENDIENTE)).thenReturn(Collections.emptyList());
        service.desasignarVehiculo(1L, 1L);
        assertTrue(infractor.getVehiculos().isEmpty());
        verify(infractorRepository, times(1)).save(infractor);
    }
}
