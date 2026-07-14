package dojo.escola.repository;

import dojo.escola.domain.Materia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MateriaRepository extends JpaRepository<Materia, Long> {

    boolean existsByProfessorId(Long professorId);
}
