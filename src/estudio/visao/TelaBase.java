package estudio.visao;

import estudio.modelo.Estudio;
import estudio.modelo.Formatos;
import estudio.modelo.RegraNegocioException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Classe-base das telas: reúne o que todas elas têm em comum. Herda de JFrame. */
public abstract class TelaBase extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Estúdio compartilhado por todas as telas. */
    protected final transient Estudio estudio = Estudio.getInstancia();

    /**
     * Cria uma janela centralizada, que é apenas descartada ao ser fechada.
     *
     * @param titulo título da janela
     * @param largura largura em pixels
     * @param altura altura em pixels
     */
    protected TelaBase(String titulo, int largura, int altura) {
        super(titulo + " - Estúdio de Pilates");
        setSize(largura, altura);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    /**
     * Cria uma janela que, ao ser fechada, faz a tela anterior aparecer de novo.
     *
     * @param titulo título da janela
     * @param largura largura em pixels
     * @param altura altura em pixels
     * @param anterior tela que será mostrada novamente
     */
    protected TelaBase(String titulo, int largura, int altura, JFrame anterior) {
        this(titulo, largura, altura);
        // WindowAdapter: só o evento de janela fechada interessa.
        addWindowListener(new WindowAdapter() {
            // Mostra de novo a tela anterior.
            @Override
            public void windowClosed(WindowEvent evento) {
                anterior.setVisible(true);
            }
        });
    }

    // ------------------------------------------------------------- Mensagens

    /**
     * Executa a ação e mostra a mensagem se alguma regra for violada.
     *
     * @param acao o que deve ser feito
     */
    protected void executar(Runnable acao) {
        try {
            acao.run();
        } catch (RegraNegocioException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    /**
     * Mostra uma mensagem de atenção.
     *
     * @param mensagem texto do erro
     */
    protected void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Mostra uma mensagem de informação.
     *
     * @param mensagem texto mostrado
     */
    protected void mostrarInfo(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Estúdio de Pilates",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Faz uma pergunta de sim ou não.
     *
     * @param pergunta texto da pergunta
     * @return verdadeiro se o usuário responder sim
     */
    protected boolean confirmar(String pergunta) {
        return JOptionPane.showConfirmDialog(this, pergunta, "Confirmação",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // ------------------------------------------------------------ Componentes

    /**
     * Cria um botão cujo clique (ActionListener) passa pelo método executar.
     *
     * @param texto texto do botão
     * @param acao o que o botão faz
     * @return o botão pronto
     */
    protected JButton criarBotao(String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(evento -> executar(acao));
        return botao;
    }

    /**
     * Cria um painel de formulário em grade.
     *
     * @return o painel vazio
     */
    protected static JPanel criarFormulario() {
        return new JPanel(new GridBagLayout());
    }

    /**
     * Coloca um rótulo e um campo em uma linha do formulário.
     *
     * @param formulario painel criado por criarFormulario()
     * @param linha número da linha, começando em zero
     * @param rotulo texto do rótulo
     * @param campo componente de entrada
     */
    protected static void adicionarCampo(JPanel formulario, int linha,
                                         String rotulo, JComponent campo) {
        GridBagConstraints posicao = new GridBagConstraints();
        posicao.gridx = 0;
        posicao.gridy = linha;
        posicao.anchor = GridBagConstraints.NORTHWEST;
        posicao.insets = new Insets(4, 4, 4, 8);
        formulario.add(new JLabel(rotulo), posicao);

        posicao.gridx = 1;
        posicao.weightx = 1;
        posicao.fill = GridBagConstraints.HORIZONTAL;
        posicao.insets = new Insets(4, 0, 4, 4);
        formulario.add(campo, posicao);
    }

    /**
     * Cria uma área de texto com quebra automática de linha.
     *
     * @param linhas linhas visíveis
     * @param colunas largura em colunas
     * @return a área de texto
     */
    protected static JTextArea criarAreaTexto(int linhas, int colunas) {
        JTextArea area = new JTextArea(linhas, colunas);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    /**
     * Cria um modelo de tabela em que o usuário não edita as células.
     *
     * @param colunas nomes das colunas
     * @return o modelo vazio
     */
    protected static DefaultTableModel criarModelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            private static final long serialVersionUID = 1L;

            // Nenhuma célula pode ser digitada.
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    /**
     * Cria uma tabela com seleção de uma linha por vez.
     *
     * @param modelo dados da tabela
     * @return a tabela
     */
    protected static JTable criarTabela(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(22);
        tabela.getTableHeader().setReorderingAllowed(false);
        return tabela;
    }

    /**
     * Chama a ação quando o usuário escolhe uma linha (ListSelectionListener).
     *
     * @param tabela tabela observada
     * @param acao o que fazer na seleção
     */
    protected static void aoSelecionar(JTable tabela, Runnable acao) {
        tabela.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                acao.run();
            }
        });
    }

    /**
     * Devolve o objeto da linha escolhida.
     *
     * @param <T> tipo dos itens
     * @param tabela tabela consultada
     * @param itens objetos na mesma ordem das linhas
     * @return o objeto, ou nulo se nenhuma linha estiver selecionada
     */
    protected static <T> T selecionado(JTable tabela, List<T> itens) {
        int linha = tabela.getSelectedRow();
        return linha >= 0 && linha < itens.size() ? itens.get(linha) : null;
    }

    /**
     * Coloca os botões lado a lado, centralizados.
     *
     * @param botoes botões do painel
     * @return o painel
     */
    protected static JPanel criarPainelBotoes(JButton... botoes) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        for (JButton botao : botoes) {
            painel.add(botao);
        }
        return painel;
    }

    /**
     * Aplica o layout padrão: formulário à esquerda, tabela no centro e botões embaixo.
     *
     * @param formulario campos de entrada
     * @param tabela tabela de registros
     * @param botoes painel de botões
     */
    protected void montarTela(Component formulario, JTable tabela, JPanel botoes) {
        JPanel conteudo = new JPanel(new BorderLayout(10, 10));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.add(formulario, BorderLayout.NORTH);
        conteudo.add(esquerda, BorderLayout.WEST);
        conteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);
        conteudo.add(botoes, BorderLayout.SOUTH);
        setContentPane(conteudo);
    }

    // ------------------------------------------------------ Leitura de campos

    /**
     * Converte o texto digitado em data.
     *
     * @param texto data no formato dd/mm/aaaa
     * @param campo nome do campo, usado na mensagem de erro
     * @return a data
     * @throws RegraNegocioException se o texto não for uma data válida
     */
    protected static LocalDate lerData(String texto, String campo) {
        try {
            return LocalDate.parse(texto.trim(), Formatos.DATA);
        } catch (DateTimeParseException erro) {
            throw new RegraNegocioException(
                    "Valor inválido no campo " + campo + ". Use o formato dd/mm/aaaa.");
        }
    }

    /**
     * Converte o texto digitado em horário.
     *
     * @param texto horário no formato hh:mm
     * @param campo nome do campo, usado na mensagem de erro
     * @return o horário
     * @throws RegraNegocioException se o texto não for um horário válido
     */
    protected static LocalTime lerHora(String texto, String campo) {
        try {
            return LocalTime.parse(texto.trim(), Formatos.HORA);
        } catch (DateTimeParseException erro) {
            throw new RegraNegocioException(
                    "Valor inválido no campo " + campo + ". Use o formato hh:mm.");
        }
    }
}
