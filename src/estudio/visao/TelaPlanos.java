package estudio.visao;

import estudio.modelo.Aluno;
import estudio.modelo.Exercicio;
import estudio.modelo.Formatos;
import estudio.modelo.Instrutor;
import estudio.modelo.PlanoExercicios;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

/** Tela em que o instrutor escolhe um aluno seu e atualiza o plano de exercícios. */
public class TelaPlanos extends TelaBase {

    private static final long serialVersionUID = 1L;

    // Escolha do instrutor e do aluno, dados do aluno e orientações.
    private final JComboBox<Instrutor> comboInstrutor =
            new JComboBox<>(new Vector<>(estudio.getInstrutores()));
    private final JComboBox<Aluno> comboAluno = new JComboBox<>();
    private final JLabel rotuloAluno = new JLabel(" ");
    private final JTextArea areaOrientacoes = criarAreaTexto(2, 40);

    /** Tabela do catálogo: a primeira coluna é uma caixa de marcação. */
    private final DefaultTableModel modeloCatalogo = new DefaultTableModel(
            new String[] {"Incluir", "Exercício", "Grupo muscular", "Dificuldade"}, 0) {
        private static final long serialVersionUID = 1L;

        // A coluna Incluir é mostrada como caixa de marcação.
        @Override
        public Class<?> getColumnClass(int coluna) {
            return coluna == 0 ? Boolean.class : Object.class;
        }

        // Só a caixa de marcação pode ser alterada.
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return coluna == 0;
        }
    };
    private final JTable tabelaCatalogo = criarTabela(modeloCatalogo);
    private final transient List<Exercicio> catalogo = new ArrayList<>();

    // Tabela dos planos atuais e os alunos de cada linha.
    private final DefaultTableModel modeloPlanos =
            criarModelo("Aluno", "Instrutor", "Atualizado em", "Exercícios");
    private final JTable tabelaPlanos = criarTabela(modeloPlanos);
    private final transient List<Aluno> alunosComPlano = new ArrayList<>();

    /**
     * Monta as caixas de seleção, o catálogo, as orientações e a lista de planos.
     *
     * @param home tela que volta a aparecer ao fechar
     */
    public TelaPlanos(JFrame home) {
        super("Planos de exercícios", 900, 680, home);

        JPanel escolha = criarFormulario();
        adicionarCampo(escolha, 0, "Instrutor:", comboInstrutor);
        adicionarCampo(escolha, 1, "Aluno do instrutor:", comboAluno);
        adicionarCampo(escolha, 2, "Dados do aluno:", rotuloAluno);

        JPanel edicao = new JPanel(new BorderLayout(5, 5));
        edicao.add(comTitulo("Exercícios do plano", new JScrollPane(tabelaCatalogo)),
                BorderLayout.CENTER);
        edicao.add(comTitulo("Orientações", new JScrollPane(areaOrientacoes)),
                BorderLayout.SOUTH);

        JScrollPane planos = new JScrollPane(tabelaPlanos);
        planos.setPreferredSize(new Dimension(0, 120));
        JPanel rodape = new JPanel(new BorderLayout(5, 5));
        rodape.add(criarPainelBotoes(criarBotao("Salvar plano", this::salvar)),
                BorderLayout.NORTH);
        rodape.add(comTitulo("Planos atuais", planos), BorderLayout.CENTER);

        JPanel conteudo = new JPanel(new BorderLayout(10, 10));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(escolha, BorderLayout.NORTH);
        conteudo.add(edicao, BorderLayout.CENTER);
        conteudo.add(rodape, BorderLayout.SOUTH);
        setContentPane(conteudo);

        // Eventos: trocar o instrutor ou o aluno atualiza a tela.
        comboInstrutor.addActionListener(evento -> carregarAlunos());
        comboAluno.addActionListener(evento -> carregarPlano());
        aoSelecionar(tabelaPlanos, this::abrirPlanoSelecionado);

        carregarCatalogo();
        listarPlanos();
        carregarAlunos();
    }

    /**
     * Envolve um componente em um painel com borda e título.
     *
     * @param titulo texto da borda
     * @param componente conteúdo do painel
     * @return o painel
     */
    private static JPanel comTitulo(String titulo, JComponent componente) {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createTitledBorder(titulo));
        painel.add(componente);
        return painel;
    }

    /** Preenche a tabela com os exercícios do catálogo, todos desmarcados. */
    private void carregarCatalogo() {
        catalogo.clear();
        catalogo.addAll(estudio.getExercicios());
        modeloCatalogo.setRowCount(0);
        for (Exercicio exercicio : catalogo) {
            modeloCatalogo.addRow(new Object[] {false, exercicio.getNome(),
                    exercicio.getGrupoMuscular(), exercicio.getDificuldade()});
        }
    }

    /** Mostra na caixa de seleção só os alunos da lista do instrutor escolhido. */
    private void carregarAlunos() {
        Instrutor instrutor = (Instrutor) comboInstrutor.getSelectedItem();
        Vector<Aluno> alunos = new Vector<>();
        if (instrutor != null) {
            alunos.addAll(instrutor.getAlunos());
        }
        comboAluno.setModel(new DefaultComboBoxModel<>(alunos));
        carregarPlano();
    }

    /**
     * Mostra o nível e as lesões do aluno, marca os exercícios do plano atual e mostra as
     * orientações.
     */
    private void carregarPlano() {
        Aluno aluno = (Aluno) comboAluno.getSelectedItem();
        PlanoExercicios plano = aluno == null ? null : aluno.getPlanoExercicios();
        if (aluno == null) {
            rotuloAluno.setText("Sem alunos: agende uma sessão para o instrutor primeiro.");
        } else {
            String lesoes = aluno.getHistoricoLesoes().isEmpty()
                    ? "nenhuma" : String.join(", ", aluno.getHistoricoLesoes());
            rotuloAluno.setText("Nível: " + aluno.getNivelExperiencia() + " | Lesões: " + lesoes);
        }
        // Marca no catálogo os exercícios que já estão no plano.
        for (int linha = 0; linha < catalogo.size(); linha++) {
            boolean marcado = plano != null
                    && plano.getExercicios().contains(catalogo.get(linha));
            modeloCatalogo.setValueAt(marcado, linha, 0);
        }
        areaOrientacoes.setText(plano == null ? "" : plano.getOrientacoes());
    }

    /** Reúne os exercícios marcados e atualiza o plano pelo Estudio. */
    private void salvar() {
        List<Exercicio> escolhidos = new ArrayList<>();
        for (int linha = 0; linha < catalogo.size(); linha++) {
            if (Boolean.TRUE.equals(modeloCatalogo.getValueAt(linha, 0))) {
                escolhidos.add(catalogo.get(linha));
            }
        }
        estudio.atualizarPlano(
                (Instrutor) comboInstrutor.getSelectedItem(),
                (Aluno) comboAluno.getSelectedItem(),
                escolhidos,
                areaOrientacoes.getText());
        listarPlanos();
        mostrarInfo("Plano de exercícios atualizado.");
    }

    /** Recarrega a tabela com os planos atuais. */
    private void listarPlanos() {
        alunosComPlano.clear();
        modeloPlanos.setRowCount(0);
        for (Aluno aluno : estudio.getAlunos()) {
            PlanoExercicios plano = aluno.getPlanoExercicios();
            if (plano != null) {
                alunosComPlano.add(aluno);
                String nomes = plano.getExercicios().stream()
                        .map(Exercicio::getNome)
                        .collect(Collectors.joining(", "));
                modeloPlanos.addRow(new Object[] {aluno, plano.getInstrutor(),
                        plano.getDataAtualizacao().format(Formatos.DATA), nomes});
            }
        }
    }

    /** Abre para atualização o plano escolhido na tabela. */
    private void abrirPlanoSelecionado() {
        Aluno aluno = selecionado(tabelaPlanos, alunosComPlano);
        if (aluno != null) {
            comboInstrutor.setSelectedItem(aluno.getPlanoExercicios().getInstrutor());
            comboAluno.setSelectedItem(aluno);
        }
    }
}
