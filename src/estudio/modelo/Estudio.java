package estudio.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe central do sistema: guarda as listas e aplica as regras de negócio. Existe um
 * único Estudio por execução (padrão Singleton). Os dados ficam na memória e são perdidos
 * quando o programa é encerrado.
 */
public class Estudio {

    /** Única instância da classe. */
    private static Estudio instancia;

    /** Instrutores cadastrados. */
    private final List<Instrutor> instrutores = new ArrayList<>();

    /** Alunos cadastrados. */
    private final List<Aluno> alunos = new ArrayList<>();

    /** Agenda com todas as sessões. */
    private final List<SessaoPilates> agenda = new ArrayList<>();

    /** Equipamentos disponíveis. */
    private final List<Equipamento> equipamentos = new ArrayList<>();

    /** Catálogo de exercícios. */
    private final List<Exercicio> exercicios = new ArrayList<>();

    /** Usuários que podem entrar no sistema. */
    private final List<Usuario> usuarios = new ArrayList<>();

    /** Construtor privado: cria o usuário inicial admin, com a senha 123. */
    private Estudio() {
        usuarios.add(new Usuario("admin", "123")); // usuário inicial
    }

    /**
     * Dá acesso à única instância, criando-a no primeiro uso.
     *
     * @return o estúdio
     */
    public static Estudio getInstancia() {
        if (instancia == null) {
            instancia = new Estudio();
        }
        return instancia;
    }

    // ---------------------------------------------------------------- Acesso

    /**
     * Confere o acesso. O login não diferencia maiúsculas de minúsculas; a senha
     * diferencia.
     *
     * @param login login digitado
     * @param senha senha digitada
     * @return o usuário encontrado
     * @throws RegraNegocioException se o login ou a senha estiverem errados
     */
    public Usuario autenticar(String login, String senha) {
        String procurado = Validador.textoOpcional(login);
        for (Usuario usuario : usuarios) {
            if (usuario.getLogin().equalsIgnoreCase(procurado) && usuario.senhaConfere(senha)) {
                return usuario;
            }
        }
        throw new RegraNegocioException("Login ou senha inválidos.");
    }

    /**
     * Cadastra um novo usuário.
     *
     * @param novo usuário a incluir
     * @throws RegraNegocioException se o login já estiver em uso
     */
    public void cadastrarUsuario(Usuario novo) {
        for (Usuario usuario : usuarios) {
            if (usuario.getLogin().equalsIgnoreCase(novo.getLogin())) {
                throw new RegraNegocioException("Este login já está em uso.");
            }
        }
        usuarios.add(novo);
    }

    // ---------------------------------------------------------------- Alunos

    /**
     * Registra um novo aluno.
     *
     * @param aluno aluno a incluir
     * @throws RegraNegocioException se o CPF já pertencer a outro aluno
     */
    public void cadastrarAluno(Aluno aluno) {
        validarCpfUnico(alunos, aluno, null);
        alunos.add(aluno);
    }

    /**
     * Atualiza o cadastro de um aluno, sem mexer no plano dele.
     *
     * @param atual aluno já cadastrado
     * @param novosDados objeto com os dados do formulário
     * @throws RegraNegocioException se o aluno não for selecionado ou o CPF estiver
     *     repetido
     */
    public void atualizarAluno(Aluno atual, Aluno novosDados) {
        exigirCadastrado(alunos, atual, "Selecione um aluno na tabela.");
        validarCpfUnico(alunos, novosDados, atual);
        atual.copiarDados(novosDados);
    }

    /**
     * Remove o aluno, as suas sessões e o seu nome das listas dos instrutores.
     *
     * @param aluno aluno a excluir
     * @throws RegraNegocioException se o aluno não for selecionado
     */
    public void excluirAluno(Aluno aluno) {
        exigirCadastrado(alunos, aluno, "Selecione um aluno na tabela.");
        // Primeiro apaga as ligações com o aluno, depois o cadastro.
        agenda.removeIf(sessao -> sessao.getAluno() == aluno);
        for (Instrutor instrutor : instrutores) {
            instrutor.removerAluno(aluno);
        }
        alunos.remove(aluno);
    }

    /**
     * Procura um aluno pelo CPF, ignorando pontos e traço.
     *
     * @param cpf CPF procurado
     * @return o aluno encontrado
     * @throws RegraNegocioException se o CPF não for informado ou ninguém for encontrado
     */
    public Aluno buscarAlunoPorCpf(String cpf) {
        String procurado = Pessoa.normalizarCpf(cpf);
        if (procurado.isEmpty()) {
            throw new RegraNegocioException("Informe o CPF para a busca.");
        }
        for (Aluno aluno : alunos) {
            if (Pessoa.normalizarCpf(aluno.getCpf()).equals(procurado)) {
                return aluno;
            }
        }
        throw new RegraNegocioException("Nenhum aluno encontrado com este CPF.");
    }

    // ----------------------------------------------------------- Instrutores

    /**
     * Cadastra um instrutor.
     *
     * @param instrutor instrutor a incluir
     * @throws RegraNegocioException se o CPF já pertencer a outro instrutor
     */
    public void cadastrarInstrutor(Instrutor instrutor) {
        validarCpfUnico(instrutores, instrutor, null);
        instrutores.add(instrutor);
    }

    /**
     * Atualiza o cadastro de um instrutor, sem mexer na lista de alunos.
     *
     * @param atual instrutor já cadastrado
     * @param novosDados objeto com os dados do formulário
     * @throws RegraNegocioException se o instrutor não for selecionado ou o CPF estiver
     *     repetido
     */
    public void atualizarInstrutor(Instrutor atual, Instrutor novosDados) {
        exigirCadastrado(instrutores, atual, "Selecione um instrutor na tabela.");
        validarCpfUnico(instrutores, novosDados, atual);
        atual.copiarDados(novosDados);
    }

    /**
     * Remove o instrutor, as suas sessões e os planos elaborados por ele.
     *
     * @param instrutor instrutor a excluir
     * @throws RegraNegocioException se o instrutor não for selecionado
     */
    public void excluirInstrutor(Instrutor instrutor) {
        exigirCadastrado(instrutores, instrutor, "Selecione um instrutor na tabela.");
        agenda.removeIf(sessao -> sessao.getInstrutor() == instrutor);
        for (Aluno aluno : alunos) {
            PlanoExercicios plano = aluno.getPlanoExercicios();
            if (plano != null && plano.getInstrutor() == instrutor) {
                aluno.setPlanoExercicios(null);
            }
        }
        instrutores.remove(instrutor);
    }

    // --------------------------------------------------------------- Sessões

    /**
     * Agenda uma sessão de pilates. Nem o instrutor nem o aluno podem ter outra sessão não
     * cancelada no mesmo período. O aluno entra na lista do instrutor.
     *
     * @param nova sessão a agendar
     * @throws RegraNegocioException se houver conflito de horário, se faltar cadastro ou se
     *     a sessão já tiver sido agendada
     */
    public void agendarSessao(SessaoPilates nova) {
        // 1) Aluno e instrutor precisam estar cadastrados.
        exigirCadastrado(alunos, nova.getAluno(), "Selecione um aluno.");
        exigirCadastrado(instrutores, nova.getInstrutor(), "Selecione um instrutor.");
        if (agenda.contains(nova) || nova.getStatus() != StatusSessao.AGENDADA) {
            throw new RegraNegocioException("Esta sessão não pode ser agendada novamente.");
        }
        // 2) Procura conflito de horário; sessões canceladas não contam.
        for (SessaoPilates existente : agenda) {
            if (existente.getStatus() == StatusSessao.CANCELADA || !existente.sobrepoe(nova)) {
                continue;
            }
            if (existente.getInstrutor() == nova.getInstrutor()) {
                throw new RegraNegocioException("O instrutor já tem sessão neste horário.");
            }
            if (existente.getAluno() == nova.getAluno()) {
                throw new RegraNegocioException("O aluno já tem sessão neste horário.");
            }
        }
        // 3) Grava a sessão e coloca o aluno na lista do instrutor.
        agenda.add(nova);
        nova.getInstrutor().adicionarAluno(nova.getAluno());
    }

    /**
     * Marca a sessão como REALIZADA e guarda os exercícios do plano atual do aluno.
     *
     * @param sessao sessão da agenda
     * @throws RegraNegocioException se nenhuma sessão for selecionada, se ela não estiver
     *     agendada ou se a data for futura
     */
    public void realizarSessao(SessaoPilates sessao) {
        exigirCadastrado(agenda, sessao, "Selecione uma sessão na tabela.");
        PlanoExercicios plano = sessao.getAluno().getPlanoExercicios();
        List<Exercicio> feitos = new ArrayList<>();
        if (plano != null) {
            feitos.addAll(plano.getExercicios());
        }
        sessao.realizar(feitos);
    }

    /**
     * Marca a sessão como CANCELADA e libera o horário.
     *
     * @param sessao sessão da agenda
     * @throws RegraNegocioException se nenhuma sessão for selecionada ou se ela não estiver
     *     agendada
     */
    public void cancelarSessao(SessaoPilates sessao) {
        exigirCadastrado(agenda, sessao, "Selecione uma sessão na tabela.");
        sessao.cancelar();
    }

    /**
     * Altera as anotações de uma sessão em qualquer situação.
     *
     * @param sessao sessão da agenda
     * @param anotacoes novo texto
     * @throws RegraNegocioException se nenhuma sessão for selecionada
     */
    public void atualizarAnotacoes(SessaoPilates sessao, String anotacoes) {
        exigirCadastrado(agenda, sessao, "Selecione uma sessão na tabela.");
        sessao.setAnotacoes(anotacoes);
    }

    /**
     * Consulta o histórico: todas as sessões do aluno, em ordem de data e horário.
     *
     * @param aluno aluno consultado
     * @return uma nova lista com as sessões dele
     * @throws RegraNegocioException se o aluno não for selecionado
     */
    public List<SessaoPilates> historicoDoAluno(Aluno aluno) {
        exigirCadastrado(alunos, aluno, "Selecione um aluno.");
        List<SessaoPilates> historico = new ArrayList<>();
        for (SessaoPilates sessao : agenda) {
            if (sessao.getAluno() == aluno) {
                historico.add(sessao);
            }
        }
        Collections.sort(historico);
        return historico;
    }

    // ---------------------------------------------------- Plano de exercícios

    /**
     * Atualiza o plano de exercícios. Somente um instrutor que atende o aluno pode fazer
     * isso. O novo plano substitui o anterior.
     *
     * @param instrutor instrutor responsável
     * @param aluno aluno que receberá o plano
     * @param escolhidos exercícios do catálogo (pelo menos um)
     * @param orientacoes orientações (opcional)
     * @throws RegraNegocioException se alguma dessas regras não for atendida
     */
    public void atualizarPlano(Instrutor instrutor, Aluno aluno,
                               List<Exercicio> escolhidos, String orientacoes) {
        exigirCadastrado(instrutores, instrutor, "Selecione um instrutor.");
        exigirCadastrado(alunos, aluno, "Selecione um aluno.");
        if (!instrutor.atende(aluno)) {
            throw new RegraNegocioException(
                    "Este aluno não está na lista do instrutor. Agende uma sessão primeiro.");
        }
        // Todos os exercícios escolhidos precisam estar no catálogo.
        if (escolhidos != null) {
            for (Exercicio exercicio : escolhidos) {
                exigirCadastrado(exercicios, exercicio, "Exercício fora do catálogo.");
            }
        }
        aluno.setPlanoExercicios(
                new PlanoExercicios(instrutor, LocalDate.now(), escolhidos, orientacoes));
    }

    // ------------------------------------------------------------ Exercícios

    /**
     * Inclui um exercício no catálogo.
     *
     * @param exercicio exercício a incluir
     * @throws RegraNegocioException se o nome já existir
     */
    public void adicionarExercicio(Exercicio exercicio) {
        validarNomeExercicio(exercicio.getNome(), null);
        exercicios.add(exercicio);
    }

    /**
     * Edita um exercício. A edição vale também para os planos e para o histórico.
     *
     * @param atual exercício do catálogo
     * @param novosDados objeto com os dados do formulário
     * @throws RegraNegocioException se nada for selecionado ou o nome já existir
     */
    public void editarExercicio(Exercicio atual, Exercicio novosDados) {
        exigirCadastrado(exercicios, atual, "Selecione um exercício na tabela.");
        validarNomeExercicio(novosDados.getNome(), atual);
        atual.copiarDados(novosDados);
    }

    /**
     * Remove um exercício do catálogo e dos planos; as sessões já realizadas o mantêm.
     *
     * @param exercicio exercício a remover
     * @throws RegraNegocioException se nada for selecionado
     */
    public void removerExercicio(Exercicio exercicio) {
        exigirCadastrado(exercicios, exercicio, "Selecione um exercício na tabela.");
        for (Aluno aluno : alunos) {
            PlanoExercicios plano = aluno.getPlanoExercicios();
            if (plano != null) {
                aluno.setPlanoExercicios(plano.semExercicio(exercicio));
            }
        }
        exercicios.remove(exercicio);
    }

    // ---------------------------------------------------------- Equipamentos

    /**
     * Inclui um equipamento.
     *
     * @param equipamento equipamento a incluir
     * @throws RegraNegocioException se o nome já existir
     */
    public void adicionarEquipamento(Equipamento equipamento) {
        validarNomeEquipamento(equipamento.getNome(), null);
        equipamentos.add(equipamento);
    }

    /**
     * Atualiza o nome e a quantidade de um equipamento.
     *
     * @param atual equipamento cadastrado
     * @param novosDados objeto com os dados do formulário
     * @throws RegraNegocioException se nada for selecionado ou o nome já existir
     */
    public void atualizarEquipamento(Equipamento atual, Equipamento novosDados) {
        exigirCadastrado(equipamentos, atual, "Selecione um equipamento na tabela.");
        validarNomeEquipamento(novosDados.getNome(), atual);
        atual.copiarDados(novosDados);
    }

    /**
     * Remove um equipamento.
     *
     * @param equipamento equipamento a remover
     * @throws RegraNegocioException se nada for selecionado
     */
    public void removerEquipamento(Equipamento equipamento) {
        exigirCadastrado(equipamentos, equipamento, "Selecione um equipamento na tabela.");
        equipamentos.remove(equipamento);
    }

    // ------------------------------------------- Consultas (somente leitura)

    /**
     * Consulta os alunos (lista somente para leitura).
     *
     * @return os alunos cadastrados
     */
    public List<Aluno> getAlunos() {
        return Collections.unmodifiableList(alunos);
    }

    /**
     * Consulta os instrutores (lista somente para leitura).
     *
     * @return os instrutores cadastrados
     */
    public List<Instrutor> getInstrutores() {
        return Collections.unmodifiableList(instrutores);
    }

    /**
     * Consulta a agenda em ordem de data e horário (lista somente para leitura).
     *
     * @return as sessões ordenadas
     */
    public List<SessaoPilates> getAgenda() {
        List<SessaoPilates> ordenada = new ArrayList<>(agenda);
        Collections.sort(ordenada);
        return Collections.unmodifiableList(ordenada);
    }

    /**
     * Consulta o catálogo (lista somente para leitura).
     *
     * @return os exercícios disponíveis
     */
    public List<Exercicio> getExercicios() {
        return Collections.unmodifiableList(exercicios);
    }

    /**
     * Consulta os equipamentos (lista somente para leitura).
     *
     * @return os equipamentos disponíveis
     */
    public List<Equipamento> getEquipamentos() {
        return Collections.unmodifiableList(equipamentos);
    }

    // ---------------------------------------------------- Validações privadas

    /**
     * Confere se o objeto foi escolhido e está na lista.
     *
     * @param <T> tipo dos itens
     * @param lista lista onde o item deve estar
     * @param item objeto conferido
     * @param mensagem mensagem de erro
     * @throws RegraNegocioException se o item for nulo ou não estiver na lista
     */
    private static <T> void exigirCadastrado(List<T> lista, T item, String mensagem) {
        if (item == null || !lista.contains(item)) {
            throw new RegraNegocioException(mensagem);
        }
    }

    /**
     * Método genérico que confere CPF repetido; serve para alunos e para instrutores.
     *
     * @param <T> tipo de pessoa
     * @param lista lista onde o CPF será procurado
     * @param nova pessoa que será gravada
     * @param ignorada cadastro que está sendo atualizado, ou nulo
     * @throws RegraNegocioException se outra pessoa da lista tiver o mesmo CPF
     */
    private <T extends Pessoa> void validarCpfUnico(List<T> lista, T nova, T ignorada) {
        String cpf = Pessoa.normalizarCpf(nova.getCpf());
        for (T pessoa : lista) {
            if (pessoa != ignorada && Pessoa.normalizarCpf(pessoa.getCpf()).equals(cpf)) {
                throw new RegraNegocioException(
                        "Já existe um " + nova.getTipo().toLowerCase() + " com este CPF.");
            }
        }
    }

    /**
     * Confere nome de exercício repetido, sem diferenciar maiúsculas de minúsculas.
     *
     * @param nome nome conferido
     * @param ignorado exercício que está sendo editado, ou nulo
     * @throws RegraNegocioException se o nome já existir
     */
    private void validarNomeExercicio(String nome, Exercicio ignorado) {
        for (Exercicio exercicio : exercicios) {
            if (exercicio != ignorado && exercicio.getNome().equalsIgnoreCase(nome)) {
                throw new RegraNegocioException("Já existe um exercício com este nome.");
            }
        }
    }

    /**
     * Confere nome de equipamento repetido, sem diferenciar maiúsculas de minúsculas.
     *
     * @param nome nome conferido
     * @param ignorado equipamento que está sendo atualizado, ou nulo
     * @throws RegraNegocioException se o nome já existir
     */
    private void validarNomeEquipamento(String nome, Equipamento ignorado) {
        for (Equipamento equipamento : equipamentos) {
            if (equipamento != ignorado && equipamento.getNome().equalsIgnoreCase(nome)) {
                throw new RegraNegocioException("Já existe um equipamento com este nome.");
            }
        }
    }
}
