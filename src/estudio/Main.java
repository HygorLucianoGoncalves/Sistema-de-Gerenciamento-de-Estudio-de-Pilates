package estudio;

import estudio.visao.Login;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Ponto de partida do sistema: define o tema das telas e abre o Login. */
public final class Main {

    /** Construtor privado: a classe só tem métodos estáticos e não é instanciada. */
    private Main() {
        // Sem nada a preparar.
    }

    /**
     * Inicia o sistema. A primeira tela é criada na thread de eventos do Swing.
     *
     * @param args argumentos da linha de comando (não são usados)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            usarTemaNimbus();
            new Login().setVisible(true);
        });
    }

    /**
     * Aplica o tema Nimbus; se ele não estiver disponível, mantém o tema padrão do Java.
     */
    private static void usarTemaNimbus() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (ReflectiveOperationException
                | javax.swing.UnsupportedLookAndFeelException erro) {
            // Se o tema não existir, o Java usa o tema padrão.
        }
    }
}
