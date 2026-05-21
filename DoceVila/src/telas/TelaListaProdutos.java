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
 * TELA DE PRODUTOS: permite cadastrar, editar, excluir e pesquisar produtos.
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
import java.util.ArrayList;

/*
 * A classe abaixo é a estrutura principal deste arquivo.
 * Em Java, todo código fica dentro de uma classe.
 */
public class TelaListaProdutos extends JFrame {
    private DefaultTableModel modelo;
    private JTable tabela;
    private JTextField txtPesquisa;
    private final ProdutoDao dao = new ProdutoDao();

    /*
     * CONSTRUTOR DA TELA DE PRODUTOS
     * O construtor monta toda a janela: topo, menu, tabela e botões.
     * Ele executa automaticamente quando fazemos new TelaListaProdutos().
     */
    public TelaListaProdutos() {
        setTitle("Doces da Vila - Gestão de Produtos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        JButton btnAdd = Tema.criarBotaoAcao("Adicionar +");
        JButton btnEdit = Tema.criarBotaoAcao("Editar");
        JButton btnDel = Tema.criarBotaoAcao("Excluir");
        btnAdd.addActionListener(e -> acaoCadastrar());
        btnEdit.addActionListener(e -> acaoEditar());
        btnDel.addActionListener(e -> acaoExcluir());

        JPanel topo = criarTopoComBusca(btnAdd, btnEdit, btnDel);
        add(topo, BorderLayout.NORTH);
        add(Navegacao.criarMenu(this, "Produtos"), BorderLayout.WEST);

        JPanel painelCentral = new JPanel(new BorderLayout());
        painelCentral.setBackground(Tema.FUNDO_BRANCO);
        painelCentral.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel("Lista de Produtos");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        painelCentral.add(titulo, BorderLayout.NORTH);

        String[] colunas = {"ID", "Produto", "Preço Venda", "Custo", "Qtd", "Tipo", "Margem", "Capacidade", "Observação", "Perecível"};
        modelo = new DefaultTableModel(null, colunas) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabela = Tema.criarTabela(modelo);
        Tema.esconderColuna(tabela, 0);
        Tema.esconderColuna(tabela, 7);
        Tema.esconderColuna(tabela, 8);
        Tema.esconderColuna(tabela, 9);
        painelCentral.add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(painelCentral, BorderLayout.CENTER);

        atualizarTabela("");
    }

    /*
     * Cria a parte de cima da tela com logo, campo de pesquisa e botões.
     * O parâmetro JButton... permite receber vários botões de uma vez.
     */
    private JPanel criarTopoComBusca(JButton... botoes) {
        JPanel painelSuperior = new JPanel(new BorderLayout());
        painelSuperior.setBackground(Tema.LARANJA);
        painelSuperior.setPreferredSize(new Dimension(100, 100));

        JPanel buscaWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 20));
        buscaWrapper.setOpaque(false);
        buscaWrapper.add(Tema.criarLogo());
        txtPesquisa = Tema.criarCampoBusca("Pesquisar produto...");
        txtPesquisa.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                atualizarTabela(limparPlaceholder(txtPesquisa.getText(), "Pesquisar produto..."));
            }
        });
        buscaWrapper.add(txtPesquisa);

        JPanel acoesWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 35));
        acoesWrapper.setOpaque(false);
        for (JButton botao : botoes) acoesWrapper.add(botao);

        painelSuperior.add(buscaWrapper, BorderLayout.WEST);
        painelSuperior.add(acoesWrapper, BorderLayout.EAST);
        return painelSuperior;
    }

    /*
     * Evita pesquisar o texto de exemplo do campo.
     * Se o campo estiver com o placeholder, retorna vazio.
     */
    private String limparPlaceholder(String valor, String placeholder) {
        return placeholder.equals(valor) ? "" : valor;
    }

    /*
     * Atualiza a JTable com dados vindos do banco.
     * Primeiro limpa a tabela, depois pergunta ao DAO quais registros existem.
     */
    private void atualizarTabela(String filtro) {
        modelo.setNumRows(0);
        ArrayList<String[]> lista = dao.listarProdutos(filtro);
        for (String[] p : lista) modelo.addRow(p);
    }

    /*
     * Executa quando o usuário clica em ADICIONAR.
     * Abre um formulário, lê os campos e chama o DAO para salvar no banco.
     */
    private void acaoCadastrar() {
        JPanel form = criarFormularioProduto(null);
        int opcao = JOptionPane.showConfirmDialog(this, form, "Adicionar produto", JOptionPane.OK_CANCEL_OPTION);
        if (opcao != JOptionPane.OK_OPTION) return;
        try {
            JTextField nome = (JTextField) form.getComponent(1);
            JTextField preco = (JTextField) form.getComponent(3);
            JTextField custo = (JTextField) form.getComponent(5);
            JTextField qtd = (JTextField) form.getComponent(7);
            JTextField tipo = (JTextField) form.getComponent(9);
            JTextField capacidade = (JTextField) form.getComponent(11);
            JTextField obs = (JTextField) form.getComponent(13);
            JComboBox<?> perecivel = (JComboBox<?>) form.getComponent(15);

            boolean sucesso = dao.cadastrarProduto(
                    nome.getText().trim(),
                    Double.parseDouble(preco.getText().replace(",", ".")),
                    Double.parseDouble(custo.getText().replace(",", ".")),
                    Integer.parseInt(qtd.getText()),
                    tipo.getText().trim(),
                    Integer.parseInt(capacidade.getText()),
                    obs.getText().trim(),
                    perecivel.getSelectedItem().toString().equals("Sim")
            );
            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Produto cadastrado com sucesso!");
                atualizarTabela("");
            } else JOptionPane.showMessageDialog(this, "Erro ao cadastrar produto.");
        } catch (Exception erro) {
            JOptionPane.showMessageDialog(this, "Confira os valores digitados.");
        }
    }

    /*
     * Executa quando o usuário clica em EDITAR.
     * Pega a linha selecionada da tabela e manda o DAO atualizar no banco.
     */
    private void acaoEditar() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um produto!");
            return;
        }
        int id = Integer.parseInt(modelo.getValueAt(linha, 0).toString());
        String[] dados = new String[10];
        for (int i = 0; i < dados.length; i++) dados[i] = String.valueOf(modelo.getValueAt(linha, i));
        JPanel form = criarFormularioProduto(dados);
        int opcao = JOptionPane.showConfirmDialog(this, form, "Editar produto", JOptionPane.OK_CANCEL_OPTION);
        if (opcao != JOptionPane.OK_OPTION) return;
        try {
            JTextField nome = (JTextField) form.getComponent(1);
            JTextField preco = (JTextField) form.getComponent(3);
            JTextField custo = (JTextField) form.getComponent(5);
            JTextField qtd = (JTextField) form.getComponent(7);
            JTextField tipo = (JTextField) form.getComponent(9);
            JTextField capacidade = (JTextField) form.getComponent(11);
            JTextField obs = (JTextField) form.getComponent(13);
            JComboBox<?> perecivel = (JComboBox<?>) form.getComponent(15);

            boolean sucesso = dao.editarProduto(
                    id,
                    nome.getText().trim(),
                    Double.parseDouble(preco.getText().replace(",", ".")),
                    Double.parseDouble(custo.getText().replace(",", ".")),
                    Integer.parseInt(qtd.getText()),
                    tipo.getText().trim(),
                    Integer.parseInt(capacidade.getText()),
                    obs.getText().trim(),
                    perecivel.getSelectedItem().toString().equals("Sim")
            );
            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Produto editado!");
                atualizarTabela("");
            } else JOptionPane.showMessageDialog(this, "Erro ao editar produto.");
        } catch (Exception erro) {
            JOptionPane.showMessageDialog(this, "Confira os valores digitados.");
        }
    }

    /*
     * Monta o formulário de produto.
     * Se dados == null, é cadastro novo.
     * Se dados != null, é edição de um produto existente.
     */
    private JPanel criarFormularioProduto(String[] dados) {
        JPanel form = new JPanel(new GridLayout(8, 2, 8, 8));
        form.add(new JLabel("Nome:"));
        form.add(new JTextField(dados == null ? "" : dados[1]));
        form.add(new JLabel("Preço de venda:"));
        form.add(new JTextField(dados == null ? "0.00" : dados[2].replace(",", ".")));
        form.add(new JLabel("Custo estimado:"));
        form.add(new JTextField(dados == null ? "0.00" : dados[3].replace(",", ".")));
        form.add(new JLabel("Quantidade:"));
        form.add(new JTextField(dados == null ? "0" : dados[4]));
        form.add(new JLabel("Tipo:"));
        form.add(new JTextField(dados == null ? "Individual" : dados[5]));
        form.add(new JLabel("Capacidade máxima:"));
        form.add(new JTextField(dados == null ? "100" : dados[7]));
        form.add(new JLabel("Observação:"));
        form.add(new JTextField(dados == null ? "" : Tema.vazioSeNulo(dados[8])));
        form.add(new JLabel("Perecível:"));
        JComboBox<String> combo = new JComboBox<>(new String[]{"Não", "Sim"});
        if (dados != null && Boolean.parseBoolean(dados[9])) combo.setSelectedItem("Sim");
        form.add(combo);
        return form;
    }

    /*
     * Executa quando o usuário clica em EXCLUIR.
     * Pega o ID escondido na tabela e manda o DAO apagar no banco.
     */
    private void acaoExcluir() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um produto!");
            return;
        }
        int id = Integer.parseInt(modelo.getValueAt(linha, 0).toString());
        int opcao = JOptionPane.showConfirmDialog(this, "Excluir este produto?", "Confirmação", JOptionPane.YES_NO_OPTION);
        if (opcao == JOptionPane.YES_OPTION && dao.excluirProduto(id)) {
            atualizarTabela("");
            JOptionPane.showMessageDialog(this, "Produto excluído!");
        }
    }
}
