package dojo.escola.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DomainValidationTest {

    @Test
    void rejeitaNotaForaDoIntervalo() {
        assertThrows(IllegalArgumentException.class, () -> new Nota(1L, 1L, 11.0));
    }

    @Test
    void rejeitaProfessorSemNome() {
        assertThrows(IllegalArgumentException.class, () -> new Professor("", "a@b.com", "Mat"));
    }

    @Test
    void rejeitaMateriaSemCargaHoraria() {
        assertThrows(IllegalArgumentException.class, () -> new Materia("Física", 0, 1L));
    }
}
