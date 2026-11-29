package ar.edu.unsam.ddso.tp.bot;

import ar.edu.unsam.ddso.tp.models.Digitalizacion;
import ar.edu.unsam.ddso.tp.models.Pieza;
import ar.edu.unsam.ddso.tp.models.Tag;
import ar.edu.unsam.ddso.tp.services.DigitalizacionService;
import ar.edu.unsam.ddso.tp.services.PiezaService;
import ar.edu.unsam.ddso.tp.services.TagService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class BotCommandHandler {

    private static final int MAX_RESULTADOS = 5;

    private static final String AYUDA = """
            Comandos disponibles:
            /nombre texto - busca piezas por nombre
            /descripcion texto - busca piezas por descripcion
            /fecha aaaa-mm-dd - busca piezas dadas de alta ese dia
            /tag nombre - busca piezas por tag
            /tags - lista los tags disponibles
            """;

    private final PiezaService piezaService;
    private final DigitalizacionService digitalizacionService;
    private final TagService tagService;

    public BotCommandHandler(
            PiezaService piezaService,
            DigitalizacionService digitalizacionService,
            TagService tagService) {
        this.piezaService = piezaService;
        this.digitalizacionService = digitalizacionService;
        this.tagService = tagService;
    }

    public String responder(String mensaje) {
        String[] partes = mensaje.trim().split("\\s+", 2);
        String comando = partes[0].toLowerCase().split("@")[0];
        String argumento = partes.length > 1 ? partes[1].trim() : "";

        return switch (comando) {
            case "/start", "/ayuda" -> AYUDA;
            case "/tags" -> listarTags();
            case "/nombre" -> buscar(argumento, piezaService::buscarPorNombre);
            case "/descripcion" -> buscar(argumento, piezaService::buscarPorDescripcion);
            case "/tag" -> buscar(argumento, digitalizacionService::buscarPiezasPorTag);
            case "/fecha" -> buscarPorFecha(argumento);
            default -> "No entendi el comando.\n" + AYUDA;
        };
    }

    // ---------- Comandos ----------

    private String buscar(String argumento, Function<String, List<Pieza>> busqueda) {
        if (argumento.isEmpty()) {
            return "Falta el texto a buscar.\n" + AYUDA;
        }
        return formatear(busqueda.apply(argumento));
    }

    private String buscarPorFecha(String argumento) {
        try {
            return formatear(piezaService.buscarPorFecha(LocalDate.parse(argumento)));
        } catch (DateTimeParseException e) {
            return "La fecha debe tener el formato aaaa-mm-dd, por ejemplo 2026-11-29.";
        }
    }

    private String listarTags() {
        List<Tag> tags = tagService.obtenerTodos();
        if (tags.isEmpty()) {
            return "Todavia no hay tags.";
        }
        return "Tags disponibles: "
                + tags.stream().map(Tag::getNombre).collect(Collectors.joining(", "));
    }

    // ---------- Formato de la respuesta ----------

    private String formatear(List<Pieza> piezas) {
        if (piezas.isEmpty()) {
            return "No encontre piezas.";
        }
        StringBuilder texto = new StringBuilder("Encontre " + piezas.size() + " pieza(s)");
        if (piezas.size() > MAX_RESULTADOS) {
            texto.append(", muestro las primeras ").append(MAX_RESULTADOS);
        }
        texto.append(":\n");
        piezas.stream().limit(MAX_RESULTADOS).forEach(pieza -> texto.append(formatearPieza(pieza)));
        return texto.toString();
    }

    private String formatearPieza(Pieza pieza) {
        StringBuilder texto = new StringBuilder("\n");
        texto.append(pieza.getNombre()).append(" - ").append(pieza.getDescripcion()).append("\n");
        for (Digitalizacion digitalizacion : digitalizacionService.obtenerPorPieza(pieza.getId())) {
            texto.append("  ").append(digitalizacion.getUrl())
                    .append(" (").append(digitalizacion.getDescripcion()).append(")\n");
        }
        return texto.toString();
    }
}