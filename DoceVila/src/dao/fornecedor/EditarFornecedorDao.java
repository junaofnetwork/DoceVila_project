/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao.fornecedor;

import dao.conexao.ConexaoBancoDao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EditarFornecedorDao {

    public boolean editarFornecedor(int idFornecedor, String nomeFantasia, String cnpj, String contato) {
        String sql = "UPDATE Fornecedores SET nome_fantasia = ?, cnpj = ?, contato = ? WHERE id_fornecedor = ?";

        try (Connection conexao = new ConexaoBancoDao().conectaBD();
             PreparedStatement pstm = conexao.prepareStatement(sql)) {

            pstm.setString(1, nomeFantasia);
            pstm.setString(2, cnpj);
            pstm.setString(3, contato);
            pstm.setInt(4, idFornecedor);

            return pstm.executeUpdate() > 0;
        } catch (SQLException erro) {
            System.err.println("Erro ao editar fornecedor: " + erro.getMessage());
            return false;
        }
    }
}