package dojo.escola.repository;

import dojo.escola.domain.Nota;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotaRepository extends JpaRepository<Nota, Long> {

    List<Nota> findByAlunoIdOrderById(Long alunoId);

    boolean existsByAlunoId(Long alunoId);

    boolean existsByMateriaId(Long materiaId);
}
