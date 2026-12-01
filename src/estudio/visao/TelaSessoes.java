package estudio.visao;

import estudio.modelo.Aluno;
import estudio.modelo.Formatos;
import estudio.modelo.Instrutor;
import estudio.modelo.SessaoPilates;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Agenda de sessões: agendar, anotar, realizar e cancelar. */
public class TelaSessoes extends TelaBase {

    private static final long serialVersionUID = 1L;

    // Campos do formulário.
    private final JComboBox<Aluno> comboAluno =
            new JComboBox<>(new Vector<>(estudio.getAlunos()));
    private final JComboBox<Instrutor> comboInstrutor =
            new JComboBox<>(new Vector<>(estudio.getInstrutores()));
    private final JTextField campoData = new JTextField(20);
    private final JTextField campoHora = new JTextField(20);
    private final JTextArea areaAnotacoes = criarAreaTexto(5, 20);

    // Tabela da tela e os objetos de cada linha, na mesma ordem.
    private final DefaultTableModel modelo =
            criarModelo("Data", "Horário", "Aluno", "Instrutor", "Situação");
    private final JTable tabela = criarTabela(modelo);
    private final transient List<SessaoPilates> linhas = new ArrayList<>();

    /**
     * Monta o formulário, a agenda e os botões.
     *
     * @param home tela que volta a aparecer ao fechar
     */
    public TelaSessoes(JFrame home) {
        super("Sessões", 1000, 500, home);

        JPanel formulario = criarFormulario();
        adicionarCampo(formulario, 0, "Aluno:", comboAluno);
        adicionarCampo(formulario, 1, "Instrutor:", comboInstrutor);
        adicionarCampo(formulario, 2, "Data (dd/mm/aaaa):", campoData);
        adicionarCampo(formulario, 3, "Horário (hh:mm):", campoHora);
        adicionarCampo(formulario, 4, "Anotações:", new JScrollPane(areaAnotacoes));

        montarTela(formulario, tabela, criarPainelBotoes(
                criarBotao("Agendar", this::agendar),
                criarBotao("Salvar anotações", this::salvarAnotacoes),
                criarBotao("Marcar como realizada", this::realizar),
                criarBotao("Cancelar sessão", this::cancelar),
                criarBotao("Limpar", this::limpar)));

        aoSelecionar(tabela, this::preencherFormulario);
        listar();
        limpar();
    }

    /** Cria uma sessão com os dados do formulário e a agenda no Estudio. */
    private void agendar() {
        SessaoPilates sessao = new SessaoPilates(
                (Aluno) comboAluno.getSelectedItem(),
                (Instrutor) comboInstrutor.getSelectedItem(),
                lerData(campoData.getText(), "Data"),
                lerHora(campoHora.getText(), "Horário"),
                areaAnotacoes.getText());
        estudio.agendarSessao(sessao);
        listar();
        limpar();
        mostrarInfo("Sessão agendada.");
    }

    /** Grava as anotações na sessão selecionada. */
    private void salvarAnotacoes() {
        estudio.atualizarAnotacoes(selecionado(tabela, linhas), areaAnotacoes.getText());
        listar();
        limpar();
        mostrarInfo("Anotações salvas.");
    }

    /** Marca a sessão selecionada como realizada. */
    private void realizar() {
        estudio.realizarSessao(selecionado(tabela, linhas));
        listar();
        limpar();
        mostrarInfo("Sessão marcada como realizada.");
    }

    /** Cancela a sessão selecionada. */
    private void cancelar() {
        estudio.cancelarSessao(selecionado(tabela, linhas));
        listar();
        limpar();
        mostrarInfo("Sessão cancelada.");
    }

    /** Recarrega a tabela com a agenda ordenada. */
    private void listar() {
        linhas.clear();
        linhas.addAll(estudio.getAgenda());
        modelo.setRowCount(0);
        for (SessaoPilates sessao : linhas) {
            modelo.addRow(new Object[] {sessao.getData().format(Formatos.DATA),
                    sessao.getHora().format(Formatos.HORA), sessao.getAluno(),
                    sessao.getInstrutor(), sessao.getStatus()});
        }
    }

    /** Copia para o formulário os dados da sessão selecionada. */
    private void preencherFormulario() {
        SessaoPilates sessao = selecionado(tabela, linhas);
        if (sessao == null) {
            return;
        }
        comboAluno.setSelectedItem(sessao.getAluno());
        comboInstrutor.setSelectedItem(sessao.getInstrutor());
        campoData.setText(sessao.getData().format(Formatos.DATA));
        campoHora.setText(sessao.getHora().format(Formatos.HORA));
        areaAnotacoes.setText(sessao.getAnotacoes());
    }

    /** Limpa os campos e a seleção e sugere a data de hoje. */
    private void limpar() {
        tabela.clearSelection();
        campoData.setText(LocalDate.now().format(Formatos.DATA));
        campoHora.setText("");
        areaAnotacoes.setText("");
    }
}
