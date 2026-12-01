package estudio.visao;

import estudio.modelo.Aluno;
import estudio.modelo.Exercicio;
import estudio.modelo.Formatos;
import estudio.modelo.SessaoPilates;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

/** Consulta de todas as sessões e anotações de um aluno. */
public class TelaHistorico extends TelaBase {

    private static final long serialVersionUID = 1L;

    // Componentes da tela e as sessões de cada linha da tabela.
    private final JComboBox<Aluno> comboAluno =
            new JComboBox<>(new Vector<>(estudio.getAlunos()));
    private final JLabel rotuloTotal = new JLabel();
    private final DefaultTableModel modelo =
            criarModelo("Data", "Horário", "Instrutor", "Situação", "Anotações");
    private final JTable tabela = criarTabela(modelo);
    private final JTextArea areaDetalhes = criarAreaTexto(6, 40);
    private final transient List<SessaoPilates> linhas = new ArrayList<>();

    /**
     * Monta a seleção do aluno, a tabela e a área de detalhes.
     *
     * @param home tela que volta a aparecer ao fechar
     */
    public TelaHistorico(JFrame home) {
        super("Histórico do aluno", 850, 520, home);
        areaDetalhes.setEditable(false);

        JPanel topo = criarFormulario();
        adicionarCampo(topo, 0, "Aluno:", comboAluno);
        adicionarCampo(topo, 1, "Total de sessões:", rotuloTotal);

        JScrollPane detalhes = new JScrollPane(areaDetalhes);
        detalhes.setBorder(BorderFactory.createTitledBorder("Detalhes da sessão"));

        JPanel conteudo = new JPanel(new BorderLayout(10, 10));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(topo, BorderLayout.NORTH);
        conteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);
        conteudo.add(detalhes, BorderLayout.SOUTH);
        setContentPane(conteudo);

        comboAluno.addActionListener(evento -> executar(this::listar));
        aoSelecionar(tabela, this::mostrarDetalhes);
        if (comboAluno.getSelectedItem() != null) {
            listar();
        }
    }

    /** Recarrega a tabela com o histórico do aluno escolhido e mostra o total. */
    private void listar() {
        List<SessaoPilates> historico =
                estudio.historicoDoAluno((Aluno) comboAluno.getSelectedItem());
        linhas.clear();
        linhas.addAll(historico);
        modelo.setRowCount(0);
        for (SessaoPilates sessao : linhas) {
            modelo.addRow(new Object[] {sessao.getData().format(Formatos.DATA),
                    sessao.getHora().format(Formatos.HORA), sessao.getInstrutor(),
                    sessao.getStatus(), sessao.getAnotacoes()});
        }
        rotuloTotal.setText(String.valueOf(linhas.size()));
        areaDetalhes.setText("");
    }

    /** Mostra os exercícios realizados e as anotações da sessão selecionada. */
    private void mostrarDetalhes() {
        SessaoPilates sessao = selecionado(tabela, linhas);
        if (sessao == null) {
            return;
        }
        String exercicios = sessao.getExerciciosRealizados().stream()
                .map(Exercicio::getNome)
                .collect(Collectors.joining(", "));
        areaDetalhes.setText("Exercícios realizados: "
                + (exercicios.isEmpty() ? "-" : exercicios)
                + "\n\nAnotações: "
                + (sessao.getAnotacoes().isEmpty() ? "-" : sessao.getAnotacoes()));
    }
}
