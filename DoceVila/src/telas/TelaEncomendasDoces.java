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
 * TELA DE ENCOMENDAS: permite gerenciar pedidos e entregas.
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
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/*
 * A classe abaixo é a estrutura principal deste arquivo.
 * Em Java, todo código fica dentro de uma classe.
 */
public class TelaEncomendasDoces extends JFrame {
    private final EncomendaDao dao = new EncomendaDao();
    private DefaultTableModel modelo;
    private JTable tabela;
    private JTextField txtPesquisa;

    public TelaEncomendasDoces() {
        setTitle("Doces da Vila - Gestão de Encomendas");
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
        add(Navegacao.criarMenu(this, "Encomendas"), BorderLayout.WEST);

        JPanel painelCentral = new JPanel(new BorderLayout());
        painelCentral.setBackground(Tema.FUNDO_BRANCO);
        painelCentral.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        JLabel titulo = new JLabel("Encomendas");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        painelCentral.add(titulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(null, new String[]{"ID", "Cliente", "Produtos", "Endereço", "Preço", "Data", "Pendência"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabela = Tema.criarTabela(modelo);
        Tema.esconderColuna(tabela, 0);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(260);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(250);
        painelCentral.add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(painelCentral, BorderLayout.CENTER);
        atualizarTabela("");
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
            @Override public void keyReleased(KeyEvent e) { atualizarTabela("Pesquisar...".equals(txtPesquisa.getText()) ? "" : txtPesquisa.getText()); }
        });
        buscaWrapper.add(txtPesquisa);
        JButton filtro = Tema.criarBotaoAcao("Filtro");
        filtro.addActionListener(e -> atualizarTabela("Pesquisar...".equals(txtPesquisa.getText()) ? "" : txtPesquisa.getText()));
        buscaWrapper.add(filtro);
        JPanel acoesWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 40));
        acoesWrapper.setOpaque(false);
        for (JButton botao : botoes) acoesWrapper.add(botao);
        painelSuperior.add(buscaWrapper, BorderLayout.WEST);
        painelSuperior.add(acoesWrapper, BorderLayout.EAST);
        return painelSuperior;
    }

    /*
     * Atualiza a JTable com dados vindos do banco.
     * Primeiro limpa a tabela, depois pergunta ao DAO quais registros existem.
     */
    private void atualizarTabela(String busca) {
        modelo.setNumRows(0);
        for (String[] linha : dao.pesquisar(busca)) modelo.addRow(linha);
    }

    private JPanel criarFormulario(String[] dados) {
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.add(new JLabel("Cliente:")); form.add(new JTextField(dados == null ? "" : dados[1]));
        form.add(new JLabel("Produtos:")); form.add(new JTextField(dados == null ? "" : dados[2]));
        form.add(new JLabel("Endereço:")); form.add(new JTextField(dados == null ? "" : dados[3]));
        form.add(new JLabel("Preço:")); form.add(new JTextField(dados == null ? "0.00" : dados[4].replace(",", ".")));
        form.add(new JLabel("Data entrega (AAAA-MM-DD):")); form.add(new JTextField(dados == null ? "2026-05-20" : dados[5]));
        form.add(new JLabel("Pendência:")); form.add(new JTextField(dados == null ? "Pendente" : dados[6]));
        return form;
    }

    /*
     * Executa quando o usuário clica em ADICIONAR.
     * Abre um formulário, lê os campos e chama o DAO para salvar no banco.
     */
    private void acaoCadastrar() {
        JPanel form = criarFormulario(null);
        int opcao = JOptionPane.showConfirmDialog(this, form, "Adicionar encomenda", JOptionPane.OK_CANCEL_OPTION);
        if (opcao != JOptionPane.OK_OPTION) return;
        try {
            JTextField cliente = (JTextField) form.getComponent(1);
            JTextField produtos = (JTextField) form.getComponent(3);
            JTextField endereco = (JTextField) form.getComponent(5);
            JTextField preco = (JTextField) form.getComponent(7);
            JTextField data = (JTextField) form.getComponent(9);
            JTextField pendencia = (JTextField) form.getComponent(11);
            if (dao.cadastrar(cliente.getText(), produtos.getText(), endereco.getText(), Double.parseDouble(preco.getText().replace(",", ".")), data.getText(), pendencia.getText())) {
                atualizarTabela("");
                JOptionPane.showMessageDialog(this, "Encomenda cadastrada!");
            }
        } catch (Exception erro) { JOptionPane.showMessageDialog(this, "Confira os valores digitados."); }
    }

    /*
     * Executa quando o usuário clica em EDITAR.
     * Pega a linha selecionada da tabela e manda o DAO atualizar no banco.
     */
    private void acaoEditar() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) { JOptionPane.showMessageDialog(this, "Selecione uma encomenda!"); return; }
        String[] dados = new String[7];
        for (int i = 0; i < dados.length; i++) dados[i] = String.valueOf(modelo.getValueAt(linha, i));
        JPanel form = criarFormulario(dados);
        int opcao = JOptionPane.showConfirmDialog(this, form, "Editar encomenda", JOptionPane.OK_CANCEL_OPTION);
        if (opcao != JOptionPane.OK_OPTION) return;
        try {
            JTextField cliente = (JTextField) form.getComponent(1);
            JTextField produtos = (JTextField) form.getComponent(3);
            JTextField endereco = (JTextField) form.getComponent(5);
            JTextField preco = (JTextField) form.getComponent(7);
            JTextField data = (JTextField) form.getComponent(9);
            JTextField pendencia = (JTextField) form.getComponent(11);
            if (dao.editar(Integer.parseInt(dados[0]), cliente.getText(), produtos.getText(), endereco.getText(), Double.parseDouble(preco.getText().replace(",", ".")), data.getText(), pendencia.getText())) {
                atualizarTabela("");
                JOptionPane.showMessageDialog(this, "Encomenda editada!");
            }
        } catch (Exception erro) { JOptionPane.showMessageDialog(this, "Confira os valores digitados."); }
    }

    /*
     * Executa quando o usuário clica em EXCLUIR.
     * Pega o ID escondido na tabela e manda o DAO apagar no banco.
     */
    private void acaoExcluir() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) { JOptionPane.showMessageDialog(this, "Selecione uma encomenda!"); return; }
        int id = Integer.parseInt(modelo.getValueAt(linha, 0).toString());
        int opcao = JOptionPane.showConfirmDialog(this, "Deletar esta encomenda?", "Confirmação", JOptionPane.YES_NO_OPTION);
        if (opcao == JOptionPane.YES_OPTION && dao.excluir(id)) {
            atualizarTabela("");
            JOptionPane.showMessageDialog(this, "Encomenda deletada!");
        }
    }
}
