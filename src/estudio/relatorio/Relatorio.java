package estudio.relatorio;

/** Contrato (interface) de todo relatório do sistema. */
public interface Relatorio {

    /**
     * Informa o título do relatório.
     *
     * @return o título
     */
    String getTitulo();

    /**
     * Monta o texto completo do relatório.
     *
     * @return o texto do relatório
     */
    String gerar();
}
