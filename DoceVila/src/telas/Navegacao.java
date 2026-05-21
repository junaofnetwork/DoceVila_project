/*
 * ============================================================
 * PROJETO DOCES DA VILA - VERSÃO COMENTADA E DIDÁTICA
 * ============================================================
 *
 * Objetivo desta versão:
 * - deixar o código mais fácil de estudar;
 * - explicar o que cada parte faz;
 * - mostrar a separação entre TELA, DAO e BANCO DE DADOS;
 * - manter o design visual do projeto, usando o laranja padrão.
 *
 * Como ler este projeto:
 * 1) As classes dentro de "telas" cuidam da interface gráfica Swing.
 * 2) As classes dentro de "dao" cuidam do banco MySQL.
 * 3) A classe "ConexaoBancoDao" abre a conexão com o banco.
 * 4) A classe "Tema" centraliza cores, fontes, botões e tabelas.
 * 5) A classe "Navegacao" monta o menu lateral e abre as telas.
 *
 * Dica para estudar:
 * Leia primeiro app/Main.java, depois TelaLoginDoces.java,
 * depois UsuarioDao.java e ConexaoBancoDao.java.
 * Assim você entende o fluxo: iniciar sistema -> login -> banco -> dashboard.
 */

/*
 * MENU E NAVEGAÇÃO ENTRE TELAS
 *
 * Esta classe cria o menu lateral usado nas telas principais.
 * Quando o usuário clica em "Produtos", "Clientes", "Estoque" etc.,
 * esta classe decide qual JFrame abrir.
 *
 * Isso evita copiar o mesmo menu manualmente em todas as telas.
 */

package telas;

import javax.swing.*;
import java.awt.*;

public final class Navegacao {
    private static final String[] ITENS = {
            "Pagina Inicial", "Clientes", "Produtos", "Estoque", "Encomendas", "Fornecedores", "Usuarios"
    };

    private Navegacao() {}

    /*
     * Cria o menu lateral padrão do sistema.
     * Recebe a tela atual para conseguir fechá-la ao abrir outra.
     */
    public static JPanel criarMenu(JFrame telaAtual, String selecionado) {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Tema.LARANJA);
        menu.setPreferredSize(new Dimension(250, 100));
        menu.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        for (String item : ITENS) {
            JButton btn = Tema.criarBotaoMenu(item, item.equals(selecionado));
            btn.addActionListener(e -> abrir(telaAtual, item));
            menu.add(btn);
            menu.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        menu.add(Box.createVerticalGlue());
        JButton logout = Tema.criarBotaoMenu("Log-Out", false);
        logout.addActionListener(e -> {
            int opcao = JOptionPane.showConfirmDialog(
                    telaAtual,
                    "Deseja sair e voltar para o login?",
                    "Log-Out",
                    JOptionPane.YES_NO_OPTION
            );
            if (opcao == JOptionPane.YES_OPTION) {
                new TelaLoginDoces().setVisible(true);
                telaAtual.dispose();
            }
        });
        menu.add(logout);
        return menu;
    }

    public static void abrir(JFrame atual, String destino) {
        JFrame novaTela;
        switch (destino) {
            case "Pagina Inicial":
                novaTela = new TelaDashboardDoces();
                break;
            case "Clientes":
                novaTela = new TelaListaClientes();
                break;
            case "Produtos":
                novaTela = new TelaListaProdutos();
                break;
            case "Estoque":
                novaTela = new TelaEstoque();
                break;
            case "Encomendas":
                novaTela = new TelaEncomendasDoces();
                break;
            case "Fornecedores":
                novaTela = new TelaFornecedoresDoces();
                break;
            case "Usuarios":
                novaTela = new TelaUsuariosDoces();
                break;
            default:
                return;
        }
        novaTela.setVisible(true);
        atual.dispose();
    }
}
