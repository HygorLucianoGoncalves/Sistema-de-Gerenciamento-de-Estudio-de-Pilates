package estudio.modelo;

import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/** Formatos de data e horário usados nas telas e nos relatórios. */
public final class Formatos {

    /** Data no formato dd/mm/aaaa. Datas que não existem (31/02) são recusadas. */
    public static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    /** Horário no formato hh:mm (24 horas). */
    public static final DateTimeFormatter HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    /** Construtor privado: a classe só tem constantes e não é instanciada. */
    private Formatos() {
        // Sem nada a preparar.
    }
}
