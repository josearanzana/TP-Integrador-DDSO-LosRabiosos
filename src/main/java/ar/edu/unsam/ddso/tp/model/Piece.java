package ar.edu.unsam.ddso.tp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

/** Physical piece of the archive. Searches always return pieces, not digitizations. */
@Entity
@Table(
        name = "pieces",
        indexes = @Index(name = "idx_pieces_creation_date", columnList = "creation_date"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Piece {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(name = "creation_date", nullable = false)
    private LocalDate creationDate = LocalDate.now();

    // BatchSize avoids one query per piece when a page of results is mapped
    @OneToMany(mappedBy = "piece")
    @BatchSize(size = 50)
    private List<Digitization> digitizations = new ArrayList<>();

    public Piece(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /** Keeps both sides of the relationship consistent. */
    public void addDigitization(Digitization digitization) {
        digitization.setPiece(this);
        digitizations.add(digitization);
    }
}
