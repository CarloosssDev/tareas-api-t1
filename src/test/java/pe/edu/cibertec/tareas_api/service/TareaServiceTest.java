package pe.edu.cibertec.tareas_api.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.cibertec.tareas_api.model.Proyecto;
import pe.edu.cibertec.tareas_api.model.Tarea;
import pe.edu.cibertec.tareas_api.repository.ProyectoRepository;
import pe.edu.cibertec.tareas_api.repository.TareaRepository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TareaServiceTest {

    @Mock
    private TareaRepository tareaRepository;

    @Mock
    private ProyectoRepository proyectoRepository;

    @InjectMocks
    private TareaService tareaService;

    private Proyecto proyecto;
    private Tarea tarea;

    @BeforeEach
    void setUp() {
        proyecto = new Proyecto(1L, "Proyecto X", "Desc",
                LocalDate.of(2025,1,1),
                LocalDate.of(2025,2,1),
                null,
                true);

        tarea = new Tarea(1L, "Tarea 1", "Desc", "PENDIENTE",
                "ALTA", proyecto, true);
    }

    @Test
    @DisplayName("listarTodos() - Debe retornar una lista")
    void listarTodos() {
        when(tareaRepository.findAll()).thenReturn(Arrays.asList(tarea));

        List<Tarea> resultado = tareaService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(tareaRepository).findAll();
    }

    @Test
    @DisplayName("crear_Exitoso() - Tarea creada correctamente")
    void crear_Exitoso() {
        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto));
        when(tareaRepository.save(tarea)).thenReturn(tarea);

        Tarea resultado = tareaService.crear(tarea);

        assertNotNull(resultado);
        assertEquals("Tarea 1", resultado.getTitulo());
        verify(proyectoRepository).findById(1L);
        verify(tareaRepository).save(tarea);
    }

    @Test
    @DisplayName("crear_EstadoInvalido() - Debe lanzar excepción")
    void crear_EstadoInvalido() {
        tarea.setEstado("INVALIDO");

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> tareaService.crear(tarea));

        assertEquals("Estado inválido. Debe ser: PENDIENTE, EN_PROGRESO o COMPLETADA",
                ex.getMessage());
    }
}
