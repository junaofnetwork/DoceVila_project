# Guia didático do projeto Doces da Vila

Este projeto foi preparado para estudo. A ideia é entender **como uma aplicação Java Swing conversa com um banco MySQL** usando DAO.

## 1. Fluxo principal do sistema

1. `app.Main` inicia o programa.
2. `TelaLoginDoces` abre a tela de login.
3. O usuário digita login e senha.
4. `TelaLoginDoces` chama `UsuarioDao.autenticar(login, senha)`.
5. `UsuarioDao` conecta no MySQL usando `ConexaoBancoDao`.
6. Se o login estiver correto, abre `TelaDashboardDoces`.
7. O menu lateral usa `Navegacao` para abrir as outras telas.

## 2. O que é DAO?

DAO significa **Data Access Object**.

Na prática: DAO é a classe que conversa com o banco.

Exemplo:

- `ProdutoDao` cuida da tabela `produtos`.
- `UsuarioDao` cuida da tabela `usuarios`.
- `ClienteDao` cuida da tabela `clientes`.

A tela não deve ficar cheia de SQL. A tela deve chamar o DAO.

## 3. Organização das pastas

```txt
src/
  app/
    Main.java
  telas/
    Tema.java
    Navegacao.java
    TelaLoginDoces.java
    TelaDashboardDoces.java
    TelaListaProdutos.java
    TelaEstoque.java
    TelaListaClientes.java
    TelaFornecedoresDoces.java
    TelaEncomendasDoces.java
    TelaUsuariosDoces.java
  dao/
    conexao/
      ConexaoBancoDao.java
    produto/
      ProdutoDao.java
    usuarios/
      UsuarioDao.java
    cliente/
      ClienteDao.java
    fornecedor/
      FornecedorDao.java
    encomenda/
      EncomendaDao.java
```

## 4. Como estudar na ordem certa

Estude nesta ordem:

1. `Main.java`
2. `TelaLoginDoces.java`
3. `UsuarioDao.java`
4. `ConexaoBancoDao.java`
5. `Tema.java`
6. `Navegacao.java`
7. `TelaListaProdutos.java`
8. `ProdutoDao.java`

## 5. Explicação do CRUD

CRUD significa:

- **C**reate: cadastrar
- **R**ead: listar/pesquisar
- **U**pdate: editar
- **D**elete: excluir

No Java com MySQL, normalmente fica assim:

```java
String sql = "INSERT INTO produtos (...) VALUES (...)";
PreparedStatement pstm = conexao.prepareStatement(sql);
pstm.setString(1, nome);
pstm.executeUpdate();
```

## 6. Diferença entre executeUpdate e executeQuery

Use `executeUpdate()` quando o SQL muda dados:

- INSERT
- UPDATE
- DELETE

Use `executeQuery()` quando o SQL busca dados:

- SELECT

## 7. O que é PreparedStatement?

`PreparedStatement` é uma forma segura de montar SQL.

Você coloca `?` no SQL e depois preenche com `setString`, `setInt`, `setDouble` etc.

Exemplo:

```java
String sql = "SELECT * FROM usuarios WHERE login_usuario = ?";
pstm.setString(1, login);
```

Isso evita muita gambiarra e ajuda contra SQL Injection.

## 8. Onde mudar a senha do MySQL

Arquivo:

```txt
src/dao/conexao/ConexaoBancoDao.java
```

Trecho:

```java
String usuario = "root";
String senha = "root";
String banco = "docevila";
```

Se sua senha for outra, altere `senha`.

## 9. Login padrão

Depois de rodar o SQL:

```txt
Usuário: admin
Senha: admin
```

## 10. Regra importante

Se o banco já existir com estrutura errada, rode no Workbench:

```sql
DROP DATABASE IF EXISTS docevila;
```

Depois execute novamente o script `database/docevila.sql`.
