package estudio.relatorio;

import estudio.modelo.Aluno;
import estudio.modelo.Estudio;
import estudio.modelo.Formatos;
import estudio.modelo.SessaoPilates;
import estudio.modelo.StatusSessao;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

/**
 * Relatório de evolução: compara a dificuldade média dos exercícios da primeira e da última
 * sessão realizada que teve exercícios.
 */
public class RelatorioEvolucao extends RelatorioBase {

    /**
     * Cria o relatório de evolução.
     *
     * @param estudio fonte dos dados
     */
    public RelatorioEvolucao(Estudio estudio) {
        super(estudio, "Evolução dos alunos");
    }

    /**
     * Escreve, para cada aluno, os totais de sessões, a dificuldade média de cada sessão
     * realizada e a evolução.
     *
     * @param texto onde o conteúdo é acrescentado
     */
    @Override
    protected void montarCorpo(StringBuilder texto) {
        if (estudio.getAlunos().isEmpty()) {
            texto.append("Nenhum aluno cadastrado.\n");
        }
        for (Aluno aluno : estudio.getAlunos()) {
            List<SessaoPilates> historico = estudio.historicoDoAluno(aluno);
            texto.append(aluno.getNome()).append(" - ").append(aluno.getIdade())
                    .append(" anos - nível ").append(aluno.getNivelExperiencia()).append('\n');
            texto.append("  Sessões realizadas: ")
                    .append(contar(historico, StatusSessao.REALIZADA))
                    .append(" | agendadas: ").append(contar(historico, StatusSessao.AGENDADA))
                    .append(" | canceladas: ").append(contar(historico, StatusSessao.CANCELADA))
                    .append('\n');

            // Guarda as sessões que servem para comparar a dificuldade.
            List<SessaoPilates> comExercicios = new ArrayList<>();
            for (SessaoPilates sessao : historico) {
                if (sessao.getStatus() != StatusSessao.REALIZADA) {
                    continue;
                }
                texto.append("  ").append(sessao.getData().format(Formatos.DATA))
                        .append(": dificuldade média ")
                        .append(formatarMedia(sessao.getDificuldadeMedia()));
                if (!sessao.getAnotacoes().isEmpty()) {
                    texto.append(" - ").append(sessao.getAnotacoes());
                }
                texto.append('\n');
                if (sessao.getDificuldadeMedia().isPresent()) {
                    comExercicios.add(sessao);
                }
            }
            texto.append("  Evolução: ").append(descreverEvolucao(comExercicios)).append("\n\n");
        }
    }

    /**
     * Conta as sessões em uma situação.
     *
     * @param sessoes sessões do aluno
     * @param status situação procurada
     * @return a quantidade
     */
    private static long contar(List<SessaoPilates> sessoes, StatusSessao status) {
        return sessoes.stream().filter(sessao -> sessao.getStatus() == status).count();
    }

    /**
     * Informa se a dificuldade subiu, diminuiu ou se manteve.
     *
     * @param sessoes sessões realizadas com exercícios, em ordem de data
     * @return a frase da evolução; são necessárias duas sessões para comparar
     */
    private static String descreverEvolucao(List<SessaoPilates> sessoes) {
        if (sessoes.size() < 2) {
            return "ainda não há duas sessões com exercícios para comparar.";
        }
        OptionalDouble primeira = sessoes.get(0).getDificuldadeMedia();
        OptionalDouble ultima = sessoes.get(sessoes.size() - 1).getDificuldadeMedia();
        String resultado;
        if (ultima.getAsDouble() > primeira.getAsDouble()) {
            resultado = "a dificuldade subiu";
        } else if (ultima.getAsDouble() < primeira.getAsDouble()) {
            resultado = "a dificuldade diminuiu";
        } else {
            resultado = "a dificuldade se manteve";
        }
        return resultado + " (de " + formatarMedia(primeira)
                + " para " + formatarMedia(ultima) + ").";
    }
}
