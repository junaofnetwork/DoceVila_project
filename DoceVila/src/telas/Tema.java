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
 * TEMA VISUAL DO SISTEMA
 *
 * Esta classe centraliza a aparência do projeto.
 * A vantagem é simples:
 * se você quiser trocar o laranja ou a fonte, muda aqui e reflete nas telas.
 *
 * Ela evita repetir código visual em toda tela.
 */

package telas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public final class Tema {
    public static final Color LARANJA = new Color(213, 124, 45);
    public static final Color LARANJA_ESCURO = new Color(178, 86, 24);
    public static final Color LARANJA_CLARO = new Color(230, 160, 100);
    public static final Color FUNDO_BRANCO = Color.WHITE;
    public static final Color CINZA_CLARO = new Color(245, 245, 245);
    public static final Color TEXTO = new Color(45, 45, 45);

    private Tema() {}

    /*
     * Cria o texto da logo usado no topo das telas.
     */
    public static JLabel criarLogo() {
        return new JLabel("<html><div style='color: white; padding-left: 15px;'>"
                + "<span style='font-size: 12px;'>doces da</span><br>"
                + "<span style='font-size: 24px; font-weight: bold;'>VILA</span>"
                + "</div></html>");
    }

    public static JButton criarBotaoMenu(String texto, boolean selecionado) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(230, 45));
        btn.setPreferredSize(new Dimension(230, 45));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFont(new Font("SansSerif", Font.BOLD, 17));
        btn.setForeground(Color.WHITE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(selecionado);
        btn.setContentAreaFilled(selecionado);
        btn.setBackground(selecionado ? LARANJA_CLARO : LARANJA);
        return btn;
    }

    /*
     * Cria botões de ação como Adicionar, Editar e Excluir.
     */
    public static JButton criarBotaoAcao(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(LARANJA_ESCURO);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /*
     * Cria o campo de busca usado no topo das telas.
     */
    public static JTextField criarCampoBusca(String texto) {
        JTextField txt = new JTextField(texto, 35);
        txt.setPreferredSize(new Dimension(380, 35));
        txt.setFont(new Font("SansSerif", Font.PLAIN, 15));
        return txt;
    }

    /*
     * Cria uma JTable com estilo padrão do sistema.
     */
    public static JTable criarTabela(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(42);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabela.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        tabela.getTableHeader().setBackground(Color.WHITE);
        tabela.setGridColor(Color.LIGHT_GRAY);
        tabela.setShowGrid(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return tabela;
    }

    public static JPanel criarTopoPadrao(String placeholder, JButton... botoes) {
        JPanel painelSuperior = new JPanel(new BorderLayout());
        painelSuperior.setBackground(LARANJA);
        painelSuperior.setPreferredSize(new Dimension(100, 105));

        JPanel buscaWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 25));
        buscaWrapper.setOpaque(false);
        buscaWrapper.add(criarLogo());
        buscaWrapper.add(criarCampoBusca(placeholder));

        JPanel acoesWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 35));
        acoesWrapper.setOpaque(false);
        for (JButton botao : botoes) {
            acoesWrapper.add(botao);
        }

        painelSuperior.add(buscaWrapper, BorderLayout.WEST);
        painelSuperior.add(acoesWrapper, BorderLayout.EAST);
        return painelSuperior;
    }

    /*
     * Esconde uma coluna visualmente, mas mantém o valor na tabela.
     * Isso é útil para guardar o ID do banco sem mostrar ao usuário.
     */
    public static void esconderColuna(JTable tabela, int coluna) {
        tabela.getColumnModel().getColumn(coluna).setMinWidth(0);
        tabela.getColumnModel().getColumn(coluna).setMaxWidth(0);
        tabela.getColumnModel().getColumn(coluna).setPreferredWidth(0);
    }

    public static String vazioSeNulo(String valor) {
        return valor == null ? "" : valor;
    }
}
