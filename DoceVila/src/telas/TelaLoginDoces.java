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
 * TELA DE LOGIN
 *
 * Esta tela recebe o usuário e a senha digitados.
 * Depois chama UsuarioDao.autenticar() para conferir no banco.
 *
 * Fluxo:
 * 1) usuário digita login e senha;
 * 2) Java valida se os campos estão preenchidos;
 * 3) DAO consulta a tabela usuarios;
 * 4) se estiver correto, abre a Dashboard.
 */

package telas;

import dao.usuarios.UsuarioDao;

import javax.swing.*;
import java.awt.*;

/*
 * A classe abaixo é a estrutura principal deste arquivo.
 * Em Java, todo código fica dentro de uma classe.
 */
public class TelaLoginDoces extends JFrame {
    private JTextField txtLogin;
    private JPasswordField txtSenha;

    public TelaLoginDoces() {
        setTitle("Doces da Vila - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel painelPrincipal = new JPanel(new GridBagLayout());
        painelPrincipal.setBackground(Tema.LARANJA);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 50, 10, 50);

        JLabel lblLogo = new JLabel("<html><div style='text-align: center; color: white;'>"
                + "<span style='font-size: 30px; font-family: serif;'>doces da</span><br>"
                + "<span style='font-size: 60px; font-weight: bold;'>VILA</span><br>"
                + "<span style='font-size: 15px; letter-spacing: 5px;'>CONFEITARIA</span>"
                + "</div></html>");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridheight = 5;
        painelPrincipal.add(lblLogo, gbc);

        gbc.gridheight = 1;
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtLogin = new RoundedTextField("", 20);
        txtLogin.setPreferredSize(new Dimension(300, 40));
        txtLogin.setFont(new Font("SansSerif", Font.PLAIN, 18));

        gbc.gridy = 0;
        painelPrincipal.add(new JLabel("<html><b style='color:white'>Login:</b></html>"), gbc);
        gbc.gridy = 1;
        painelPrincipal.add(txtLogin, gbc);

        txtSenha = new RoundedPasswordField("", 20);
        txtSenha.setPreferredSize(new Dimension(300, 40));
        txtSenha.setFont(new Font("SansSerif", Font.PLAIN, 18));

        gbc.gridy = 2;
        painelPrincipal.add(new JLabel("<html><b style='color:white'>Senha:</b></html>"), gbc);
        gbc.gridy = 3;
        painelPrincipal.add(txtSenha, gbc);

        JButton btnEntrar = new RoundedButton("ENTRAR");
        btnEntrar.setPreferredSize(new Dimension(150, 45));
        btnEntrar.setBackground(Tema.LARANJA_ESCURO);
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setFocusPainted(false);
        btnEntrar.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnEntrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEntrar.addActionListener(e -> logar());

        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        painelPrincipal.add(btnEntrar, gbc);

        add(painelPrincipal);
    }

    /*
     * Faz o processo de login.
     * Lê os campos da tela, chama o UsuarioDao e abre a dashboard se der certo.
     */
    private void logar() {
        String login = txtLogin.getText().trim();
        String senha = new String(txtSenha.getPassword());

        if (login.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
            return;
        }

        String nome = new UsuarioDao().autenticar(login, senha);
        if (nome != null) {
            JOptionPane.showMessageDialog(this, "Bem-vindo(a), " + nome + "!");
            new TelaDashboardDoces().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Usuário/Senha incorretos ou conta inativa.");
        }
    }

    class RoundedTextField extends JTextField {
        RoundedTextField(String text, int columns) {
            super(text, columns);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    class RoundedPasswordField extends JPasswordField {
        RoundedPasswordField(String text, int columns) {
            super(text, columns);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    class RoundedButton extends JButton {
        RoundedButton(String text) {
            super(text);
            setOpaque(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            super.paintComponent(g2);
            g2.dispose();
        }
    }
}
