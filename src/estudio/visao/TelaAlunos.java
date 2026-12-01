package estudio.visao;

import estudio.modelo.Aluno;
import estudio.modelo.Formatos;
import estudio.modelo.Nivel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Cadastro, consulta, atualização e exclusão de alunos. */
public class TelaAlunos extends TelaBase {

    private static final long serialVersionUID = 1L;

    // Campos do formulário.
    private final JTextField campoNome = new JTextField(20);
    private final JTextField campoCpf = new JTextField(20);
    private final JTextField campoTelefone = new JTextField(20);
    private final JTextField campoEmail = new JTextField(20);
    private final JTextField campoNascimento = new JTextField(20);
    private final JComboBox<Nivel> comboNivel = new JComboBox<>(Nivel.values());
    private final JTextField campoObjetivo = new JTextField(20);
    private final JTextArea areaLesoes = criarAreaTexto(4, 20);
    private final JTextField campoBusca = new JTextField(20);

    // Tabela da tela e os objetos de cada linha, na mesma ordem.
    private final DefaultTableModel modelo =
            criarModelo("Nome", "CPF", "Idade", "Nível", "Telefone");
    private final JTable tabela = criarTabela(modelo);
    private final transient List<Aluno> linhas = new ArrayList<>();

    /**
     * Monta o formulário, a tabela e os botões.
     *
     * @param home tela que volta a aparecer ao fechar
     */
    public TelaAlunos(JFrame home) {
        super("Alunos", 1000, 560, home);

        JPanel formulario = criarFormulario();
        adicionarCampo(formulario, 0, "Nome:", campoNome);
        adicionarCampo(formulario, 1, "CPF:", campoCpf);
        adicionarCampo(formulario, 2, "Telefone:", campoTelefone);
        adicionarCampo(formulario, 3, "E-mail:", campoEmail);
        adicionarCampo(formulario, 4, "Nascimento (dd/mm/aaaa):", campoNascimento);
        adicionarCampo(formulario, 5, "Nível de experiência:", comboNivel);
        adicionarCampo(formulario, 6, "Objetivo:", campoObjetivo);
        adicionarCampo(formulario, 7, "Lesões (uma por linha):", new JScrollPane(areaLesoes));
        adicionarCampo(formulario, 8, "CPF para busca:", campoBusca);

        montarTela(formulario, tabela, criarPainelBotoes(
                criarBotao("Salvar", this::salvar),
                criarBotao("Atualizar", this::atualizar),
                criarBotao("Excluir", this::excluir),
                criarBotao("Limpar", this::limpar),
                criarBotao("Buscar por CPF", this::buscar)));

        aoSelecionar(tabela, this::preencherFormulario);
        listar();
    }

    /**
     * Monta um objeto Aluno com os dados do formulário; o construtor valida os campos.
     *
     * @return o objeto montado
     * @throws estudio.modelo.RegraNegocioException se algum campo for inválido
     */
    private Aluno lerFormulario() {
        return new Aluno(
                campoNome.getText(),
                campoCpf.getText(),
                campoTelefone.getText(),
                campoEmail.getText(),
                lerData(campoNascimento.getText(), "Data de nascimento"),
                (Nivel) comboNivel.getSelectedItem(),
                campoObjetivo.getText(),
                Arrays.asList(areaLesoes.getText().split("\n")));
    }

    /** Cadastra o aluno digitado e atualiza a tabela. */
    private void salvar() {
        Aluno aluno = lerFormulario();
        estudio.cadastrarAluno(aluno);
        listar();
        limpar();
        mostrarInfo(aluno.getTipo() + " cadastrado com sucesso!");
    }

    /** Grava os dados do formulário no aluno selecionado. */
    private void atualizar() {
        Aluno atual = selecionado(tabela, linhas);
        estudio.atualizarAluno(atual, lerFormulario());
        listar();
        limpar();
        mostrarInfo("Cadastro atualizado.");
    }

    /** Pede confirmação e exclui o aluno selecionado. */
    private void excluir() {
        Aluno aluno = selecionado(tabela, linhas);
        if (aluno == null) {
            mostrarErro("Selecione um aluno na tabela.");
        } else if (confirmar("Excluir " + aluno.getNome()
                + "? As sessões e o plano do aluno também serão removidos.")) {
            estudio.excluirAluno(aluno);
            listar();
            limpar();
        }
    }

    /** Procura o CPF informado e seleciona o aluno na tabela. */
    private void buscar() {
        Aluno aluno = estudio.buscarAlunoPorCpf(campoBusca.getText());
        int linha = linhas.indexOf(aluno);
        tabela.setRowSelectionInterval(linha, linha);
        tabela.scrollRectToVisible(tabela.getCellRect(linha, 0, true));
        preencherFormulario();
    }

    /** Recarrega a tabela com os alunos cadastrados. */
    private void listar() {
        linhas.clear();
        linhas.addAll(estudio.getAlunos());
        modelo.setRowCount(0);
        for (Aluno aluno : linhas) {
            modelo.addRow(new Object[] {aluno.getNome(), aluno.getCpf(), aluno.getIdade(),
                    aluno.getNivelExperiencia(), aluno.getTelefone()});
        }
    }

    /** Copia para o formulário os dados do aluno selecionado na tabela. */
    private void preencherFormulario() {
        Aluno aluno = selecionado(tabela, linhas);
        if (aluno == null) {
            return;
        }
        campoNome.setText(aluno.getNome());
        campoCpf.setText(aluno.getCpf());
        campoTelefone.setText(aluno.getTelefone());
        campoEmail.setText(aluno.getEmail());
        campoNascimento.setText(aluno.getDataNascimento().format(Formatos.DATA));
        comboNivel.setSelectedItem(aluno.getNivelExperiencia());
        campoObjetivo.setText(aluno.getObjetivo());
        areaLesoes.setText(String.join("\n", aluno.getHistoricoLesoes()));
    }

    /** Limpa o formulário e a seleção da tabela. */
    private void limpar() {
        tabela.clearSelection();
        campoNome.setText("");
        campoCpf.setText("");
        campoTelefone.setText("");
        campoEmail.setText("");
        campoNascimento.setText("");
        comboNivel.setSelectedIndex(0);
        campoObjetivo.setText("");
        areaLesoes.setText("");
        campoBusca.setText("");
    }
}
