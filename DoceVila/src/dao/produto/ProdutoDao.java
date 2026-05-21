/*
 * ============================================================
 * ARQUIVO: ProdutoDao.java
 * ============================================================
 *
 * DAO DE PRODUTOS E ESTOQUE
 *
 * Esta classe é responsável por conversar com a tabela "produtos".
 * A tela de produtos chama esta classe quando precisa salvar, editar,
 * excluir ou listar produtos.
 *
 * Pense assim:
 * - TelaListaProdutos.java = parte visual, botões e tabela.
 * - ProdutoDao.java = parte do banco, SQL e conexão.
 *
 * Essa separação deixa o projeto mais organizado e mais fácil de manter.
 */
package dao.produto;

// Classe que abre a conexão com o MySQL.
import dao.conexao.ConexaoBancoDao;

// java.sql possui Connection, PreparedStatement, ResultSet e SQLException.
import java.sql.*;

// ArrayList é usado para devolver várias linhas para a tabela da tela.
import java.util.ArrayList;

public class ProdutoDao {

    /*
     * ========================================================
     * MÉTODO: cadastrarProduto simples
     * ========================================================
     *
     * Este método existe para compatibilidade com telas/códigos antigos.
     * Ele recebe menos informações e chama o método completo logo abaixo.
     *
     * Exemplo: se uma tela antiga só manda nome, preço, custo, qtd e tipo,
     * este método completa o resto automaticamente.
     */
    public boolean cadastrarProduto(String nome, double precoVenda, double custo, int qtd, String tipo) {
        return cadastrarProduto(
                nome,
                precoVenda,
                custo,
                qtd,
                tipo,
                Math.max(qtd, 1), // capacidade máxima padrão: pelo menos 1
                "",              // observação vazia
                false             // por padrão, não é perecível
        );
    }

    /*
     * ========================================================
     * MÉTODO: cadastrarProduto completo
     * ========================================================
     *
     * Este é o cadastro principal.
     * Ele usa INSERT INTO para colocar um novo produto na tabela produtos.
     *
     * O SQL usa pontos de interrogação (?) para evitar concatenar texto direto.
     * Depois cada ? é preenchido com pstm.setString, setDouble, setInt etc.
     */
    public boolean cadastrarProduto(String nome, double precoVenda, double custo, int qtd, String tipo,
                                    int capacidadeMaxima, String observacao, boolean perecivel) {

        // SQL que será enviado para o MySQL.
        String sql = "INSERT INTO produtos (nome_produto, preco_venda, custo_estimado, quantidade_estoque, "
                + "tipo_produto, capacidade_maxima, observacao, perecivel) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        /*
         * try-with-resources:
         * O Java fecha a conexão automaticamente no final do bloco.
         * Isso evita deixar conexões abertas sem necessidade.
         */
        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {

            // Se a conexão falhar, retorna false para a tela saber que não cadastrou.
            if (conexao == null) return false;

            // PreparedStatement prepara o SQL com os ?.
            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {

                // Cada número representa a posição do ? no SQL.
                pstm.setString(1, nome);
                pstm.setDouble(2, precoVenda);
                pstm.setDouble(3, custo);
                pstm.setInt(4, qtd);
                pstm.setString(5, tipo);
                pstm.setInt(6, capacidadeMaxima);
                pstm.setString(7, observacao);
                pstm.setBoolean(8, perecivel);

                // executeUpdate roda INSERT, UPDATE ou DELETE.
                // Se o retorno for maior que 0, uma linha foi cadastrada.
                return pstm.executeUpdate() > 0;
            }

        } catch (SQLException erro) {
            // Mostra o erro no console para ajudar a debugar.
            System.err.println("Erro ao cadastrar produto: " + erro.getMessage());
            return false;
        }
    }

    /*
     * ========================================================
     * MÉTODO: editarProduto simples
     * ========================================================
     *
     * Versão menor para compatibilidade com códigos antigos.
     * Ela chama a versão completa com valores padrão.
     */
    public boolean editarProduto(int idProduto, String nome, double precoVenda, double custo, int qtd) {
        return editarProduto(idProduto, nome, precoVenda, custo, qtd, "Individual", Math.max(qtd, 1), "", false);
    }

    /*
     * ========================================================
     * MÉTODO: editarProduto completo
     * ========================================================
     *
     * Usa UPDATE para alterar um produto existente.
     * O WHERE id_produto = ? garante que apenas o produto escolhido seja alterado.
     */
    public boolean editarProduto(int idProduto, String nome, double precoVenda, double custo, int qtd,
                                 String tipo, int capacidadeMaxima, String observacao, boolean perecivel) {

        String sql = "UPDATE produtos SET nome_produto = ?, preco_venda = ?, custo_estimado = ?, quantidade_estoque = ?, "
                + "tipo_produto = ?, capacidade_maxima = ?, observacao = ?, perecivel = ? WHERE id_produto = ?";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;

            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setString(1, nome);
                pstm.setDouble(2, precoVenda);
                pstm.setDouble(3, custo);
                pstm.setInt(4, qtd);
                pstm.setString(5, tipo);
                pstm.setInt(6, capacidadeMaxima);
                pstm.setString(7, observacao);
                pstm.setBoolean(8, perecivel);
                pstm.setInt(9, idProduto);

                return pstm.executeUpdate() > 0;
            }

        } catch (SQLException erro) {
            System.err.println("Erro ao editar produto: " + erro.getMessage());
            return false;
        }
    }

    /*
     * ========================================================
     * MÉTODO: excluirProduto
     * ========================================================
     *
     * Remove um produto pelo ID.
     * O ID vem da tabela da tela, mas fica escondido visualmente para o usuário.
     */
    public boolean excluirProduto(int idProduto) {
        String sql = "DELETE FROM produtos WHERE id_produto = ?";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;

            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setInt(1, idProduto);
                return pstm.executeUpdate() > 0;
            }

        } catch (SQLException erro) {
            System.err.println("Erro ao excluir produto: " + erro.getMessage());
            return false;
        }
    }

    /*
     * ========================================================
     * MÉTODO: deletarProduto
     * ========================================================
     *
     * Remove produto pelo nome.
     * Foi mantido para compatibilidade com código antigo.
     * Para sistema profissional, excluir por ID é melhor, porque nome pode repetir.
     */
    public boolean deletarProduto(String nomeProduto) {
        String sql = "DELETE FROM produtos WHERE nome_produto = ?";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;

            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setString(1, nomeProduto);
                return pstm.executeUpdate() > 0;
            }

        } catch (SQLException erro) {
            System.err.println("Erro ao excluir produto por nome: " + erro.getMessage());
            return false;
        }
    }

    /*
     * ========================================================
     * MÉTODO: listarProdutos
     * ========================================================
     *
     * Busca produtos no banco e devolve para a JTable da tela.
     *
     * Por que ArrayList<String[]>?
     * - ArrayList guarda várias linhas.
     * - String[] guarda as colunas de uma linha.
     *
     * Exemplo de uma linha:
     * [id, nome, preço, custo, quantidade, tipo, margem, capacidade, observação, perecível]
     */
    public ArrayList<String[]> listarProdutos(String busca) {
        ArrayList<String[]> lista = new ArrayList<>();

        String sql = "SELECT * FROM produtos WHERE nome_produto LIKE ? OR tipo_produto LIKE ? ORDER BY nome_produto ASC";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return lista;

            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {

                // LIKE com % permite pesquisar parte do texto.
                String termo = "%" + (busca == null ? "" : busca) + "%";
                pstm.setString(1, termo);
                pstm.setString(2, termo);

                // executeQuery é usado para SELECT.
                try (ResultSet rs = pstm.executeQuery()) {
                    while (rs.next()) {

                        double preco = rs.getDouble("preco_venda");
                        double custo = rs.getDouble("custo_estimado");

                        // Cálculo simples da margem de lucro em porcentagem.
                        double margem = (preco > 0) ? ((preco - custo) / preco) * 100 : 0;

                        // Adiciona uma linha na lista.
                        lista.add(new String[]{
                                String.valueOf(rs.getInt("id_produto")),
                                rs.getString("nome_produto"),
                                String.format("%.2f", preco),
                                String.format("%.2f", custo),
                                String.valueOf(rs.getInt("quantidade_estoque")),
                                rs.getString("tipo_produto"),
                                String.format("%.1f%%", margem),
                                String.valueOf(rs.getInt("capacidade_maxima")),
                                rs.getString("observacao"),
                                String.valueOf(rs.getBoolean("perecivel"))
                        });
                    }
                }
            }

        } catch (SQLException erro) {
            System.err.println("Erro ao listar produtos: " + erro.getMessage());
        }

        return lista;
    }

    /*
     * ========================================================
     * MÉTODO: listarEstoque
     * ========================================================
     *
     * Parecido com listarProdutos(), mas filtra por perecível.
     *
     * Se perecivel = true, lista produtos perecíveis.
     * Se perecivel = false, lista produtos não perecíveis.
     */
    public ArrayList<String[]> listarEstoque(String busca, boolean perecivel) {
        ArrayList<String[]> lista = new ArrayList<>();

        String sql = "SELECT * FROM produtos WHERE perecivel = ? AND nome_produto LIKE ? ORDER BY nome_produto ASC";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return lista;

            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setBoolean(1, perecivel);
                pstm.setString(2, "%" + (busca == null ? "" : busca) + "%");

                try (ResultSet rs = pstm.executeQuery()) {
                    while (rs.next()) {
                        lista.add(new String[]{
                                String.valueOf(rs.getInt("id_produto")),
                                rs.getString("nome_produto"),
                                String.format("%.2f", rs.getDouble("custo_estimado")),
                                String.valueOf(rs.getInt("quantidade_estoque")),
                                String.valueOf(rs.getInt("capacidade_maxima")),
                                rs.getString("observacao")
                        });
                    }
                }
            }

        } catch (SQLException erro) {
            System.err.println("Erro ao listar estoque: " + erro.getMessage());
        }

        return lista;
    }
}
