/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao.clientes;

import dao.conexao.ConexaoBancoDao;
import java.sql.*;

public class CadastrarClienteDao {

    public boolean cadastrarCliente(String nome, String cpf, String cep, String contato, String email, 
                                    String endereco, String numero, String bairro, String cidade) {
        
        String sql = "INSERT INTO clientes (nome, cpf, cep, contato, email, endereco, numero, bairro, cidade) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conexao = new ConexaoBancoDao().conectaBD()) {
            if (conexao == null) return false;
            try (PreparedStatement pst = conexao.prepareStatement(sql)) {
                pst.setString(1, nome);
                pst.setString(2, cpf);
                pst.setString(3, cep);
                pst.setString(4, contato);
                pst.setString(5, email);
                pst.setString(6, endereco);
                pst.setString(7, numero);
                pst.setString(8, bairro);
                pst.setString(9, cidade);
                
                return pst.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar cliente: " + e.getMessage());
            return false;
        }
    }
}