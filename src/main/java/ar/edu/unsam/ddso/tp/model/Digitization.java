package ar.edu.unsam.ddso.tp.model;

import ar.edu.unsam.ddso.tp.model.exceptions.TagAlreadyAssignedException;
import ar.edu.unsam.ddso.tp.model.exceptions.TagNotAssignedException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

/** Digital resource of a piece: a url and a description, catalogued with tags. */
@Entity
@Table(name = "digitizations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Digitization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "piece_id")
    private Piece piece;

    @ManyToMany
    @JoinTable(
            name = "digitization_tags",
            joinColumns = @JoinColumn(name = "digitization_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    @BatchSize(size = 50)
    private Set<Tag> tags = new HashSet<>();

    public Digitization(String url, String description) {
        this.url = url;
        this.description = description;
    }

    // ---------- Business rules ----------

    public void addTag(Tag tag) {
        if (hasTag(tag)) {
            throw new TagAlreadyAssignedException(tag.getName());
        }
        tags.add(tag);
    }

    public void removeTag(Tag tag) {
        if (!tags.removeIf(assigned -> isSameTag(assigned, tag))) {
            throw new TagNotAssignedException(tag.getName());
        }
    }

    public boolean hasTag(Tag tag) {
        return tags.stream().anyMatch(assigned -> isSameTag(assigned, tag));
    }

    private static boolean isSameTag(Tag first, Tag second) {
        return first == second || first.getId() != null && first.getId().equals(second.getId());
    }
}
