/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao.fornecedor;

import dao.conexao.ConexaoBancoDao;
import java.sql.*;

public class ExcluirFornecedorDao {

    public boolean excluirFornecedor(int idFornecedor) {
        String sql = "DELETE FROM fornecedores WHERE id_fornecedor = ?";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;

            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setInt(1, idFornecedor);
                return pstm.executeUpdate() > 0;
            }
        } catch (SQLException erro) {
            // Se houver produtos vinculados, o banco impedirá a exclusão por causa da Foreign Key
            System.err.println("Erro ao excluir fornecedor (provável FK): " + erro.getMessage());
            return false;
        }
    }
}