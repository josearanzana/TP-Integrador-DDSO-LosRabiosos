package ar.edu.unsam.ddso.tp.repository;

import ar.edu.unsam.ddso.tp.model.Piece;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/** Specifications let the search combine optional filters in a single paginated query. */
public interface PieceRepository
        extends JpaRepository<Piece, Long>, JpaSpecificationExecutor<Piece> {}
