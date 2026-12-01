package estudio.visao;

import estudio.relatorio.Relatorio;
import estudio.relatorio.RelatorioDesempenho;
import estudio.relatorio.RelatorioEvolucao;
import estudio.relatorio.RelatorioSessoes;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Tela que escolhe e mostra um dos relatórios do sistema. */
public class TelaRelatorios extends TelaBase {

    private static final long serialVersionUID = 1L;

    // Escolha do relatório e área onde o texto aparece.
    private final JComboBox<Relatorio> comboRelatorio = new JComboBox<>();
    private final JTextArea areaTexto = new JTextArea();

    /**
     * Monta a caixa com os três relatórios, o botão Gerar e a área de texto.
     *
     * @param home tela que volta a aparecer ao fechar
     */
    public TelaRelatorios(JFrame home) {
        super("Relatórios", 700, 560, home);

        comboRelatorio.addItem(new RelatorioSessoes(estudio));
        comboRelatorio.addItem(new RelatorioEvolucao(estudio));
        comboRelatorio.addItem(new RelatorioDesempenho(estudio));

        areaTexto.setEditable(false);
        areaTexto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Relatório:"));
        topo.add(comboRelatorio);
        topo.add(criarBotao("Gerar", this::gerar));

        JPanel conteudo = new JPanel(new BorderLayout(10, 10));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(topo, BorderLayout.NORTH);
        conteudo.add(new JScrollPane(areaTexto), BorderLayout.CENTER);
        setContentPane(conteudo);
    }

    /**
     * Gera o relatório escolhido. A tela só conhece a interface Relatorio (polimorfismo).
     */
    private void gerar() {
        Relatorio relatorio = (Relatorio) comboRelatorio.getSelectedItem();
        areaTexto.setText(relatorio.gerar());
        areaTexto.setCaretPosition(0);
    }
}
