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
 * DAO DE ENCOMENDAS
 *
 * Esta classe cuida da tabela "encomendas".
 * Ela permite salvar pedidos/encomendas e consultar o que já foi cadastrado.
 */

package dao.encomenda;

import dao.conexao.ConexaoBancoDao;

import java.sql.*;
import java.util.ArrayList;

/*
 * A classe abaixo é a estrutura principal deste arquivo.
 * Em Java, todo código fica dentro de uma classe.
 */
public class EncomendaDao {
    public boolean cadastrar(String cliente, String produtos, String endereco, double preco, String dataEntrega, String pendencia) {
        String sql = "INSERT INTO encomendas (cliente, produtos, endereco, preco, data_entrega, pendencia) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;
            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setString(1, cliente);
                pstm.setString(2, produtos);
                pstm.setString(3, endereco);
                pstm.setDouble(4, preco);
                pstm.setString(5, dataEntrega);
                pstm.setString(6, pendencia);
                return pstm.executeUpdate() > 0;
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao cadastrar encomenda: " + erro.getMessage());
            return false;
        }
    }

    public boolean editar(int id, String cliente, String produtos, String endereco, double preco, String dataEntrega, String pendencia) {
        String sql = "UPDATE encomendas SET cliente = ?, produtos = ?, endereco = ?, preco = ?, data_entrega = ?, pendencia = ? WHERE id_encomenda = ?";
        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;
            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setString(1, cliente);
                pstm.setString(2, produtos);
                pstm.setString(3, endereco);
                pstm.setDouble(4, preco);
                pstm.setString(5, dataEntrega);
                pstm.setString(6, pendencia);
                pstm.setInt(7, id);
                return pstm.executeUpdate() > 0;
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao editar encomenda: " + erro.getMessage());
            return false;
        }
    }

    public boolean excluir(int id) {
        String sql = "DELETE FROM encomendas WHERE id_encomenda = ?";
        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;
            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setInt(1, id);
                return pstm.executeUpdate() > 0;
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao excluir encomenda: " + erro.getMessage());
            return false;
        }
    }

    public ArrayList<String[]> pesquisar(String busca) {
        ArrayList<String[]> lista = new ArrayList<>();
        String sql = "SELECT * FROM encomendas WHERE cliente LIKE ? OR produtos LIKE ? OR pendencia LIKE ? ORDER BY data_entrega DESC, id_encomenda DESC";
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
                                String.valueOf(rs.getInt("id_encomenda")),
                                rs.getString("cliente"),
                                rs.getString("produtos"),
                                rs.getString("endereco"),
                                String.format("%.2f", rs.getDouble("preco")),
                                rs.getString("data_entrega"),
                                rs.getString("pendencia")
                        });
                    }
                }
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao pesquisar encomenda: " + erro.getMessage());
        }
        return lista;
    }
}
