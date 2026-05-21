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
 * TELA DE ESTOQUE: mostra produtos perecíveis e não perecíveis separados.
 *
 * Esta classe herda JFrame, então ela representa uma janela do sistema.
 * Dentro do construtor são criados os painéis, botões, campos e tabelas.
 * As ações dos botões chamam métodos privados, e esses métodos chamam o DAO.
 */

package telas;

import dao.produto.ProdutoDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/*
 * A classe abaixo é a estrutura principal deste arquivo.
 * Em Java, todo código fica dentro de uma classe.
 */
public class TelaEstoque extends JFrame {
    private final ProdutoDao dao = new ProdutoDao();
    private DefaultTableModel modeloPereciveis;
    private DefaultTableModel modeloNaoPereciveis;
    private JTable tabelaPereciveis;
    private JTable tabelaNaoPereciveis;
    private JTextField txtPesquisa;

    public TelaEstoque() {
        setTitle("Doces da Vila - Gestão de Estoque");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        JButton btnAdd = Tema.criarBotaoAcao("Adicionar");
        JButton btnEdit = Tema.criarBotaoAcao("Editar");
        JButton btnDel = Tema.criarBotaoAcao("Deletar");
        btnAdd.addActionListener(e -> acaoCadastrar());
        btnEdit.addActionListener(e -> acaoEditar());
        btnDel.addActionListener(e -> acaoExcluir());

        add(criarTopo(btnAdd, btnEdit, btnDel), BorderLayout.NORTH);
        add(Navegacao.criarMenu(this, "Estoque"), BorderLayout.WEST);

        JPanel painelCentral = new JPanel();
        painelCentral.setLayout(new BoxLayout(painelCentral, BoxLayout.Y_AXIS));
        painelCentral.setBackground(Tema.FUNDO_BRANCO);
        painelCentral.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        painelCentral.add(criarTitulo("Lista de Produtos Perecíveis"));
        modeloPereciveis = criarModelo();
        tabelaPereciveis = Tema.criarTabela(modeloPereciveis);
        Tema.esconderColuna(tabelaPereciveis, 0);
        painelCentral.add(new JScrollPane(tabelaPereciveis));

        painelCentral.add(Box.createRigidArea(new Dimension(0, 25)));
        painelCentral.add(criarTitulo("Lista de Produtos Não Perecíveis"));
        modeloNaoPereciveis = criarModelo();
        tabelaNaoPereciveis = Tema.criarTabela(modeloNaoPereciveis);
        Tema.esconderColuna(tabelaNaoPereciveis, 0);
        painelCentral.add(new JScrollPane(tabelaNaoPereciveis));

        add(painelCentral, BorderLayout.CENTER);
        atualizarTabelas("");
    }

    private JPanel criarTopo(JButton... botoes) {
        JPanel painelSuperior = new JPanel(new BorderLayout());
        painelSuperior.setBackground(Tema.LARANJA);
        painelSuperior.setPreferredSize(new Dimension(100, 110));

        JPanel buscaWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 20));
        buscaWrapper.setOpaque(false);
        buscaWrapper.add(Tema.criarLogo());
        txtPesquisa = Tema.criarCampoBusca("Pesquisar...");
        txtPesquisa.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                String busca = "Pesquisar...".equals(txtPesquisa.getText()) ? "" : txtPesquisa.getText();
                atualizarTabelas(busca);
            }
        });
        buscaWrapper.add(txtPesquisa);
        JButton filtro = Tema.criarBotaoAcao("Filtro");
        filtro.addActionListener(e -> atualizarTabelas("Pesquisar...".equals(txtPesquisa.getText()) ? "" : txtPesquisa.getText()));
        buscaWrapper.add(filtro);

        JPanel acoesWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 40));
        acoesWrapper.setOpaque(false);
        for (JButton botao : botoes) acoesWrapper.add(botao);

        painelSuperior.add(buscaWrapper, BorderLayout.WEST);
        painelSuperior.add(acoesWrapper, BorderLayout.EAST);
        return painelSuperior;
    }

    private JLabel criarTitulo(String texto) {
        JLabel titulo = new JLabel(texto);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        return titulo;
    }

    private DefaultTableModel criarModelo() {
        return new DefaultTableModel(null, new String[]{"ID", "Produto", "Preço Médio", "Qtd em estoque", "Capacidade Máxima", "Observação"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    /*
     * Atualiza a JTable com dados vindos do banco.
     * Primeiro limpa a tabela, depois pergunta ao DAO quais registros existem.
     */
    private void atualizarTabelas(String busca) {
        modeloPereciveis.setNumRows(0);
        modeloNaoPereciveis.setNumRows(0);
        for (String[] linha : dao.listarEstoque(busca, true)) modeloPereciveis.addRow(linha);
        for (String[] linha : dao.listarEstoque(busca, false)) modeloNaoPereciveis.addRow(linha);
    }

    private JTable tabelaSelecionada() {
        if (tabelaPereciveis.getSelectedRow() != -1) return tabelaPereciveis;
        if (tabelaNaoPereciveis.getSelectedRow() != -1) return tabelaNaoPereciveis;
        return null;
    }

    private DefaultTableModel modeloSelecionado() {
        if (tabelaPereciveis.getSelectedRow() != -1) return modeloPereciveis;
        if (tabelaNaoPereciveis.getSelectedRow() != -1) return modeloNaoPereciveis;
        return null;
    }

    /*
     * Executa quando o usuário clica em ADICIONAR.
     * Abre um formulário, lê os campos e chama o DAO para salvar no banco.
     */
    private void acaoCadastrar() {
        JPanel form = criarFormulario(null, false);
        int opcao = JOptionPane.showConfirmDialog(this, form, "Adicionar produto no estoque", JOptionPane.OK_CANCEL_OPTION);
        if (opcao != JOptionPane.OK_OPTION) return;
        try {
            JTextField nome = (JTextField) form.getComponent(1);
            JTextField custo = (JTextField) form.getComponent(3);
            JTextField qtd = (JTextField) form.getComponent(5);
            JTextField capacidade = (JTextField) form.getComponent(7);
            JTextField obs = (JTextField) form.getComponent(9);
            JComboBox<?> perecivel = (JComboBox<?>) form.getComponent(11);
            boolean sucesso = dao.cadastrarProduto(nome.getText().trim(),
                    Double.parseDouble(custo.getText().replace(",", ".")),
                    Double.parseDouble(custo.getText().replace(",", ".")),
                    Integer.parseInt(qtd.getText()),
                    "Estoque",
                    Integer.parseInt(capacidade.getText()),
                    obs.getText().trim(),
                    perecivel.getSelectedItem().toString().equals("Sim"));
            if (sucesso) {
                atualizarTabelas("");
                JOptionPane.showMessageDialog(this, "Item cadastrado!");
            }
        } catch (Exception erro) {
            JOptionPane.showMessageDialog(this, "Confira os valores digitados.");
        }
    }

    /*
     * Executa quando o usuário clica em EDITAR.
     * Pega a linha selecionada da tabela e manda o DAO atualizar no banco.
     */
    private void acaoEditar() {
        JTable tabelaAtual = tabelaSelecionada();
        DefaultTableModel modeloAtual = modeloSelecionado();
        if (tabelaAtual == null || modeloAtual == null) {
            JOptionPane.showMessageDialog(this, "Selecione um item do estoque!");
            return;
        }
        int linha = tabelaAtual.getSelectedRow();
        String[] dados = new String[6];
        for (int i = 0; i < dados.length; i++) dados[i] = String.valueOf(modeloAtual.getValueAt(linha, i));
        boolean eraPerecivel = tabelaAtual == tabelaPereciveis;
        JPanel form = criarFormulario(dados, eraPerecivel);
        int opcao = JOptionPane.showConfirmDialog(this, form, "Editar estoque", JOptionPane.OK_CANCEL_OPTION);
        if (opcao != JOptionPane.OK_OPTION) return;
        try {
            int id = Integer.parseInt(dados[0]);
            JTextField nome = (JTextField) form.getComponent(1);
            JTextField custo = (JTextField) form.getComponent(3);
            JTextField qtd = (JTextField) form.getComponent(5);
            JTextField capacidade = (JTextField) form.getComponent(7);
            JTextField obs = (JTextField) form.getComponent(9);
            JComboBox<?> perecivel = (JComboBox<?>) form.getComponent(11);
            boolean sucesso = dao.editarProduto(id, nome.getText().trim(),
                    Double.parseDouble(custo.getText().replace(",", ".")),
                    Double.parseDouble(custo.getText().replace(",", ".")),
                    Integer.parseInt(qtd.getText()),
                    "Estoque",
                    Integer.parseInt(capacidade.getText()),
                    obs.getText().trim(),
                    perecivel.getSelectedItem().toString().equals("Sim"));
            if (sucesso) {
                atualizarTabelas("");
                JOptionPane.showMessageDialog(this, "Item editado!");
            }
        } catch (Exception erro) {
            JOptionPane.showMessageDialog(this, "Confira os valores digitados.");
        }
    }

    private JPanel criarFormulario(String[] dados, boolean perecivelAtual) {
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.add(new JLabel("Produto:"));
        form.add(new JTextField(dados == null ? "" : dados[1]));
        form.add(new JLabel("Preço médio / custo:"));
        form.add(new JTextField(dados == null ? "0.00" : dados[2].replace(",", ".")));
        form.add(new JLabel("Quantidade:"));
        form.add(new JTextField(dados == null ? "0" : dados[3]));
        form.add(new JLabel("Capacidade máxima:"));
        form.add(new JTextField(dados == null ? "100" : dados[4]));
        form.add(new JLabel("Observação:"));
        form.add(new JTextField(dados == null ? "" : Tema.vazioSeNulo(dados[5])));
        form.add(new JLabel("Perecível:"));
        JComboBox<String> combo = new JComboBox<>(new String[]{"Não", "Sim"});
        combo.setSelectedItem(perecivelAtual ? "Sim" : "Não");
        form.add(combo);
        return form;
    }

    /*
     * Executa quando o usuário clica em EXCLUIR.
     * Pega o ID escondido na tabela e manda o DAO apagar no banco.
     */
    private void acaoExcluir() {
        JTable tabelaAtual = tabelaSelecionada();
        DefaultTableModel modeloAtual = modeloSelecionado();
        if (tabelaAtual == null || modeloAtual == null) {
            JOptionPane.showMessageDialog(this, "Selecione um item do estoque!");
            return;
        }
        int linha = tabelaAtual.getSelectedRow();
        int id = Integer.parseInt(modeloAtual.getValueAt(linha, 0).toString());
        int opcao = JOptionPane.showConfirmDialog(this, "Deletar este item?", "Confirmação", JOptionPane.YES_NO_OPTION);
        if (opcao == JOptionPane.YES_OPTION && dao.excluirProduto(id)) {
            atualizarTabelas("");
            JOptionPane.showMessageDialog(this, "Item deletado!");
        }
    }
}
