package estudio.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Plano de exercícios de um aluno. O objeto não muda depois de criado: a cada atualização,
 * um novo plano substitui o anterior.
 */
public class PlanoExercicios {

    /** Instrutor que elaborou o plano. */
    private final Instrutor instrutor;

    /** Dia em que o plano foi salvo. */
    private final LocalDate dataAtualizacao;

    /** Exercícios do plano (pelo menos um). */
    private final List<Exercicio> exercicios;

    /** Orientações do instrutor (opcional). */
    private final String orientacoes;

    /**
     * Cria um plano guardando uma cópia da lista de exercícios.
     *
     * @param instrutor instrutor responsável
     * @param dataAtualizacao data do plano
     * @param exercicios exercícios escolhidos
     * @param orientacoes orientações (opcional)
     * @throws RegraNegocioException se faltar instrutor, data ou exercício
     */
    PlanoExercicios(Instrutor instrutor, LocalDate dataAtualizacao,
                    List<Exercicio> exercicios, String orientacoes) {
        this.instrutor = Validador.obrigatorio(instrutor, "Selecione um instrutor.");
        this.dataAtualizacao = Validador.obrigatorio(dataAtualizacao, "Informe a data do plano.");
        if (exercicios == null || exercicios.isEmpty()) {
            throw new RegraNegocioException("Escolha pelo menos um exercício para o plano.");
        }
        this.exercicios = new ArrayList<>(exercicios); // cópia da lista
        this.orientacoes = Validador.textoOpcional(orientacoes);
    }

    /**
     * Devolve o instrutor responsável.
     *
     * @return o instrutor
     */
    public Instrutor getInstrutor() {
        return instrutor;
    }

    /**
     * Devolve a data do plano.
     *
     * @return a data da última atualização
     */
    public LocalDate getDataAtualizacao() {
        return dataAtualizacao;
    }

    /**
     * Devolve os exercícios em uma lista somente para leitura.
     *
     * @return os exercícios do plano
     */
    public List<Exercicio> getExercicios() {
        return Collections.unmodifiableList(exercicios);
    }

    /**
     * Devolve as orientações.
     *
     * @return as orientações, ou um texto vazio
     */
    public String getOrientacoes() {
        return orientacoes;
    }

    /**
     * Devolve o plano sem o exercício informado.
     *
     * @param exercicio exercício removido do catálogo
     * @return o mesmo plano se ele não usava o exercício; um novo plano sem ele; ou nulo se
     *     não sobrar nenhum exercício (o aluno fica sem plano)
     */
    PlanoExercicios semExercicio(Exercicio exercicio) {
        if (!exercicios.contains(exercicio)) {
            return this;
        }
        List<Exercicio> restantes = new ArrayList<>(exercicios);
        restantes.remove(exercicio);
        if (restantes.isEmpty()) {
            return null;
        }
        return new PlanoExercicios(instrutor, dataAtualizacao, restantes, orientacoes);
    }
}
