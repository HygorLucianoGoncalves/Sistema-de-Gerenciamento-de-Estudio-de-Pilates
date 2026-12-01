package estudio.modelo;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Aluno do estúdio. Herda de Pessoa. */
public class Aluno extends Pessoa {

    /** Data de nascimento, usada para calcular a idade. */
    private LocalDate dataNascimento;

    /** Nível de experiência no pilates. */
    private Nivel nivelExperiencia;

    /** Objetivo do aluno (obrigatório). */
    private String objetivo;

    /** Histórico de lesões, um item por lesão (opcional). */
    private final List<String> historicoLesoes = new ArrayList<>();

    /** Plano de exercícios atual; nulo enquanto não houver plano. */
    private PlanoExercicios planoExercicios; // null enquanto não houver plano

    /**
     * Cria um aluno sem lesões registradas.
     *
     * @param nome nome do aluno
     * @param cpf CPF com 11 números
     * @param telefone telefone de contato
     * @param email e-mail de contato
     * @param dataNascimento data de nascimento (não pode ser futura)
     * @param nivelExperiencia nível de experiência
     * @param objetivo objetivo do aluno
     * @throws RegraNegocioException se algum campo for inválido
     */
    public Aluno(String nome, String cpf, String telefone, String email,
                 LocalDate dataNascimento, Nivel nivelExperiencia, String objetivo) {
        super(nome, cpf, telefone, email);
        setDataNascimento(dataNascimento);
        setNivelExperiencia(nivelExperiencia);
        setObjetivo(objetivo);
    }

    /**
     * Sobrecarga: cria um aluno com histórico de lesões.
     *
     * @param nome nome do aluno
     * @param cpf CPF com 11 números
     * @param telefone telefone de contato
     * @param email e-mail de contato
     * @param dataNascimento data de nascimento (não pode ser futura)
     * @param nivelExperiencia nível de experiência
     * @param objetivo objetivo do aluno
     * @param historicoLesoes lesões do aluno (linhas em branco são ignoradas)
     * @throws RegraNegocioException se algum campo for inválido
     */
    public Aluno(String nome, String cpf, String telefone, String email,
                 LocalDate dataNascimento, Nivel nivelExperiencia, String objetivo,
                 List<String> historicoLesoes) {
        this(nome, cpf, telefone, email, dataNascimento, nivelExperiencia, objetivo);
        setHistoricoLesoes(historicoLesoes);
    }

    /**
     * Sobrescreve o método de Pessoa.
     *
     * @return o texto Aluno
     */
    @Override
    public String getTipo() {
        return "Aluno";
    }

    /**
     * A idade não é digitada: é calculada a partir da data de nascimento.
     *
     * @return a idade em anos completos
     */
    public int getIdade() {
        return Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    /**
     * Devolve a data de nascimento.
     *
     * @return a data de nascimento
     */
    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    /**
     * A data de nascimento é obrigatória e não pode ser futura.
     *
     * @param dataNascimento nova data
     * @throws RegraNegocioException se for nula ou futura
     */
    public void setDataNascimento(LocalDate dataNascimento) {
        Validador.obrigatorio(dataNascimento, "Preencha o campo Data de nascimento.");
        if (dataNascimento.isAfter(LocalDate.now())) {
            throw new RegraNegocioException("A data de nascimento não pode ser futura.");
        }
        this.dataNascimento = dataNascimento;
    }

    /**
     * Devolve o nível de experiência.
     *
     * @return o nível
     */
    public Nivel getNivelExperiencia() {
        return nivelExperiencia;
    }

    /**
     * Altera o nível de experiência.
     *
     * @param nivelExperiencia novo nível
     * @throws RegraNegocioException se não for informado
     */
    public void setNivelExperiencia(Nivel nivelExperiencia) {
        this.nivelExperiencia =
                Validador.obrigatorio(nivelExperiencia, "Selecione o nível de experiência.");
    }

    /**
     * Devolve o objetivo.
     *
     * @return o objetivo
     */
    public String getObjetivo() {
        return objetivo;
    }

    /**
     * Altera o objetivo.
     *
     * @param objetivo novo objetivo
     * @throws RegraNegocioException se estiver vazio
     */
    public void setObjetivo(String objetivo) {
        this.objetivo = Validador.textoObrigatorio(objetivo, "Objetivo");
    }

    /**
     * Devolve o histórico de lesões em uma lista somente para leitura (encapsulamento).
     *
     * @return as lesões registradas
     */
    public List<String> getHistoricoLesoes() {
        return Collections.unmodifiableList(historicoLesoes);
    }

    /**
     * Substitui o histórico de lesões, que é opcional. Linhas em branco são ignoradas.
     *
     * @param lesoes novas lesões (pode ser nulo)
     */
    public void setHistoricoLesoes(List<String> lesoes) {
        historicoLesoes.clear();
        if (lesoes == null) {
            return;
        }
        for (String lesao : lesoes) {
            if (lesao != null && !lesao.trim().isEmpty()) {
                historicoLesoes.add(lesao.trim());
            }
        }
    }

    /**
     * Devolve o plano atual.
     *
     * @return o plano, ou nulo se o aluno não tiver plano
     */
    public PlanoExercicios getPlanoExercicios() {
        return planoExercicios;
    }

    /**
     * Troca o plano. Visível só no pacote modelo: o plano é alterado pela classe Estudio.
     *
     * @param planoExercicios novo plano, ou nulo para remover
     */
    void setPlanoExercicios(PlanoExercicios planoExercicios) {
        this.planoExercicios = planoExercicios;
    }

    /**
     * Atualiza o cadastro sem mexer no plano de exercícios.
     *
     * @param outro aluno com os novos dados
     */
    void copiarDados(Aluno outro) {
        copiarDadosPessoais(outro);
        this.dataNascimento = outro.dataNascimento;
        this.nivelExperiencia = outro.nivelExperiencia;
        this.objetivo = outro.objetivo;
        setHistoricoLesoes(new ArrayList<>(outro.historicoLesoes));
    }
}
