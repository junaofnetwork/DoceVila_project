/*
 * ============================================================
 * ARQUIVO: UsuarioDao.java
 * ============================================================
 *
 * DAO DE USUÁRIOS
 *
 * Esta classe conversa com a tabela "usuarios" no banco MySQL.
 * Ela é usada principalmente pela tela de login e pela tela de usuários.
 *
 * Responsabilidades:
 * - autenticar login;
 * - cadastrar usuário;
 * - editar usuário;
 * - excluir usuário;
 * - pesquisar usuários.
 *
 * Regra importante:
 * A tela não deve escrever SQL. A tela chama este DAO.
 */
package dao.usuarios;

// Classe que abre a conexão com o MySQL.
import dao.conexao.ConexaoBancoDao;

// Usado para gerar o hash MD5 da senha.
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// Classes de banco de dados.
import java.sql.*;

// Lista usada para devolver várias linhas para a JTable.
import java.util.ArrayList;

public class UsuarioDao {

    /*
     * ========================================================
     * MÉTODO: converterParaMD5
     * ========================================================
     *
     * Recebe uma senha normal, por exemplo: admin
     * E transforma em um texto criptografado/hash MD5.
     *
     * Por que fazer isso?
     * Para não salvar a senha em texto puro no banco.
     *
     * Observação didática:
     * MD5 é usado aqui por simplicidade de estudo.
     * Em sistema profissional real, o ideal é BCrypt/Argon2.
     */
    public String converterParaMD5(String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(senha.getBytes());
            BigInteger no = new BigInteger(1, messageDigest);
            String hashtext = no.toString(16);

            // Garante que o hash tenha 32 caracteres.
            while (hashtext.length() < 32) {
                hashtext = "0" + hashtext;
            }

            return hashtext;

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /*
     * ========================================================
     * MÉTODO: autenticar
     * ========================================================
     *
     * Este método é chamado pela TelaLoginDoces.
     * Ele confere se login e senha existem no banco.
     *
     * Retorno:
     * - se login e senha estiverem corretos: retorna o nome do usuário;
     * - se estiverem errados: retorna null.
     */
    public String autenticar(String login, String senha) {

        // Consulta usuário ativo com login e senha informados.
        String sql = "SELECT nome_usuario FROM usuarios "
                + "WHERE login_usuario = ? AND senha_usuario = ? AND status_usuario = 'Ativo'";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return null;

            try (PreparedStatement pst = conexao.prepareStatement(sql)) {

                // Primeiro ? recebe o login.
                pst.setString(1, login);

                // Segundo ? recebe a senha convertida para MD5.
                pst.setString(2, converterParaMD5(senha));

                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        // Se achou uma linha, login é válido.
                        return rs.getString("nome_usuario");
                    }
                }
            }

        } catch (SQLException erro) {
            System.err.println("Erro no login: " + erro.getMessage());
        }

        return null;
    }

    /*
     * ========================================================
     * MÉTODO: cadastrarUsuario
     * ========================================================
     *
     * Insere um novo usuário no banco.
     * Por padrão, o usuário entra como Ativo.
     */
    public boolean cadastrarUsuario(String nome, String cpf, String login, String senha, String email,
                                    String endereco, String cep, String cidade, String bairro,
                                    String numeroCasa, String telefone, String perfil) {

        String sql = "INSERT INTO usuarios (nome_usuario, cpf_usuario, login_usuario, senha_usuario, email_usuario, "
                + "endereco_usuario, cep_usuario, cidade_usuario, bairro_usuario, numero_casa_usuario, "
                + "telefone_usuario, perfil_usuario, status_usuario) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Ativo')";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;

            try (PreparedStatement pst = conexao.prepareStatement(sql)) {
                pst.setString(1, nome);
                pst.setString(2, cpf);
                pst.setString(3, login);
                pst.setString(4, converterParaMD5(senha));
                pst.setString(5, email);
                pst.setString(6, endereco);
                pst.setString(7, cep);
                pst.setString(8, cidade);
                pst.setString(9, bairro);
                pst.setString(10, numeroCasa);
                pst.setString(11, telefone);
                pst.setString(12, perfil);

                return pst.executeUpdate() > 0;
            }

        } catch (SQLException erro) {
            System.err.println("Erro ao cadastrar usuário: " + erro.getMessage());
            return false;
        }
    }

    /*
     * ========================================================
     * MÉTODO: editarUsuario sem status
     * ========================================================
     *
     * Versão mais simples para compatibilidade.
     * Se a tela não mandar status, mantém como Ativo.
     */
    public boolean editarUsuario(int idUsuario, String nome, String cpf, String login, String senha,
                                 String email, String endereco, String cep, String cidade, String bairro,
                                 String numeroCasa, String telefone, String perfil) {
        return editarUsuario(idUsuario, nome, cpf, login, senha, email, endereco, cep, cidade,
                bairro, numeroCasa, telefone, perfil, "Ativo");
    }

    /*
     * ========================================================
     * MÉTODO: editarUsuario completo
     * ========================================================
     *
     * Atualiza um usuário existente.
     * Se o campo senha vier vazio, o sistema NÃO altera a senha.
     * Isso evita trocar a senha sem querer durante a edição.
     */
    public boolean editarUsuario(int idUsuario, String nome, String cpf, String login, String senha,
                                 String email, String endereco, String cep, String cidade, String bairro,
                                 String numeroCasa, String telefone, String perfil, String status) {

        boolean atualizarSenha = senha != null && !senha.trim().isEmpty();

        String sql = "UPDATE usuarios SET nome_usuario = ?, cpf_usuario = ?, login_usuario = ?, "
                + (atualizarSenha ? "senha_usuario = ?, " : "")
                + "email_usuario = ?, endereco_usuario = ?, cep_usuario = ?, cidade_usuario = ?, bairro_usuario = ?, "
                + "numero_casa_usuario = ?, telefone_usuario = ?, perfil_usuario = ?, status_usuario = ? WHERE id_usuario = ?";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;

            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {

                /*
                 * Usamos uma variável i para controlar a posição dos ?.
                 * Isso facilita porque a senha pode existir ou não no UPDATE.
                 */
                int i = 1;

                pstm.setString(i++, nome);
                pstm.setString(i++, cpf);
                pstm.setString(i++, login);

                if (atualizarSenha) {
                    pstm.setString(i++, converterParaMD5(senha));
                }

                pstm.setString(i++, email);
                pstm.setString(i++, endereco);
                pstm.setString(i++, cep);
                pstm.setString(i++, cidade);
                pstm.setString(i++, bairro);
                pstm.setString(i++, numeroCasa);
                pstm.setString(i++, telefone);
                pstm.setString(i++, perfil);
                pstm.setString(i++, status);
                pstm.setInt(i, idUsuario);

                return pstm.executeUpdate() > 0;
            }

        } catch (SQLException erro) {
            System.err.println("Erro ao editar usuário: " + erro.getMessage());
            return false;
        }
    }

    /*
     * ========================================================
     * MÉTODO: excluirUsuario
     * ========================================================
     *
     * Apaga um usuário pelo ID.
     * O ideal é tomar cuidado para não excluir o administrador principal.
     */
    public boolean excluirUsuario(int idUsuario) {
        String sql = "DELETE FROM usuarios WHERE id_usuario = ?";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;

            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setInt(1, idUsuario);
                return pstm.executeUpdate() > 0;
            }

        } catch (SQLException erro) {
            System.err.println("Erro ao excluir usuário: " + erro.getMessage());
            return false;
        }
    }

    /*
     * ========================================================
     * MÉTODO: pesquisarUsuario
     * ========================================================
     *
     * Lista usuários na JTable.
     * A pesquisa procura pelo nome, CPF ou login.
     */
    public ArrayList<String[]> pesquisarUsuario(String value) {
        ArrayList<String[]> lista = new ArrayList<>();

        String sql = "SELECT * FROM usuarios "
                + "WHERE nome_usuario LIKE ? OR cpf_usuario LIKE ? OR login_usuario LIKE ? "
                + "ORDER BY nome_usuario ASC";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return lista;

            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                String busca = "%" + (value == null ? "" : value) + "%";
                pstm.setString(1, busca);
                pstm.setString(2, busca);
                pstm.setString(3, busca);

                try (ResultSet rs = pstm.executeQuery()) {
                    while (rs.next()) {
                        lista.add(new String[]{
                                String.valueOf(rs.getInt("id_usuario")),
                                rs.getString("nome_usuario"),
                                rs.getString("cpf_usuario"),
                                rs.getString("login_usuario"),
                                rs.getString("email_usuario"),
                                rs.getString("endereco_usuario"),
                                rs.getString("cep_usuario"),
                                rs.getString("cidade_usuario"),
                                rs.getString("bairro_usuario"),
                                rs.getString("numero_casa_usuario"),
                                rs.getString("telefone_usuario"),
                                rs.getString("perfil_usuario"),
                                rs.getString("status_usuario")
                        });
                    }
                }
            }

        } catch (SQLException erro) {
            System.err.println("Erro ao pesquisar usuário: " + erro.getMessage());
        }

        return lista;
    }
}
