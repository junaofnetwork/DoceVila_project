/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao.fornecedor;

import dao.conexao.ConexaoBancoDao;
import java.sql.*;
import java.util.ArrayList;

public class PesquisarFornecedorDao {

    public ArrayList<String[]> listarFornecedores(String busca) {
        ArrayList<String[]> lista = new ArrayList<>();
        String sql = "SELECT * FROM fornecedores WHERE nome_fantasia LIKE ? OR cnpj LIKE ? ORDER BY nome_fantasia ASC";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return lista;

            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setString(1, "%" + busca + "%");
                pstm.setString(2, "%" + busca + "%");

                try (ResultSet rs = pstm.executeQuery()) {
                    while (rs.next()) {
                        String[] fornecedor = new String[4];
                        fornecedor[0] = String.valueOf(rs.getInt("id_fornecedor"));
                        fornecedor[1] = rs.getString("nome_fantasia");
                        fornecedor[2] = rs.getString("cnpj");
                        fornecedor[3] = rs.getString("contato");
                        lista.add(fornecedor);
                    }
                }
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao listar fornecedores: " + erro.getMessage());
        }
        return lista;
    }
}