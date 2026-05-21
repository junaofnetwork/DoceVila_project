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
 * TELA DE USUÁRIOS: permite gerenciar contas do sistema.
 *
 * Esta classe herda JFrame, então ela representa uma janela do sistema.
 * Dentro do construtor são criados os painéis, botões, campos e tabelas.
 * As ações dos botões chamam métodos privados, e esses métodos chamam o DAO.
 */

package telas;

import dao.usuarios.UsuarioDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/*
 * A classe abaixo é a estrutura principal deste arquivo.
 * Em Java, todo código fica dentro de uma classe.
 */
public class TelaUsuariosDoces extends JFrame {
    private final UsuarioDao dao = new UsuarioDao();
    private DefaultTableModel modelo;
    private JTable tabela;
    private JTextField txtPesquisa;

    public TelaUsuariosDoces() {
        setTitle("Doces da Vila - Gestão de Usuários");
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
        add(Navegacao.criarMenu(this, "Usuarios"), BorderLayout.WEST);

        JPanel painelCentral = new JPanel(new BorderLayout());
        painelCentral.setBackground(Tema.FUNDO_BRANCO);
        painelCentral.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        JLabel lblTitulo = new JLabel("Configurações de Usuários");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        painelCentral.add(lblTitulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(null, new String[]{"ID", "Nome Completo", "CPF", "Login", "Email", "Endereço", "CEP", "Cidade", "Bairro", "Número", "Telefone", "Nível de Acesso", "Status"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabela = Tema.criarTabela(modelo);
        Tema.esconderColuna(tabela, 0);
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
        txtPesquisa = Tema.criarCampoBusca("Buscar usuário...");
        txtPesquisa.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { atualizarTabela("Buscar usuário...".equals(txtPesquisa.getText()) ? "" : txtPesquisa.getText()); }
        });
        buscaWrapper.add(txtPesquisa);
        JButton filtro = Tema.criarBotaoAcao("Filtro");
        filtro.addActionListener(e -> atualizarTabela("Buscar usuário...".equals(txtPesquisa.getText()) ? "" : txtPesquisa.getText()));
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
        for (String[] linha : dao.pesquisarUsuario(busca)) modelo.addRow(linha);
    }

    private JPanel criarFormulario(String[] dados, boolean novo) {
        JPanel form = new JPanel(new GridLayout(13, 2, 8, 8));
        form.add(new JLabel("Nome Completo:")); form.add(new JTextField(dados == null ? "" : dados[1]));
        form.add(new JLabel("CPF:")); form.add(new JTextField(dados == null ? "" : dados[2]));
        form.add(new JLabel("Login:")); form.add(new JTextField(dados == null ? "" : dados[3]));
        form.add(new JLabel(novo ? "Senha:" : "Nova senha (vazio mantém):")); form.add(new JPasswordField());
        form.add(new JLabel("Email:")); form.add(new JTextField(dados == null ? "" : dados[4]));
        form.add(new JLabel("Endereço:")); form.add(new JTextField(dados == null ? "" : dados[5]));
        form.add(new JLabel("CEP:")); form.add(new JTextField(dados == null ? "" : dados[6]));
        form.add(new JLabel("Cidade:")); form.add(new JTextField(dados == null ? "" : dados[7]));
        form.add(new JLabel("Bairro:")); form.add(new JTextField(dados == null ? "" : dados[8]));
        form.add(new JLabel("Número casa:")); form.add(new JTextField(dados == null ? "" : dados[9]));
        form.add(new JLabel("Telefone:")); form.add(new JTextField(dados == null ? "" : dados[10]));
        form.add(new JLabel("Perfil:"));
        JComboBox<String> perfil = new JComboBox<>(new String[]{"Administrador", "Operador"});
        if (dados != null) perfil.setSelectedItem(dados[11]);
        form.add(perfil);
        form.add(new JLabel("Status:"));
        JComboBox<String> status = new JComboBox<>(new String[]{"Ativo", "Inativo"});
        if (dados != null) status.setSelectedItem(dados[12]);
        form.add(status);
        return form;
    }

    /*
     * Executa quando o usuário clica em ADICIONAR.
     * Abre um formulário, lê os campos e chama o DAO para salvar no banco.
     */
    private void acaoCadastrar() {
        JPanel form = criarFormulario(null, true);
        int opcao = JOptionPane.showConfirmDialog(this, form, "Adicionar usuário", JOptionPane.OK_CANCEL_OPTION);
        if (opcao != JOptionPane.OK_OPTION) return;
        JTextField nome = (JTextField) form.getComponent(1);
        JTextField cpf = (JTextField) form.getComponent(3);
        JTextField login = (JTextField) form.getComponent(5);
        JPasswordField senha = (JPasswordField) form.getComponent(7);
        JTextField email = (JTextField) form.getComponent(9);
        JTextField endereco = (JTextField) form.getComponent(11);
        JTextField cep = (JTextField) form.getComponent(13);
        JTextField cidade = (JTextField) form.getComponent(15);
        JTextField bairro = (JTextField) form.getComponent(17);
        JTextField numero = (JTextField) form.getComponent(19);
        JTextField telefone = (JTextField) form.getComponent(21);
        JComboBox<?> perfil = (JComboBox<?>) form.getComponent(23);
        if (dao.cadastrarUsuario(nome.getText(), cpf.getText(), login.getText(), new String(senha.getPassword()), email.getText(), endereco.getText(), cep.getText(), cidade.getText(), bairro.getText(), numero.getText(), telefone.getText(), perfil.getSelectedItem().toString())) {
            atualizarTabela("");
            JOptionPane.showMessageDialog(this, "Usuário cadastrado!");
        }
    }

    /*
     * Executa quando o usuário clica em EDITAR.
     * Pega a linha selecionada da tabela e manda o DAO atualizar no banco.
     */
    private void acaoEditar() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) { JOptionPane.showMessageDialog(this, "Selecione um usuário!"); return; }
        String[] dados = new String[13];
        for (int i = 0; i < dados.length; i++) dados[i] = String.valueOf(modelo.getValueAt(linha, i));
        JPanel form = criarFormulario(dados, false);
        int opcao = JOptionPane.showConfirmDialog(this, form, "Editar usuário", JOptionPane.OK_CANCEL_OPTION);
        if (opcao != JOptionPane.OK_OPTION) return;
        JTextField nome = (JTextField) form.getComponent(1);
        JTextField cpf = (JTextField) form.getComponent(3);
        JTextField login = (JTextField) form.getComponent(5);
        JPasswordField senha = (JPasswordField) form.getComponent(7);
        JTextField email = (JTextField) form.getComponent(9);
        JTextField endereco = (JTextField) form.getComponent(11);
        JTextField cep = (JTextField) form.getComponent(13);
        JTextField cidade = (JTextField) form.getComponent(15);
        JTextField bairro = (JTextField) form.getComponent(17);
        JTextField numero = (JTextField) form.getComponent(19);
        JTextField telefone = (JTextField) form.getComponent(21);
        JComboBox<?> perfil = (JComboBox<?>) form.getComponent(23);
        JComboBox<?> status = (JComboBox<?>) form.getComponent(25);
        if (dao.editarUsuario(Integer.parseInt(dados[0]), nome.getText(), cpf.getText(), login.getText(), new String(senha.getPassword()), email.getText(), endereco.getText(), cep.getText(), cidade.getText(), bairro.getText(), numero.getText(), telefone.getText(), perfil.getSelectedItem().toString(), status.getSelectedItem().toString())) {
            atualizarTabela("");
            JOptionPane.showMessageDialog(this, "Usuário editado!");
        }
    }

    /*
     * Executa quando o usuário clica em EXCLUIR.
     * Pega o ID escondido na tabela e manda o DAO apagar no banco.
     */
    private void acaoExcluir() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) { JOptionPane.showMessageDialog(this, "Selecione um usuário!"); return; }
        int id = Integer.parseInt(modelo.getValueAt(linha, 0).toString());
        int opcao = JOptionPane.showConfirmDialog(this, "Deletar este usuário?", "Confirmação", JOptionPane.YES_NO_OPTION);
        if (opcao == JOptionPane.YES_OPTION && dao.excluirUsuario(id)) {
            atualizarTabela("");
            JOptionPane.showMessageDialog(this, "Usuário deletado!");
        }
    }
}
