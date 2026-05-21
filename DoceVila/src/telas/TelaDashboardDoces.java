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
 * TELA DASHBOARD: primeira tela depois do login. Mostra uma visão geral do sistema.
 *
 * Esta classe herda JFrame, então ela representa uma janela do sistema.
 * Dentro do construtor são criados os painéis, botões, campos e tabelas.
 * As ações dos botões chamam métodos privados, e esses métodos chamam o DAO.
 */

package telas;

import dao.encomenda.EncomendaDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/*
 * A classe abaixo é a estrutura principal deste arquivo.
 * Em Java, todo código fica dentro de uma classe.
 */
public class TelaDashboardDoces extends JFrame {
    public TelaDashboardDoces() {
        setTitle("Doces da Vila - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        JPanel painelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelSuperior.setBackground(Tema.LARANJA);
        painelSuperior.setPreferredSize(new Dimension(100, 80));
        painelSuperior.add(Tema.criarLogo());
        add(painelSuperior, BorderLayout.NORTH);

        add(Navegacao.criarMenu(this, "Pagina Inicial"), BorderLayout.WEST);

        JPanel conteudoCentral = new JPanel(new BorderLayout());
        conteudoCentral.setBackground(Tema.FUNDO_BRANCO);

        JPanel painelGraficos = new JPanel(new GridLayout(1, 2, 20, 0));
        painelGraficos.setBackground(Tema.FUNDO_BRANCO);
        painelGraficos.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        painelGraficos.add(new PainelGraficoSimulado("Preenchimento do estoque", true));
        painelGraficos.add(new PainelGraficoSimulado("Gráfico de vendas trimestral", false));
        conteudoCentral.add(painelGraficos, BorderLayout.NORTH);

        JPanel painelTabela = new JPanel(new BorderLayout());
        painelTabela.setBackground(Tema.FUNDO_BRANCO);
        painelTabela.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        JLabel lblTituloTabela = new JLabel("Últimas encomendas");
        lblTituloTabela.setFont(new Font("SansSerif", Font.BOLD, 22));
        painelTabela.add(lblTituloTabela, BorderLayout.NORTH);

        String[] colunas = {"Cliente", "Produtos", "Valor", "Data", "Pendência"};
        DefaultTableModel modelo = new DefaultTableModel(null, colunas) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tabela = Tema.criarTabela(modelo);
        carregarUltimasEncomendas(modelo);
        painelTabela.add(new JScrollPane(tabela), BorderLayout.CENTER);

        conteudoCentral.add(painelTabela, BorderLayout.CENTER);
        add(conteudoCentral, BorderLayout.CENTER);
    }

    private void carregarUltimasEncomendas(DefaultTableModel modelo) {
        ArrayList<String[]> dados = new EncomendaDao().pesquisar("");
        int limite = Math.min(5, dados.size());
        for (int i = 0; i < limite; i++) {
            String[] e = dados.get(i);
            modelo.addRow(new Object[]{e[1], e[2], "R$ " + e[4], e[5], e[6]});
        }
        if (limite == 0) {
            modelo.addRow(new Object[]{"Sem dados", "Cadastre encomendas para aparecer aqui", "-", "-", "-"});
        }
    }

    class PainelGraficoSimulado extends JPanel {
        private final String titulo;
        private final boolean circular;
        PainelGraficoSimulado(String titulo, boolean circular) {
            this.titulo = titulo;
            this.circular = circular;
            setBackground(Tema.FUNDO_BRANCO);
            setPreferredSize(new Dimension(300, 250));
            setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(Tema.TEXTO);
            g2.setFont(new Font("SansSerif", Font.BOLD, 18));
            g2.drawString(titulo, 25, 35);
            if (circular) {
                g2.setColor(Tema.LARANJA_CLARO);
                g2.setStroke(new BasicStroke(35));
                g2.drawArc(w / 2 - 70, h / 2 - 60, 140, 140, 0, 270);
                g2.setColor(Tema.LARANJA_ESCURO);
                g2.drawString("75%", w / 2 - 20, h / 2 + 10);
            } else {
                g2.setColor(Tema.LARANJA_CLARO);
                int base = h - 35;
                for (int i = 0; i < 6; i++) {
                    int barH = 40 + (i * 18) % 110;
                    g2.fillRect(45 + i * 55, base - barH, 32, barH);
                }
            }
        }
    }
}
