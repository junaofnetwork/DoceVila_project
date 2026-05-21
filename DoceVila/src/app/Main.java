/*
 * ============================================================
 * ARQUIVO: Main.java
 * ============================================================
 *
 * Este arquivo é o começo do sistema.
 * Todo programa Java precisa ter um método main().
 * O main() é o primeiro método executado quando você roda o projeto.
 */
package app;

// Importa a tela de login. Sem esse import, o Main não saberia onde está a classe.
import telas.TelaLoginDoces;

/*
 * A classe abaixo é a estrutura principal deste arquivo.
 * Em Java, todo código fica dentro de uma classe.
 */
public class Main {

    public static void main(String[] args) {
        /*
         * SwingUtilities.invokeLater serve para abrir a tela no momento correto
         * da interface gráfica Swing.
         *
         * Em Swing, é uma boa prática criar telas dentro desse comando.
         */
        javax.swing.SwingUtilities.invokeLater(() -> {
            // Cria a tela de login e deixa ela visível para o usuário.
            new TelaLoginDoces().setVisible(true);
        });
    }
}
