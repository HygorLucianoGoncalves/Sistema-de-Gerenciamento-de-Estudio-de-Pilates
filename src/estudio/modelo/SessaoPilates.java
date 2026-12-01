package estudio.modelo;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalDouble;

/**
 * Sessão de pilates entre um aluno e um instrutor. Implementa Comparable para ordenar a
 * agenda por data e horário.
 */
public class SessaoPilates implements Comparable<SessaoPilates> {

    /** Duração de cada sessão, usada para detectar conflito de horário. */
    public static final int DURACAO_MINUTOS = 60;

    /** Aluno atendido. */
    private final Aluno aluno;

    /** Instrutor responsável. */
    private final Instrutor instrutor;

    /** Dia da sessão. */
    private final LocalDate data;

    /** Horário de início. */
    private final LocalTime hora;

    /** Anotações da sessão (opcional). */
    private String anotacoes;

    /** Situação atual da sessão. */
    private StatusSessao status;

    /** Exercícios feitos, preenchidos quando a sessão é realizada. */
    private final List<Exercicio> exerciciosRealizados = new ArrayList<>();

    /**
     * Cria uma sessão sem anotações.
     *
     * @param aluno aluno atendido
     * @param instrutor instrutor responsável
     * @param data dia da sessão
     * @param hora horário de início
     * @throws RegraNegocioException se algum dado não for informado
     */
    public SessaoPilates(Aluno aluno, Instrutor instrutor, LocalDate data, LocalTime hora) {
        this(aluno, instrutor, data, hora, "");
    }

    /**
     * Sobrecarga: cria uma sessão com anotações. Toda sessão nasce AGENDADA.
     *
     * @param aluno aluno atendido
     * @param instrutor instrutor responsável
     * @param data dia da sessão
     * @param hora horário de início
     * @param anotacoes anotações (opcional)
     * @throws RegraNegocioException se aluno, instrutor, data ou horário não forem
     *     informados
     */
    public SessaoPilates(Aluno aluno, Instrutor instrutor, LocalDate data, LocalTime hora,
                         String anotacoes) {
        this.aluno = Validador.obrigatorio(aluno, "Selecione um aluno.");
        this.instrutor = Validador.obrigatorio(instrutor, "Selecione um instrutor.");
        this.data = Validador.obrigatorio(data, "Preencha o campo Data.");
        this.hora = Validador.obrigatorio(hora, "Preencha o campo Horário.");
        setAnotacoes(anotacoes);
        this.status = StatusSessao.AGENDADA;
    }

    /**
     * Duas sessões se sobrepõem se forem no mesmo dia com menos de 60 minutos entre elas.
     *
     * @param outra sessão comparada
     * @return verdadeiro se os horários se sobrepõem
     */
    public boolean sobrepoe(SessaoPilates outra) {
        if (!data.equals(outra.data)) {
            return false;
        }
        long diferenca = Math.abs(Duration.between(hora, outra.hora).toMinutes());
        return diferenca < DURACAO_MINUTOS;
    }

    /**
     * Muda a sessão de AGENDADA para REALIZADA e guarda os exercícios feitos.
     *
     * @param exercicios exercícios do plano do aluno
     * @throws RegraNegocioException se a sessão não estiver agendada ou a data for futura
     */
    void realizar(List<Exercicio> exercicios) {
        exigirAgendada();
        if (data.isAfter(LocalDate.now())) {
            throw new RegraNegocioException(
                    "Uma sessão com data futura não pode ser marcada como realizada.");
        }
        status = StatusSessao.REALIZADA;
        exerciciosRealizados.addAll(exercicios);
    }

    /**
     * Muda a sessão de AGENDADA para CANCELADA.
     *
     * @throws RegraNegocioException se a sessão não estiver agendada
     */
    void cancelar() {
        exigirAgendada();
        status = StatusSessao.CANCELADA;
    }

    /**
     * Confere se a sessão ainda está agendada.
     *
     * @throws RegraNegocioException se ela já foi realizada ou cancelada
     */
    private void exigirAgendada() {
        if (status != StatusSessao.AGENDADA) {
            throw new RegraNegocioException(
                    "Somente sessões agendadas podem ser realizadas ou canceladas.");
        }
    }

    /**
     * Calcula a média da dificuldade (1 a 3) dos exercícios feitos.
     *
     * @return a média, ou vazio se não houve exercícios
     */
    public OptionalDouble getDificuldadeMedia() {
        return exerciciosRealizados.stream()
                .mapToInt(exercicio -> exercicio.getDificuldade().getValor())
                .average();
    }

    /**
     * Devolve o aluno.
     *
     * @return o aluno
     */
    public Aluno getAluno() {
        return aluno;
    }

    /**
     * Devolve o instrutor.
     *
     * @return o instrutor
     */
    public Instrutor getInstrutor() {
        return instrutor;
    }

    /**
     * Devolve a data.
     *
     * @return a data
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * Devolve o horário.
     *
     * @return o horário
     */
    public LocalTime getHora() {
        return hora;
    }

    /**
     * Devolve as anotações.
     *
     * @return as anotações, ou um texto vazio
     */
    public String getAnotacoes() {
        return anotacoes;
    }

    /**
     * Altera as anotações. Visível só no pacote modelo.
     *
     * @param anotacoes novo texto (opcional)
     */
    void setAnotacoes(String anotacoes) {
        this.anotacoes = Validador.textoOpcional(anotacoes);
    }

    /**
     * Devolve a situação.
     *
     * @return a situação da sessão
     */
    public StatusSessao getStatus() {
        return status;
    }

    /**
     * Devolve os exercícios feitos em uma lista somente para leitura.
     *
     * @return os exercícios realizados
     */
    public List<Exercicio> getExerciciosRealizados() {
        return Collections.unmodifiableList(exerciciosRealizados);
    }

    /**
     * Compara pela data e, em caso de empate, pelo horário.
     *
     * @param outra sessão comparada
     * @return negativo se esta vem antes, positivo se vem depois, zero se coincidem
     */
    @Override
    public int compareTo(SessaoPilates outra) {
        int porData = data.compareTo(outra.data);
        return porData != 0 ? porData : hora.compareTo(outra.hora);
    }
}
