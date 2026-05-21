/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao.clientes;

import dao.conexao.ConexaoBancoDao;
import java.sql.*;
import java.util.ArrayList;

public class PesquisarClienteDao {

    public ArrayList<String[]> pesquisarCliente(String value) {
        ArrayList<String[]> listaResultados = new ArrayList<>();
        
        // A mágica acontece aqui: usamos REPLACE para remover '.' e '-' do CPF gravado no banco
        // permitindo que a busca encontre o registro mesmo se você digitar apenas números.
        String sql = "SELECT * FROM clientes WHERE nome LIKE ? " +
                     "OR REPLACE(REPLACE(cpf, '.', ''), '-', '') LIKE ?";

        try (Connection conexao = new ConexaoBancoDao().conectaBD();
             PreparedStatement pstm = conexao.prepareStatement(sql)) {
            
            // Limpamos o valor que o usuário digitou (removemos pontos e traços da busca)
            String buscaLimpa = value.replaceAll("[^0-9a-zA-Z]", "");
            String buscaLike = "%" + buscaLimpa + "%";
            
            // Primeiro parâmetro (Nome): usamos o valor original caso queira buscar por nome completo
            pstm.setString(1, "%" + value + "%");
            
            // Segundo parâmetro (CPF): usamos o valor limpo
            pstm.setString(2, buscaLike);

            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    String[] linha = new String[10];
                    linha[0] = String.valueOf(rs.getInt("id_cliente"));
                    linha[1] = rs.getString("nome");
                    linha[2] = rs.getString("cpf");
                    linha[3] = rs.getString("cep");
                    linha[4] = rs.getString("contato");
                    linha[5] = rs.getString("email");
                    linha[6] = rs.getString("endereco");
                    linha[7] = rs.getString("numero");
                    linha[8] = rs.getString("bairro");
                    linha[9] = rs.getString("cidade");
                    
                    listaResultados.add(linha);
                }
            }
        } catch (SQLException erro) {
            System.err.println("Erro na pesquisa de cliente: " + erro.getMessage());
        }
        return listaResultados;
    }
}