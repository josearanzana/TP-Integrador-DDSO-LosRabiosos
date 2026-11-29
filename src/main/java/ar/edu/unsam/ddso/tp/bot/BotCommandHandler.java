package ar.edu.unsam.ddso.tp.bot;

import ar.edu.unsam.ddso.tp.dto.DigitizationResponseDTO;
import ar.edu.unsam.ddso.tp.dto.PageResponseDTO;
import ar.edu.unsam.ddso.tp.dto.PieceResponseDTO;
import ar.edu.unsam.ddso.tp.dto.PieceSearchRequestDTO;
import ar.edu.unsam.ddso.tp.dto.TagResponseDTO;
import ar.edu.unsam.ddso.tp.service.SearchService;
import ar.edu.unsam.ddso.tp.service.TagService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Presentation layer for Telegram: turns a chat command into a search and formats the result.
 * User facing texts are in Spanish because they are shown to the archive users.
 */
@Component
public class BotCommandHandler {

    static final int MAX_RESULTS = 5;

    private static final String HELP =
            """
            Comandos disponibles:
            /nombre texto - busca piezas por nombre
            /descripcion texto - busca piezas por descripcion
            /fecha aaaa-mm-dd - busca piezas dadas de alta ese dia
            /tag nombre - busca piezas por tag
            /tags - lista los tags disponibles
            """;

    private final SearchService searchService;
    private final TagService tagService;

    public BotCommandHandler(SearchService searchService, TagService tagService) {
        this.searchService = searchService;
        this.tagService = tagService;
    }

    public String reply(String message) {
        String[] parts = message.trim().split("\\s+", 2);
        String command = parts[0].toLowerCase(Locale.ROOT).split("@")[0];
        String argument = parts.length > 1 ? parts[1].trim() : "";

        return switch (command) {
            case "/start", "/ayuda" -> HELP;
            case "/tags" -> listTags();
            case "/nombre" -> search(argument, filter(argument, null, null, null));
            case "/descripcion" -> search(argument, filter(null, argument, null, null));
            case "/tag" -> search(argument, filter(null, null, null, argument));
            case "/fecha" -> searchByDate(argument);
            default -> "No entendi el comando.\n" + HELP;
        };
    }

    // ---------- Comandos ----------

    private String search(String argument, PieceSearchRequestDTO filter) {
        if (argument.isEmpty()) {
            return "Falta el texto a buscar.\n" + HELP;
        }
        return format(searchService.searchPieces(filter));
    }

    private String searchByDate(String argument) {
        try {
            LocalDate date = LocalDate.parse(argument);
            return format(searchService.searchPieces(filter(null, null, date, null)));
        } catch (DateTimeParseException e) {
            return "La fecha debe tener el formato aaaa-mm-dd, por ejemplo 2026-11-29.";
        }
    }

    private String listTags() {
        List<TagResponseDTO> tags = tagService.findAll();
        if (tags.isEmpty()) {
            return "Todavia no hay tags.";
        }
        return "Tags disponibles: "
                + tags.stream().map(TagResponseDTO::name).collect(Collectors.joining(", "));
    }

    private static PieceSearchRequestDTO filter(
            String name, String description, LocalDate date, String tag) {
        return new PieceSearchRequestDTO(name, description, date, date, tag, 0, MAX_RESULTS);
    }

    // ---------- Formato de la respuesta ----------

    private String format(PageResponseDTO<PieceResponseDTO> result) {
        if (result.totalElements() == 0) {
            return "No encontre piezas.";
        }
        StringBuilder text = new StringBuilder("Encontre " + result.totalElements() + " pieza(s)");
        if (result.totalElements() > MAX_RESULTS) {
            text.append(", muestro las primeras ").append(MAX_RESULTS);
        }
        text.append(":\n");
        result.content().forEach(piece -> text.append(formatPiece(piece)));
        return text.toString();
    }

    private String formatPiece(PieceResponseDTO piece) {
        StringBuilder text = new StringBuilder("\n");
        text.append(piece.name());
        if (piece.description() != null) {
            text.append(" - ").append(piece.description());
        }
        text.append(" (").append(piece.creationDate()).append(")\n");
        for (DigitizationResponseDTO digitization : piece.digitizations()) {
            text.append("  ").append(digitization.url());
            if (digitization.description() != null) {
                text.append(" - ").append(digitization.description());
            }
            text.append('\n');
        }
        return text.toString();
    }
}
