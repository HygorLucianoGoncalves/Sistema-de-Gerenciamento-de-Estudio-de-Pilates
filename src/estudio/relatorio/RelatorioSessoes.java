package estudio.relatorio;

import estudio.modelo.Estudio;
import estudio.modelo.Exercicio;
import estudio.modelo.Formatos;
import estudio.modelo.SessaoPilates;
import estudio.modelo.StatusSessao;
import java.util.stream.Collectors;

/** Relatório que lista as sessões realizadas, em ordem de data, e o total. */
public class RelatorioSessoes extends RelatorioBase {

    /**
     * Cria o relatório de sessões.
     *
     * @param estudio fonte dos dados
     */
    public RelatorioSessoes(Estudio estudio) {
        super(estudio, "Sessões realizadas");
    }

    /**
     * Escreve cada sessão realizada com aluno, instrutor, exercícios e anotações, e o
     * total.
     *
     * @param texto onde o conteúdo é acrescentado
     */
    @Override
    protected void montarCorpo(StringBuilder texto) {
        int total = 0;
        for (SessaoPilates sessao : estudio.getAgenda()) {
            if (sessao.getStatus() != StatusSessao.REALIZADA) {
                continue;
            }
            total++;
            texto.append(sessao.getData().format(Formatos.DATA)).append(' ')
                    .append(sessao.getHora().format(Formatos.HORA)).append('\n');
            texto.append("  Aluno: ").append(sessao.getAluno().getNome()).append('\n');
            texto.append("  Instrutor: ").append(sessao.getInstrutor().getNome()).append('\n');
            String exercicios = sessao.getExerciciosRealizados().stream()
                    .map(Exercicio::getNome)
                    .collect(Collectors.joining(", "));
            texto.append("  Exercícios: ")
                    .append(exercicios.isEmpty() ? "-" : exercicios).append('\n');
            texto.append("  Anotações: ")
                    .append(sessao.getAnotacoes().isEmpty() ? "-" : sessao.getAnotacoes())
                    .append("\n\n");
        }
        texto.append("Total de sessões realizadas: ").append(total).append('\n');
    }
}
