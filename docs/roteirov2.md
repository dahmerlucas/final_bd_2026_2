### Divisão de Papéis e Tempo (Alvo: ~7 min 30 s)

| Bloco | Tempo | Responsável | Foco no Enunciado & Arquivos Mostrados |
| --- | --- | --- | --- |
| **1. Abertura, Linguagem e Bibliotecas** | 0:00 – 1:15 | **Apresentador 1 (Davi)** | **Item (a):** `pom.xml`, Java 21, Maven, `sqlite-jdbc` (`3.54.1.0`), SQLite e arquitetura (`app`, `view`, `dao`). |
| **2. Demonstração Executando no Terminal** | 1:15 – 3:15 | **Apresentador 2 (Lucas)** | **Item (b):** Execução no terminal (`mvn exec:java`) com **1 consulta sem parâmetro** e **1 consulta com parâmetro** em tempo de execução. |
| **3. Código — Conexão (C1) e Sem Parâmetro (C2)** | 3:15 – 5:15 | **Apresentador 1 (Davi)** | **Item (c) — C1 e C2:** `ConnectionFactory.java` (`DriverManager`, `PRAGMA foreign_keys = ON`) e `SteamDAO.java` (`Statement`, `executeQuery`). |
| **4. Código — Com Parâmetro (C3) e Retorno (C4)** | 5:15 – 7:30 | **Apresentador 2 (Lucas)** | **Item (c) — C3 e C4:** `SteamDAO.java` (`PreparedStatement`, `?`, `setString`/`setDouble`, `ResultSet`, `ResultSetMetaData`) + encerramento. |

---

### Roteiro Detalhado Fala a Fala

#### Bloco 1: Abertura, Linguagem e Bibliotecas — Item (a) (0:00 – 1:15)

* **Tela:** Abrir o VS Code mostrando a estrutura de pastas (`src/main/java/app`, `view`, `dao`) e o arquivo `pom.xml`.


* **Apresentador 1 (Davi):**
> "Olá, professora. Eu sou o Davi e estou apresentando junto com o Lucas a Etapa III do nosso trabalho de Fundamentos de Banco de Dados, o Sistema Steam.
> Começando pelo item **a**, desenvolvemos a aplicação em **Java (JDK 21)** utilizando o **Apache Maven** para gerenciamento de dependências e build. Como mostramos aqui no `pom.xml`, utilizamos a biblioteca oficial de driver JDBC para SQLite, o **`sqlite-jdbc` (versão 3.54.1.0)**, além das APIs nativas do pacote **`java.sql`** (`Connection`, `DriverManager`, `Statement`, `PreparedStatement`, `ResultSet` e `ResultSetMetaData`), sem uso de frameworks ORM para manter o controle direto sobre a conexão e os comandos SQL.
> O projeto está organizado em três pacotes: `app` com a classe `Main` de entrada, `view` com a `ViewCLI` para interação no terminal, e `dao` com `ConnectionFactory` e `SteamDAO`, onde fica toda a persistência. Agora o Lucas vai demonstrar o sistema executando."



---

#### Bloco 2: Demonstração das Consultas — Item (b) (1:15 – 3:15)

* **Tela:** Terminal integrado do VS Code rodando `mvn exec:java`.


* **Apresentador 2 (Lucas):**
> "Obrigado, Davi. Aqui no terminal já estamos com a aplicação rodando. Como criamos um seletor inicial na `ViewCLI`, conseguimos tanto entrar no modo de usuário quanto acessar o **Modo Completo / Técnico** (opção 1) para demonstrar as consultas.
> Primeiro, vamos executar uma **consulta sem parâmetro** vinda da Parte II (opção 1 -> por exemplo, a **Consulta 1**, que calcula a popularidade de cada gênero cruzando a visão `biblioteca_detalhada` com `genero` e `jogo_genero`, ou a **Consulta 7**, que usa divisão relacional com `EXCEPT` para achar colecionadores). Como vemos na saída, o SQL executa corretamente e retorna os registros formatados.
> Agora, voltando ao menu e entrando em **Consultas com parâmetro** (opção 2), vamos rodar a **opção 2: Filtrar jogos da loja por gênero e preço máximo**. Em tempo de execução, digitamos o gênero `Ação` e o preço máximo `50.00`. O sistema aplica esses dois filtros dinamicamente e retorna apenas os jogos correspondentes com suas médias de avaliação. Também podemos testar rapidamente a **opção 1** digitando o usuário `ana`, exibindo as recomendações de jogos dos amigos dela. Agora passamos para a explicação técnica do código."



---

#### Bloco 3: Aspectos Técnicos — C1 (Conexão) e C2 (Sem Parâmetro) (3:15 – 5:15)

* **Tela:** Abrir `ConnectionFactory.java` (linhas 11–35) e depois `SteamDAO.java` (método `executarConsultaSemParametro`).


* **Apresentador 1 (Davi):**
> "Explicando o item **C1 — como estabelecemos a conexão com a base de dados**: na classe `ConnectionFactory`, no método `getConnection()`, utilizamos dois passos principais da API JDBC. Primeiro, chamamos **`DriverManager.getConnection(URL)`**, passando a string de conexão `jdbc:sqlite:sistema_steam.db`, que abre a sessão com o arquivo do banco SQLite. Em seguida, criamos um **`Statement`** via `conn.createStatement()` e executamos o comando **`stmt.execute("PRAGMA foreign_keys = ON;")`**. Fizemos isso em toda conexão aberta porque, no SQLite, a verificação de chaves estrangeiras e de regras como `ON DELETE CASCADE` vem desativada por padrão, então esse pragma garante a integridade referencial do esquema criado no método `criarTabelas()`, onde também criamos a visão `biblioteca_detalhada`.
> Passando para o item **C2 — como preparamos e enviamos consultas sem parâmetros**: aqui na `SteamDAO`, no método `executarConsultaSemParametro(int numeroConsulta)`, selecionamos a query SQL estática da Parte II. Como não há entrada externa do usuário nessa consulta, utilizamos **`conn.createStatement()`** para obter um objeto `Statement` e chamamos **`stmt.executeQuery(sql)`**, que envia o `SELECT` diretamente ao SQLite e devolve os dados em um `ResultSet`."



---

#### Bloco 4: Aspectos Técnicos — C3 (Com Parâmetro) e C4 (Processamento do Retorno) (5:15 – 7:30)

* **Tela:** Abrir `SteamDAO.java` nos métodos `buscarJogosPorGeneroEPrecoMaximo` (ou `buscarRecomendacoesPorUsuario`) e `imprimirResultSet`.


* **Apresentador 2 (Lucas):**
> "Agora sobre o item **C3 — como preparamos e enviamos consultas com parâmetros**: como vemos aqui no método `buscarJogosPorGeneroEPrecoMaximo(String genero, double precoMaximo)`, nunca concatenamos strings de entrada do usuário na consulta SQL. Em vez disso, escrevemos a query com marcadores de posição (`?`) nas cláusulas `where lower(g.nomeg) = lower(?) and j.preco <= ?` e utilizamos **`conn.prepareStatement(sql)`**, que pré-compila a estrutura da consulta no banco.
> Para vincular os valores recebidos em tempo de execução aos *placeholders*, utilizamos os métodos tipados da interface `PreparedStatement`: **`pstmt.setString(1, genero.trim())`** para o primeiro parâmetro textual e **`pstmt.setDouble(2, precoMaximo)`** para o segundo parâmetro numérico, enviando a consulta em seguida com **`pstmt.executeQuery()`**. O uso de `PreparedStatement` com `setString` e `setDouble` é essencial porque separa os dados da estrutura do comando SQL, prevenindo ataques de *SQL Injection* e garantindo o tratamento correto dos tipos.
> Por fim, no item **C4 — como processamos o retorno das consultas**: todos os nossos métodos de consulta passam o `ResultSet` retornado pelo `executeQuery()` para o método auxiliar **`imprimirResultSet(ResultSet rs)`**. Nele, primeiro chamamos **`rs.getMetaData()`** para obter um objeto **`ResultSetMetaData`**, usando **`meta.getColumnCount()`** e **`meta.getColumnLabel(i)`** para montar dinamicamente o cabeçalho com os nomes ou apelidos das colunas. Depois, percorremos cada linha retornada através de um laço **`while (rs.next())`**, extraindo os valores de cada coluna com **`rs.getString(i)`**, tratando eventuais valores nulos e exibindo os registros formatados no terminal junto com a contagem total de linhas.
> Com isso encerramos a demonstração da nossa implementação. Obrigado!"



---

### Dicas Rápidas Antes de Gravar

* **Checagem do relógio:** Ensaiando uma vez antes, esse roteiro fecha em torno de **7 a 8 minutos** — bem no meio da faixa de **6 a 10 minutos**, sem risco de ficar curto demais nem estourar o teto.