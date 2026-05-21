/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao.clientes;

import dao.conexao.ConexaoBancoDao;
import java.sql.*;

public class ExcluirClienteDao {

    public boolean excluirCliente(int id_cliente) {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";
        
        try (Connection conexao = new ConexaoBancoDao().conectaBD();
             PreparedStatement pstm = conexao.prepareStatement(sql)) {
            
            pstm.setInt(1, id_cliente);
            return pstm.executeUpdate() > 0;
            
        } catch (SQLException erro) {
            System.err.println("Erro ao excluir cliente: " + erro.getMessage());
            return false;
        }
    }
}