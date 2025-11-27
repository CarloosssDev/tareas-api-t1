package pe.edu.cibertec.tareas_api.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.cibertec.tareas_api.model.Proyecto;
import pe.edu.cibertec.tareas_api.model.Usuario;
import pe.edu.cibertec.tareas_api.repository.ProyectoRepository;
import pe.edu.cibertec.tareas_api.repository.UsuarioRepository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProyectoServiceTest {

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ProyectoService proyectoService;

    private Proyecto proyecto;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario(1L, "Juan", "juan@example.com", "ADMIN", true);
        proyecto = new Proyecto(1L, "Proyecto X", "Desc",
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 2, 1),
                usuario, true);
    }

    @Test
    @DisplayName("listarTodos() - Debe retornar proyectos")
    void listarTodos() {
        when(proyectoRepository.findAll()).thenReturn(Arrays.asList(proyecto));

        List<Proyecto> resultado = proyectoService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(proyectoRepository).findAll();
    }

    @Test
    @DisplayName("buscarPorId_Exitoso() - Proyecto encontrado")
    void buscarPorId_Exitoso() {
        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto));

        Optional<Proyecto> resultado = proyectoService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Proyecto X", resultado.get().getNombre());
        verify(proyectoRepository).findById(1L);
    }

    @Test
    @DisplayName("crear_Exitoso() - Proyecto creado exitosamente")
    void crear_Exitoso() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(proyectoRepository.save(proyecto)).thenReturn(proyecto);

        Proyecto resultado = proyectoService.crear(proyecto);

        assertNotNull(resultado);
        assertEquals("Proyecto X", resultado.getNombre());
        verify(usuarioRepository).findById(1L);
        verify(proyectoRepository).save(proyecto);
    }

    @Test
    @DisplayName("crear_FechaInvalida() - Debe lanzar excepción")
    void crear_FechaInvalida() {
        proyecto.setFechaFin(LocalDate.of(2024, 12, 1)); // antes de inicio

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> proyectoService.crear(proyecto));

        assertEquals("La fecha de fin debe ser mayor a la fecha de inicio", ex.getMessage());
    }
}
