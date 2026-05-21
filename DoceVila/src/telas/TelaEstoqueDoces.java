/*
 * ============================================================
 * PROJETO DOCES DA VILA - VERSÃO COMENTADA E DIDÁTICA
 * ============================================================
 *
 * Objetivo desta versão:
 * - deixar o código mais fácil de estudar;
 * - explicar o que cada parte faz;
 * - mostrar a separação entre TELA, DAO e BANCO DE DADOS;
 * - manter o design visual do projeto, usando o laranja padrão.
 *
 * Como ler este projeto:
 * 1) As classes dentro de "telas" cuidam da interface gráfica Swing.
 * 2) As classes dentro de "dao" cuidam do banco MySQL.
 * 3) A classe "ConexaoBancoDao" abre a conexão com o banco.
 * 4) A classe "Tema" centraliza cores, fontes, botões e tabelas.
 * 5) A classe "Navegacao" monta o menu lateral e abre as telas.
 *
 * Dica para estudar:
 * Leia primeiro app/Main.java, depois TelaLoginDoces.java,
 * depois UsuarioDao.java e ConexaoBancoDao.java.
 * Assim você entende o fluxo: iniciar sistema -> login -> banco -> dashboard.
 */

/*
 * ATALHO/COMPATIBILIDADE: mantém o nome antigo da tela apontando para a TelaEstoque.
 *
 * Esta classe herda JFrame, então ela representa uma janela do sistema.
 * Dentro do construtor são criados os painéis, botões, campos e tabelas.
 * As ações dos botões chamam métodos privados, e esses métodos chamam o DAO.
 */

package telas;

/*
 * A classe abaixo é a estrutura principal deste arquivo.
 * Em Java, todo código fica dentro de uma classe.
 */
public class TelaEstoqueDoces extends TelaEstoque {
    public TelaEstoqueDoces() {
        super();
    }
}
