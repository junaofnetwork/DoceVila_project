/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao.fornecedor;

import dao.conexao.ConexaoBancoDao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CadastrarFornecedorDao {

    public boolean cadastrarFornecedor(String nomeFantasia, String cnpj, String contato) {
        // SQL correto: insere os dados limpos enviados pela tela
        String sql = "INSERT INTO Fornecedores (nome_fantasia, cnpj, contato) VALUES (?, ?, ?)";

        try (Connection conexao = new ConexaoBancoDao().conectaBD();
             PreparedStatement pstm = conexao.prepareStatement(sql)) {

            pstm.setString(1, nomeFantasia);
            pstm.setString(2, cnpj);
            pstm.setString(3, contato);

            return pstm.executeUpdate() > 0;
        } catch (SQLException erro) {
            System.err.println("Erro ao cadastrar fornecedor: " + erro.getMessage());
            return false;
        }
    }
}