package estudio.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Instrutor do estúdio. Herda de Pessoa. */
public class Instrutor extends Pessoa {

    /** Registro profissional (CREF ou CREFITO). */
    private String registroProfissional; // CREF ou CREFITO

    /** Especialidade do instrutor. */
    private String especialidade;

    /** Alunos atendidos pelo instrutor. */
    private final List<Aluno> alunos = new ArrayList<>();

    /**
     * Cria um instrutor com a lista de alunos vazia.
     *
     * @param nome nome do instrutor
     * @param cpf CPF com 11 números
     * @param telefone telefone de contato
     * @param email e-mail de contato
     * @param registroProfissional registro CREF ou CREFITO
     * @param especialidade especialidade
     * @throws RegraNegocioException se algum campo for inválido
     */
    public Instrutor(String nome, String cpf, String telefone, String email,
                     String registroProfissional, String especialidade) {
        super(nome, cpf, telefone, email);
        setRegistroProfissional(registroProfissional);
        setEspecialidade(especialidade);
    }

    /**
     * Sobrescreve o método de Pessoa.
     *
     * @return o texto Instrutor
     */
    @Override
    public String getTipo() {
        return "Instrutor";
    }

    /**
     * Devolve o registro profissional.
     *
     * @return o registro
     */
    public String getRegistroProfissional() {
        return registroProfissional;
    }

    /**
     * Altera o registro profissional.
     *
     * @param registroProfissional novo registro
     * @throws RegraNegocioException se estiver vazio
     */
    public void setRegistroProfissional(String registroProfissional) {
        this.registroProfissional =
                Validador.textoObrigatorio(registroProfissional, "Registro profissional");
    }

    /**
     * Devolve a especialidade.
     *
     * @return a especialidade
     */
    public String getEspecialidade() {
        return especialidade;
    }

    /**
     * Altera a especialidade.
     *
     * @param especialidade nova especialidade
     * @throws RegraNegocioException se estiver vazia
     */
    public void setEspecialidade(String especialidade) {
        this.especialidade = Validador.textoObrigatorio(especialidade, "Especialidade");
    }

    /**
     * Devolve os alunos em uma lista somente para leitura (encapsulamento).
     *
     * @return os alunos do instrutor
     */
    public List<Aluno> getAlunos() {
        return Collections.unmodifiableList(alunos);
    }

    /**
     * Informa se o aluno está na lista deste instrutor.
     *
     * @param aluno aluno procurado
     * @return verdadeiro se o instrutor atende o aluno
     */
    public boolean atende(Aluno aluno) {
        return alunos.contains(aluno);
    }

    /**
     * O aluno entra na lista uma única vez, quando uma sessão é agendada.
     *
     * @param aluno aluno a incluir
     */
    void adicionarAluno(Aluno aluno) {
        if (!atende(aluno)) {
            alunos.add(aluno);
        }
    }

    /**
     * Retira o aluno da lista (usado quando o aluno é excluído).
     *
     * @param aluno aluno a retirar
     */
    void removerAluno(Aluno aluno) {
        alunos.remove(aluno);
    }

    /**
     * Atualiza o cadastro sem mexer na lista de alunos.
     *
     * @param outro instrutor com os novos dados
     */
    void copiarDados(Instrutor outro) {
        copiarDadosPessoais(outro);
        this.registroProfissional = outro.registroProfissional;
        this.especialidade = outro.especialidade;
    }
}
