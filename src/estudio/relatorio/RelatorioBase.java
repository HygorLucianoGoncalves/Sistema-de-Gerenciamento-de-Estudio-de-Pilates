package estudio.relatorio;

import estudio.modelo.Estudio;
import estudio.modelo.Formatos;
import java.time.LocalDate;
import java.util.Locale;
import java.util.OptionalDouble;

/**
 * Parte comum dos relatórios. O método gerar() monta o cabeçalho e chama montarCorpo(), que
 * cada subclasse implementa do seu jeito.
 */
public abstract class RelatorioBase implements Relatorio {

    /** Estúdio de onde os dados são lidos. */
    protected final Estudio estudio;

    /** Título mostrado no cabeçalho. */
    private final String titulo;

    /**
     * Cria a parte comum de um relatório.
     *
     * @param estudio fonte dos dados
     * @param titulo título do relatório
     */
    protected RelatorioBase(Estudio estudio, String titulo) {
        this.estudio = estudio;
        this.titulo = titulo;
    }

    /**
     * Informa o título do relatório.
     *
     * @return o título
     */
    @Override
    public String getTitulo() {
        return titulo;
    }

    /**
     * Monta o cabeçalho (título e data de geração) e o corpo. É final: as subclasses não o
     * alteram.
     *
     * @return o texto completo
     */
    @Override
    public final String gerar() {
        StringBuilder texto = new StringBuilder();
        texto.append(titulo.toUpperCase()).append('\n');
        texto.append("Gerado em ").append(LocalDate.now().format(Formatos.DATA)).append('\n');
        texto.append("--------------------------------------------------\n");
        montarCorpo(texto);
        return texto.toString();
    }

    /**
     * Escreve o conteúdo específico de cada relatório.
     *
     * @param texto onde o conteúdo é acrescentado
     */
    protected abstract void montarCorpo(StringBuilder texto);

    /**
     * Formata uma média com uma casa decimal, como 1,5.
     *
     * @param media média calculada
     * @return o número formatado, ou o texto sem exercícios
     */
    protected static String formatarMedia(OptionalDouble media) {
        if (!media.isPresent()) {
            return "sem exercícios";
        }
        return String.format(new Locale("pt", "BR"), "%.1f", media.getAsDouble());
    }

    /**
     * Texto mostrado na caixa de seleção.
     *
     * @return o título
     */
    @Override
    public String toString() {
        return titulo;
    }
}
