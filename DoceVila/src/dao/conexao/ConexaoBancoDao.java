/*
 * ============================================================
 * ARQUIVO: ConexaoBancoDao.java
 * ============================================================
 *
 * Esta classe é a ponte entre o Java e o MySQL.
 * Toda vez que o sistema precisa consultar, cadastrar, editar ou excluir
 * dados, ele precisa abrir uma conexão com o banco.
 *
 * O nome DAO vem de Data Access Object.
 * Aqui, o DAO de conexão não faz INSERT/UPDATE/DELETE.
 * Ele só entrega uma conexão pronta para os outros DAOs usarem.
 */
package dao.conexao;

// Classes do Java usadas para conexão SQL.
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Usado para mostrar mensagem visual caso a conexão falhe.
import javax.swing.JOptionPane;

/*
 * A classe abaixo é a estrutura principal deste arquivo.
 * Em Java, todo código fica dentro de uma classe.
 */
public class ConexaoBancoDao {

    /*
     * Método responsável por conectar no banco.
     *
     * Retorno:
     * - se deu certo: retorna um objeto Connection;
     * - se deu erro: retorna null.
     *
     * Os outros DAOs fazem:
     * Connection conexao = new ConexaoBancoDao().conectaBD();
     */
    public Connection conectaBD() {
        try {
            /*
             * Carrega o driver JDBC do MySQL.
             *
             * O driver é a biblioteca que permite o Java conversar com MySQL.
             * No NetBeans, você precisa adicionar o MySQL Connector/J no projeto.
             */
            Class.forName("com.mysql.cj.jdbc.Driver");

            /*
             * Dados da conexão.
             *
             * Se o seu MySQL usa outra senha, altere a variável senha.
             * Exemplo:
             * String senha = "123456";
             */
            String usuario = "root";
            String senha = "root";
            String banco = "docevila";

            /*
             * URL de conexão.
             *
             * localhost:3306 = MySQL rodando no seu computador, na porta padrão.
             * useSSL=false = evita aviso de SSL em ambiente local.
             * serverTimezone = evita erro de fuso horário.
             * allowPublicKeyRetrieval = ajuda em algumas instalações do MySQL 8.
             */
            String url = "jdbc:mysql://localhost:3306/" + banco
                    + "?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true";

            // Se tudo estiver certo, retorna a conexão aberta.
            return DriverManager.getConnection(url, usuario, senha);

        } catch (ClassNotFoundException e) {
            /*
             * Este erro geralmente significa:
             * você esqueceu de adicionar o MySQL Connector/J no projeto.
             */
            JOptionPane.showMessageDialog(null, "ERRO: Driver JDBC não encontrado!\nAdicione o MySQL Connector/J no projeto.");
            return null;

        } catch (SQLException e) {
            /*
             * Este erro geralmente significa:
             * banco não existe, senha errada, MySQL desligado ou porta errada.
             */
            JOptionPane.showMessageDialog(null, "ERRO DE CONEXÃO COM O BANCO:\n" + e.getMessage());
            return null;
        }
    }
}
