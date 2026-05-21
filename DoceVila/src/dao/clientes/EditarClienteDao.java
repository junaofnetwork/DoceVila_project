/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao.clientes;

import dao.conexao.ConexaoBancoDao;
import java.sql.*;

public class EditarClienteDao {

    public boolean editarCliente(int id, String nome, String cpf, String cep, String contato, String email, 
                                 String endereco, String numero, String bairro, String cidade) {
        
        String sql = "UPDATE clientes SET nome = ?, cpf = ?, cep = ?, contato = ?, email = ?, " +
                     "endereco = ?, numero = ?, bairro = ?, cidade = ? WHERE id_cliente = ?";

        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;
            try (PreparedStatement pstm = conexao.prepareStatement(sql)) {
                pstm.setString(1, nome);
                pstm.setString(2, cpf);
                pstm.setString(3, cep);
                pstm.setString(4, contato);
                pstm.setString(5, email);
                pstm.setString(6, endereco);
                pstm.setString(7, numero);
                pstm.setString(8, bairro);
                pstm.setString(9, cidade);
                pstm.setInt(10, id);
                
                return pstm.executeUpdate() > 0;
            }
        } catch (SQLException erro) {
            System.err.println("Erro ao editar cliente: " + erro.getMessage());
            return false;
        }
    }
}