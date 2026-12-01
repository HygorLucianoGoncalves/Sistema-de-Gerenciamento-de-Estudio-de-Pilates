package estudio.visao;

import estudio.modelo.Exercicio;
import estudio.modelo.GrupoMuscular;
import estudio.modelo.Nivel;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Gerenciamento de exercícios: adicionar, editar e remover. */
public class TelaExercicios extends TelaBase {

    private static final long serialVersionUID = 1L;

    // Campos do formulário.
    private final JTextField campoNome = new JTextField(20);
    private final JTextArea areaDescricao = criarAreaTexto(5, 20);
    private final JComboBox<GrupoMuscular> comboGrupo =
            new JComboBox<>(GrupoMuscular.values());
    private final JComboBox<Nivel> comboDificuldade = new JComboBox<>(Nivel.values());

    // Tabela da tela e os objetos de cada linha, na mesma ordem.
    private final DefaultTableModel modelo =
            criarModelo("Nome", "Grupo muscular", "Dificuldade", "Descrição");
    private final JTable tabela = criarTabela(modelo);
    private final transient List<Exercicio> linhas = new ArrayList<>();

    /**
     * Monta o formulário, a tabela e os botões.
     *
     * @param home tela que volta a aparecer ao fechar
     */
    public TelaExercicios(JFrame home) {
        super("Exercícios", 950, 480, home);

        JPanel formulario = criarFormulario();
        adicionarCampo(formulario, 0, "Nome:", campoNome);
        adicionarCampo(formulario, 1, "Descrição:", new JScrollPane(areaDescricao));
        adicionarCampo(formulario, 2, "Grupo muscular:", comboGrupo);
        adicionarCampo(formulario, 3, "Dificuldade:", comboDificuldade);

        montarTela(formulario, tabela, criarPainelBotoes(
                criarBotao("Adicionar", this::adicionar),
                criarBotao("Editar", this::editar),
                criarBotao("Remover", this::remover),
                criarBotao("Limpar", this::limpar)));

        aoSelecionar(tabela, this::preencherFormulario);
        listar();
    }

    /**
     * Monta um objeto Exercicio com os dados do formulário; o construtor valida os campos.
     *
     * @return o objeto montado
     * @throws estudio.modelo.RegraNegocioException se algum campo for inválido
     */
    private Exercicio lerFormulario() {
        return new Exercicio(
                campoNome.getText(),
                areaDescricao.getText(),
                (GrupoMuscular) comboGrupo.getSelectedItem(),
                (Nivel) comboDificuldade.getSelectedItem());
    }

    /** Inclui no catálogo o exercício digitado. */
    private void adicionar() {
        estudio.adicionarExercicio(lerFormulario());
        listar();
        limpar();
        mostrarInfo("Exercício adicionado.");
    }

    /** Grava os dados do formulário no exercício selecionado. */
    private void editar() {
        Exercicio atual = selecionado(tabela, linhas);
        estudio.editarExercicio(atual, lerFormulario());
        listar();
        limpar();
        mostrarInfo("Exercício atualizado.");
    }

    /** Pede confirmação e remove o exercício selecionado. */
    private void remover() {
        Exercicio exercicio = selecionado(tabela, linhas);
        if (exercicio == null) {
            mostrarErro("Selecione um exercício na tabela.");
        } else if (confirmar("Remover " + exercicio.getNome()
                + "? Ele também sairá dos planos de exercícios.")) {
            estudio.removerExercicio(exercicio);
            listar();
            limpar();
        }
    }

    /** Recarrega a tabela com o catálogo. */
    private void listar() {
        linhas.clear();
        linhas.addAll(estudio.getExercicios());
        modelo.setRowCount(0);
        for (Exercicio exercicio : linhas) {
            modelo.addRow(new Object[] {exercicio.getNome(), exercicio.getGrupoMuscular(),
                    exercicio.getDificuldade(), exercicio.getDescricao()});
        }
    }

    /** Copia para o formulário os dados do exercício selecionado na tabela. */
    private void preencherFormulario() {
        Exercicio exercicio = selecionado(tabela, linhas);
        if (exercicio == null) {
            return;
        }
        campoNome.setText(exercicio.getNome());
        areaDescricao.setText(exercicio.getDescricao());
        comboGrupo.setSelectedItem(exercicio.getGrupoMuscular());
        comboDificuldade.setSelectedItem(exercicio.getDificuldade());
    }

    /** Limpa o formulário e a seleção da tabela. */
    private void limpar() {
        tabela.clearSelection();
        campoNome.setText("");
        areaDescricao.setText("");
        comboGrupo.setSelectedIndex(0);
        comboDificuldade.setSelectedIndex(0);
    }
}
