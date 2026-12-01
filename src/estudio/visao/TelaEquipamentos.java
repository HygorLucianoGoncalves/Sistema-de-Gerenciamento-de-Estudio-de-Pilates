package estudio.visao;

import estudio.modelo.Equipamento;
import estudio.modelo.RegraNegocioException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Gerenciamento dos equipamentos disponíveis no estúdio. */
public class TelaEquipamentos extends TelaBase {

    private static final long serialVersionUID = 1L;

    // Campos do formulário.
    private final JTextField campoNome = new JTextField(20);
    private final JTextField campoQuantidade = new JTextField(20);

    // Tabela da tela e os objetos de cada linha, na mesma ordem.
    private final DefaultTableModel modelo = criarModelo("Equipamento", "Quantidade");
    private final JTable tabela = criarTabela(modelo);
    private final transient List<Equipamento> linhas = new ArrayList<>();

    /**
     * Monta o formulário, a tabela e os botões.
     *
     * @param home tela que volta a aparecer ao fechar
     */
    public TelaEquipamentos(JFrame home) {
        super("Equipamentos", 800, 420, home);

        JPanel formulario = criarFormulario();
        adicionarCampo(formulario, 0, "Nome:", campoNome);
        adicionarCampo(formulario, 1, "Quantidade:", campoQuantidade);

        montarTela(formulario, tabela, criarPainelBotoes(
                criarBotao("Adicionar", this::adicionar),
                criarBotao("Atualizar", this::atualizar),
                criarBotao("Remover", this::remover),
                criarBotao("Limpar", this::limpar)));

        aoSelecionar(tabela, this::preencherFormulario);
        listar();
    }

    /**
     * Monta um objeto Equipamento com os dados do formulário.
     *
     * @return o objeto montado
     * @throws estudio.modelo.RegraNegocioException se a quantidade não for um número
     *     inteiro ou algum campo for inválido
     */
    private Equipamento lerFormulario() {
        int quantidade;
        try {
            quantidade = Integer.parseInt(campoQuantidade.getText().trim());
        } catch (NumberFormatException erro) {
            throw new RegraNegocioException("A quantidade deve ser um número inteiro.");
        }
        return new Equipamento(campoNome.getText(), quantidade);
    }

    /** Inclui o equipamento digitado. */
    private void adicionar() {
        estudio.adicionarEquipamento(lerFormulario());
        listar();
        limpar();
        mostrarInfo("Equipamento adicionado.");
    }

    /** Grava os dados do formulário no equipamento selecionado. */
    private void atualizar() {
        Equipamento atual = selecionado(tabela, linhas);
        estudio.atualizarEquipamento(atual, lerFormulario());
        listar();
        limpar();
        mostrarInfo("Equipamento atualizado.");
    }

    /** Pede confirmação e remove o equipamento selecionado. */
    private void remover() {
        Equipamento equipamento = selecionado(tabela, linhas);
        if (equipamento == null) {
            mostrarErro("Selecione um equipamento na tabela.");
        } else if (confirmar("Remover " + equipamento.getNome() + "?")) {
            estudio.removerEquipamento(equipamento);
            listar();
            limpar();
        }
    }

    /** Recarrega a tabela de equipamentos. */
    private void listar() {
        linhas.clear();
        linhas.addAll(estudio.getEquipamentos());
        modelo.setRowCount(0);
        for (Equipamento equipamento : linhas) {
            modelo.addRow(new Object[] {equipamento.getNome(), equipamento.getQuantidade()});
        }
    }

    /** Copia para o formulário os dados do equipamento selecionado na tabela. */
    private void preencherFormulario() {
        Equipamento equipamento = selecionado(tabela, linhas);
        if (equipamento == null) {
            return;
        }
        campoNome.setText(equipamento.getNome());
        campoQuantidade.setText(String.valueOf(equipamento.getQuantidade()));
    }

    /** Limpa o formulário e a seleção da tabela. */
    private void limpar() {
        tabela.clearSelection();
        campoNome.setText("");
        campoQuantidade.setText("");
    }
}
