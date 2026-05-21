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
 * DAO DE FORNECEDORES
 *
 * Esta classe cuida da tabela "fornecedores".
 * Ela separa a regra de banco da tela visual.
 */

package dao.fornecedor;

import dao.conexao.ConexaoBancoDao;

import java.sql.*;
import java.util.ArrayList;

/*
 * A classe abaixo é a estrutura principal deste arquivo.
 * Em Java, todo código fica dentro de uma classe.
 */
public class FornecedorDao {
    public boolean cadastrar(String nome, String cnpj, String produtoServico, String telefone, String endereco) {
        String sql = "INSERT INTO fornecedores (empresa_nome, cnpj, produto_servico, telefone, endereco) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;
            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setString(1, nome);
                pstm.setString(2, cnpj);
                pstm.setString(3, produtoServico);
                pstm.setString(4, telefone);
                pstm.setString(5, endereco);
                return pstm.executeUpdate() > 0;
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao cadastrar fornecedor: " + erro.getMessage());
            return false;
        }
    }

    public boolean editar(int id, String nome, String cnpj, String produtoServico, String telefone, String endereco) {
        String sql = "UPDATE fornecedores SET empresa_nome = ?, cnpj = ?, produto_servico = ?, telefone = ?, endereco = ? WHERE id_fornecedor = ?";
        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;
            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setString(1, nome);
                pstm.setString(2, cnpj);
                pstm.setString(3, produtoServico);
                pstm.setString(4, telefone);
                pstm.setString(5, endereco);
                pstm.setInt(6, id);
                return pstm.executeUpdate() > 0;
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao editar fornecedor: " + erro.getMessage());
            return false;
        }
    }

    public boolean excluir(int id) {
        String sql = "DELETE FROM fornecedores WHERE id_fornecedor = ?";
        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;
            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setInt(1, id);
                return pstm.executeUpdate() > 0;
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao excluir fornecedor: " + erro.getMessage());
            return false;
        }
    }

    public ArrayList<String[]> pesquisar(String busca) {
        ArrayList<String[]> lista = new ArrayList<>();
        String sql = "SELECT * FROM fornecedores WHERE empresa_nome LIKE ? OR cnpj LIKE ? OR produto_servico LIKE ? ORDER BY empresa_nome ASC";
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
                                String.valueOf(rs.getInt("id_fornecedor")),
                                rs.getString("empresa_nome"),
                                rs.getString("cnpj"),
                                rs.getString("produto_servico"),
                                rs.getString("telefone"),
                                rs.getString("endereco")
                        });
                    }
                }
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao pesquisar fornecedor: " + erro.getMessage());
        }
        return lista;
    }
}
