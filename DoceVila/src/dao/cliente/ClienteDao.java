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
 * DAO DE CLIENTES
 *
 * Esta classe cuida da tabela "clientes".
 * A tela de clientes usa esta classe para cadastrar, editar,
 * excluir e listar clientes no banco MySQL.
 */

package dao.cliente;

import dao.conexao.ConexaoBancoDao;

import java.sql.*;
import java.util.ArrayList;

/*
 * A classe abaixo é a estrutura principal deste arquivo.
 * Em Java, todo código fica dentro de uma classe.
 */
public class ClienteDao {
    public boolean cadastrar(String nome, String cpf, String telefone, String endereco, String email) {
        String sql = "INSERT INTO clientes (nome_cliente, cpf_cliente, telefone_cliente, endereco_cliente, email_cliente) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;
            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setString(1, nome);
                pstm.setString(2, cpf);
                pstm.setString(3, telefone);
                pstm.setString(4, endereco);
                pstm.setString(5, email);
                return pstm.executeUpdate() > 0;
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao cadastrar cliente: " + erro.getMessage());
            return false;
        }
    }

    public boolean editar(int id, String nome, String cpf, String telefone, String endereco, String email) {
        String sql = "UPDATE clientes SET nome_cliente = ?, cpf_cliente = ?, telefone_cliente = ?, endereco_cliente = ?, email_cliente = ? WHERE id_cliente = ?";
        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;
            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setString(1, nome);
                pstm.setString(2, cpf);
                pstm.setString(3, telefone);
                pstm.setString(4, endereco);
                pstm.setString(5, email);
                pstm.setInt(6, id);
                return pstm.executeUpdate() > 0;
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao editar cliente: " + erro.getMessage());
            return false;
        }
    }

    public boolean excluir(int id) {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";
        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;
            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setInt(1, id);
                return pstm.executeUpdate() > 0;
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao excluir cliente: " + erro.getMessage());
            return false;
        }
    }

    public ArrayList<String[]> pesquisar(String busca) {
        ArrayList<String[]> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes WHERE nome_cliente LIKE ? OR cpf_cliente LIKE ? OR telefone_cliente LIKE ? ORDER BY nome_cliente ASC";
        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return lista;
            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                String termo = "%" + (busca == null ? "" : busca) + "%";
                pstm.setString(1, termo);
                pstm.setString(2, termo);
                pstm.setString(3, termo);
                try (ResultSet rs = pstm.executeQuery()) {
                    while (rs.next()) {
                        lista.add(new String[]{
                                String.valueOf(rs.getInt("id_cliente")),
                                rs.getString("nome_cliente"),
                                rs.getString("cpf_cliente"),
                                rs.getString("telefone_cliente"),
                                rs.getString("endereco_cliente"),
                                rs.getString("email_cliente")
                        });
                    }
                }
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao pesquisar cliente: " + erro.getMessage());
        }
        return lista;
    }
}
