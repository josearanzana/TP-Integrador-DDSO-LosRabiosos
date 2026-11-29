package ar.edu.unsam.ddso.tp.repository;

import ar.edu.unsam.ddso.tp.model.Digitization;
import ar.edu.unsam.ddso.tp.model.Piece;
import ar.edu.unsam.ddso.tp.model.Tag;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.time.LocalDate;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/** Reusable search filters over pieces. Each one becomes a WHERE condition in the database. */
public final class PieceSpecifications {

    private PieceSpecifications() {}

    public static Specification<Piece> all() {
        return (root, query, cb) -> cb.conjunction();
    }

    public static Specification<Piece> nameContains(String text) {
        return (root, query, cb) -> cb.like(cb.lower(root.<String>get("name")), likePattern(text));
    }

    public static Specification<Piece> descriptionContains(String text) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.<String>get("description")), likePattern(text));
    }

    public static Specification<Piece> createdFrom(LocalDate from) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.<LocalDate>get("creationDate"), from);
    }

    public static Specification<Piece> createdTo(LocalDate to) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.<LocalDate>get("creationDate"), to);
    }

    /** Pieces with at least one digitization tagged with that name (case insensitive). */
    public static Specification<Piece> hasTag(String tagName) {
        return (root, query, cb) -> {
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<Digitization> digitization = subquery.from(Digitization.class);
            Join<Digitization, Tag> tag = digitization.join("tags");
            subquery.select(digitization.<Long>get("id"))
                    .where(
                            cb.equal(digitization.get("piece"), root),
                            cb.equal(cb.lower(tag.<String>get("name")), normalize(tagName)));
            return cb.exists(subquery);
        };
    }

    private static String likePattern(String text) {
        return "%" + normalize(text) + "%";
    }

    private static String normalize(String text) {
        return text.trim().toLowerCase(Locale.ROOT);
    }
}
