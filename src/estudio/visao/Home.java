package estudio.visao;

import estudio.DadosExemplo;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Menu principal do sistema. */
public class Home extends TelaBase {

    private static final long serialVersionUID = 1L;

    /** Monta o menu com um botão para cada tela, os dados de exemplo e o botão Sair. */
    public Home() {
        super("Home", 520, 420);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel titulo = new JLabel("Estúdio de Pilates", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));

        JPanel menu = new JPanel(new GridLayout(0, 2, 10, 10));
        menu.add(botaoDeTela("Alunos", TelaAlunos::new));
        menu.add(botaoDeTela("Instrutores", TelaInstrutores::new));
        menu.add(botaoDeTela("Sessões", TelaSessoes::new));
        menu.add(botaoDeTela("Planos de exercícios", TelaPlanos::new));
        menu.add(botaoDeTela("Histórico do aluno", TelaHistorico::new));
        menu.add(botaoDeTela("Exercícios", TelaExercicios::new));
        menu.add(botaoDeTela("Equipamentos", TelaEquipamentos::new));
        menu.add(botaoDeTela("Relatórios", TelaRelatorios::new));

        JPanel rodape = criarPainelBotoes(
                criarBotao("Carregar dados de exemplo", this::carregarExemplo),
                criarBotao("Sair", this::sair));

        JPanel conteudo = new JPanel(new BorderLayout(10, 15));
        conteudo.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 25));
        conteudo.add(titulo, BorderLayout.NORTH);
        conteudo.add(menu, BorderLayout.CENTER);
        conteudo.add(rodape, BorderLayout.SOUTH);
        setContentPane(conteudo);
    }

    /**
     * Cria um botão que abre uma tela e esconde a Home. Vale para qualquer subclasse de
     * TelaBase.
     *
     * @param texto texto do botão
     * @param construtor construtor da tela, que recebe a Home
     * @return o botão
     */
    private JButton botaoDeTela(String texto, Function<JFrame, TelaBase> construtor) {
        return criarBotao(texto, () -> {
            TelaBase tela = construtor.apply(this);
            tela.setVisible(true);
            setVisible(false);
        });
    }

    /** Carrega os dados de exemplo e avisa o usuário. */
    private void carregarExemplo() {
        DadosExemplo.carregar(estudio);
        mostrarInfo("Dados de exemplo carregados.");
    }

    /** Volta para a tela de Login. */
    private void sair() {
        new Login().setVisible(true);
        dispose();
    }
}
