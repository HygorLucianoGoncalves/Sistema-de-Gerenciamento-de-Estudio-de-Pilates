package estudio.relatorio;

import estudio.modelo.Estudio;
import estudio.modelo.Instrutor;
import estudio.modelo.SessaoPilates;
import estudio.modelo.StatusSessao;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Relatório de desempenho dos instrutores, de quem realizou mais sessões para quem realizou
 * menos. Taxa de conclusão = realizadas / (realizadas + canceladas).
 */
public class RelatorioDesempenho extends RelatorioBase {

    /**
     * Cria o relatório de desempenho.
     *
     * @param estudio fonte dos dados
     */
    public RelatorioDesempenho(Estudio estudio) {
        super(estudio, "Desempenho dos instrutores");
    }

    /**
     * Escreve os números de cada instrutor, já ordenados.
     *
     * @param texto onde o conteúdo é acrescentado
     */
    @Override
    protected void montarCorpo(StringBuilder texto) {
        // Ordena do instrutor com mais sessões realizadas para o com menos.
        List<Instrutor> ordenados = new ArrayList<>(estudio.getInstrutores());
        Comparator<Instrutor> porRealizadas =
                Comparator.comparingInt(instrutor -> contar(instrutor, StatusSessao.REALIZADA));
        ordenados.sort(porRealizadas.reversed());

        if (ordenados.isEmpty()) {
            texto.append("Nenhum instrutor cadastrado.\n");
        }
        for (Instrutor instrutor : ordenados) {
            int realizadas = contar(instrutor, StatusSessao.REALIZADA);
            int agendadas = contar(instrutor, StatusSessao.AGENDADA);
            int canceladas = contar(instrutor, StatusSessao.CANCELADA);
            texto.append(instrutor.getNome()).append(" - ")
                    .append(instrutor.getEspecialidade()).append('\n');
            texto.append("  Alunos na lista: ").append(instrutor.getAlunos().size()).append('\n');
            texto.append("  Sessões realizadas: ").append(realizadas)
                    .append(" | agendadas: ").append(agendadas)
                    .append(" | canceladas: ").append(canceladas).append('\n');
            texto.append("  Taxa de conclusão: ")
                    .append(taxaDeConclusao(realizadas, canceladas)).append("\n\n");
        }
    }

    /**
     * Conta as sessões de um instrutor em uma situação.
     *
     * @param instrutor instrutor avaliado
     * @param status situação procurada
     * @return a quantidade
     */
    private int contar(Instrutor instrutor, StatusSessao status) {
        int total = 0;
        for (SessaoPilates sessao : estudio.getAgenda()) {
            if (sessao.getInstrutor() == instrutor && sessao.getStatus() == status) {
                total++;
            }
        }
        return total;
    }

    /**
     * Calcula a taxa de conclusão arredondada.
     *
     * @param realizadas sessões realizadas
     * @param canceladas sessões canceladas
     * @return a porcentagem, ou o texto sem dados se as duas forem zero
     */
    private static String taxaDeConclusao(int realizadas, int canceladas) {
        int encerradas = realizadas + canceladas;
        if (encerradas == 0) {
            return "sem dados";
        }
        return Math.round(realizadas * 100.0 / encerradas) + "%";
    }
}
