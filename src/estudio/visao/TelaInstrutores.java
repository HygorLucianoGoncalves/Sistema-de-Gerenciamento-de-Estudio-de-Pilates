package estudio.visao;

import estudio.modelo.Aluno;
import estudio.modelo.Instrutor;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Cadastro de instrutores e consulta da lista de alunos de cada um. */
public class TelaInstrutores extends TelaBase {

    private static final long serialVersionUID = 1L;

    // Campos do formulário.
    private final JTextField campoNome = new JTextField(20);
    private final JTextField campoCpf = new JTextField(20);
    private final JTextField campoTelefone = new JTextField(20);
    private final JTextField campoEmail = new JTextField(20);
    private final JTextField campoRegistro = new JTextField(20);
    private final JTextField campoEspecialidade = new JTextField(20);
    private final JTextArea areaAlunos = criarAreaTexto(6, 20);

    // Tabela da tela e os objetos de cada linha, na mesma ordem.
    private final DefaultTableModel modelo =
            criarModelo("Nome", "CPF", "Registro", "Especialidade", "Alunos");
    private final JTable tabela = criarTabela(modelo);
    private final transient List<Instrutor> linhas = new ArrayList<>();

    /**
     * Monta o formulário, a tabela e os botões.
     *
     * @param home tela que volta a aparecer ao fechar
     */
    public TelaInstrutores(JFrame home) {
        super("Instrutores", 1000, 520, home);
        areaAlunos.setEditable(false);

        JPanel formulario = criarFormulario();
        adicionarCampo(formulario, 0, "Nome:", campoNome);
        adicionarCampo(formulario, 1, "CPF:", campoCpf);
        adicionarCampo(formulario, 2, "Telefone:", campoTelefone);
        adicionarCampo(formulario, 3, "E-mail:", campoEmail);
        adicionarCampo(formulario, 4, "Registro profissional:", campoRegistro);
        adicionarCampo(formulario, 5, "Especialidade:", campoEspecialidade);
        adicionarCampo(formulario, 6, "Alunos do instrutor:", new JScrollPane(areaAlunos));

        montarTela(formulario, tabela, criarPainelBotoes(
                criarBotao("Salvar", this::salvar),
                criarBotao("Atualizar", this::atualizar),
                criarBotao("Excluir", this::excluir),
                criarBotao("Limpar", this::limpar)));

        aoSelecionar(tabela, this::preencherFormulario);
        listar();
    }

    /**
     * Monta um objeto Instrutor com os dados do formulário; o construtor valida os campos.
     *
     * @return o objeto montado
     * @throws estudio.modelo.RegraNegocioException se algum campo for inválido
     */
    private Instrutor lerFormulario() {
        return new Instrutor(
                campoNome.getText(),
                campoCpf.getText(),
                campoTelefone.getText(),
                campoEmail.getText(),
                campoRegistro.getText(),
                campoEspecialidade.getText());
    }

    /** Cadastra o instrutor digitado e atualiza a tabela. */
    private void salvar() {
        Instrutor instrutor = lerFormulario();
        estudio.cadastrarInstrutor(instrutor);
        listar();
        limpar();
        mostrarInfo(instrutor.getTipo() + " cadastrado com sucesso!");
    }

    /** Grava os dados do formulário no instrutor selecionado. */
    private void atualizar() {
        Instrutor atual = selecionado(tabela, linhas);
        estudio.atualizarInstrutor(atual, lerFormulario());
        listar();
        limpar();
        mostrarInfo("Cadastro atualizado.");
    }

    /** Pede confirmação e exclui o instrutor selecionado. */
    private void excluir() {
        Instrutor instrutor = selecionado(tabela, linhas);
        if (instrutor == null) {
            mostrarErro("Selecione um instrutor na tabela.");
        } else if (confirmar("Excluir " + instrutor.getNome()
                + "? As sessões e os planos ligados a ele também serão removidos.")) {
            estudio.excluirInstrutor(instrutor);
            listar();
            limpar();
        }
    }

    /** Recarrega a tabela com os instrutores cadastrados. */
    private void listar() {
        linhas.clear();
        linhas.addAll(estudio.getInstrutores());
        modelo.setRowCount(0);
        for (Instrutor instrutor : linhas) {
            modelo.addRow(new Object[] {instrutor.getNome(), instrutor.getCpf(),
                    instrutor.getRegistroProfissional(), instrutor.getEspecialidade(),
                    instrutor.getAlunos().size()});
        }
    }

    /**
     * Copia para o formulário os dados do instrutor selecionado e mostra os alunos dele.
     */
    private void preencherFormulario() {
        Instrutor instrutor = selecionado(tabela, linhas);
        if (instrutor == null) {
            return;
        }
        campoNome.setText(instrutor.getNome());
        campoCpf.setText(instrutor.getCpf());
        campoTelefone.setText(instrutor.getTelefone());
        campoEmail.setText(instrutor.getEmail());
        campoRegistro.setText(instrutor.getRegistroProfissional());
        campoEspecialidade.setText(instrutor.getEspecialidade());
        StringBuilder nomes = new StringBuilder();
        for (Aluno aluno : instrutor.getAlunos()) {
            nomes.append(aluno.getNome()).append('\n');
        }
        areaAlunos.setText(nomes.toString());
    }

    /** Limpa o formulário e a seleção da tabela. */
    private void limpar() {
        tabela.clearSelection();
        campoNome.setText("");
        campoCpf.setText("");
        campoTelefone.setText("");
        campoEmail.setText("");
        campoRegistro.setText("");
        campoEspecialidade.setText("");
        areaAlunos.setText("");
    }
}
