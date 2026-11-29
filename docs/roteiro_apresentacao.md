# Roteiro da apresentação: Sistema Steam

**Duração estimada:** 8 a 9 minutos (mínimo exigido: 5). **Pessoas:** 2.

- **Pessoa 1** conduz o modo usuário (blocos 1, 3 e 4).
- **Pessoa 2** conduz o modelo, as consultas e a integridade (blocos 2, 5 e 6).
- Os blocos 7 e 8 são dos dois. Quem não está falando pode operar o teclado.

| # | Bloco | Quem | Tempo | Acumulado |
|---|---|---|---|---|
| 1 | Abertura | Pessoa 1 | 0:30 | 0:30 |
| 2 | Modelo e arquitetura | Pessoa 2 | 1:00 | 1:30 |
| 3 | Usuário: conta, loja e compra | Pessoa 1 | 2:15 | 3:45 |
| 4 | Usuário: amizades | Pessoa 1 | 0:45 | 4:30 |
| 5 | Administrador: consultas | Pessoa 2 | 1:30 | 6:00 |
| 6 | Integridade do banco | Pessoa 2 | 1:30 | 7:30 |
| 7 | Transação e testes automatizados | Pessoa 1 e 2 | 0:50 | 8:20 |
| 8 | Encerramento | Pessoa 1 e 2 | 0:20 | 8:40 |

## Antes de gravar

1. Deixe o terminal largo (cerca de 160 colunas), com fonte grande.
2. Na pasta do projeto, abra o programa:
   ```powershell
   $env:MAVEN_OPTS="--enable-native-access=ALL-UNNAMED"
   mvn -q compile exec:java
   ```
   A primeira linha só evita avisos do Java na tela.
3. **Resete o banco**, senão os resultados não vão bater com este roteiro: `2` (administrador) → `3` → `7`. Volte com `0` `0` até o menu inicial.
4. Deixe abertos no editor: `docs/tabelas.sql` e `UsuarioControllerTest.java`, no teste `falhaNoMeioDaCompraDesfazTudo`.
5. Abra um segundo terminal na pasta do projeto, para os testes.
6. Evite digitar acentos durante a gravação.

> **Se errar no meio:** resete o banco e recomece do bloco 3. Os blocos 5 e 6 dependem do que foi feito nos blocos 3 e 4.

---

## 1. Abertura (Pessoa 1, 0:30)

**Na tela:** menu inicial do programa.

**Fala:** "Este é o nosso trabalho de Fundamentos de Banco de Dados: um sistema inspirado na Steam, com loja de jogos, biblioteca, amizades e avaliações. Ele foi feito em Java, com SQLite. Vamos mostrar o modo usuário, o modo administrador com as consultas e, por fim, como o banco mantém a integridade dos dados."

## 2. Modelo e arquitetura (Pessoa 2, 1:00)

**Na tela:** `docs/tabelas.sql`, rolando devagar. Pare em `biblioteca` e `avaliacao`.

**Fala:**
- "São dez tabelas. Conta, jogo e desenvolvedora são o centro; pedido e item de pedido registram as compras; e biblioteca diz quais jogos cada conta possui."
- "Um ponto importante: a avaliação tem uma chave estrangeira composta para a biblioteca. Por isso, só é possível avaliar um jogo que se possui."
- "O que pertence a uma conta usa `on delete cascade`. Também temos restrições `check`, como saldo não negativo e nota de 1 a 5."
- "No modo usuário, o código segue MVC: a tela chama o controller, que chama os services, com as regras, e os DAOs, com o SQL. No SQLite as chaves estrangeiras vêm desligadas, então nós as ativamos em cada conexão."

## 3. Usuário: conta, loja e compra (Pessoa 1, 2:15)

| Digite | O que aparece | Fala |
|---|---|---|
| `1`, `ana@email.com`, `1234` | Email ou senha inválidos. | "A senha errada é recusada, sem revelar se o email existe." |
| `1`, `ana@email.com`, `senha1` | Bem-vindo(a), ana! | "Com a senha certa, entramos." |
| `1` | Perfil, saldo R$ 50,00 | "A ana tem 50 reais. Guardem esse valor." |
| `3` | Biblioteca com 4 jogos | "A biblioteca usa a visão `biblioteca_detalhada`." |
| `5` | Loja com 8 jogos | "A loja mostra gêneros, preço, nota média e o que já é da ana." |
| `4`, `2` | Só jogos de RPG (3) | "Filtramos por gênero..." |
| `6`, `4` | Hades e The Witcher 3 | "...e também por nota mínima 4. Os filtros se combinam." |
| `7` | Loja completa | "Limpamos os filtros." |
| `1`, `4`, ENTER | Avaliações de The Witcher 3 | "Aqui vemos quem avaliou cada jogo." |
| `2`, ENTER | Cyberpunk 2077 e Portal 2 | "E as recomendações: jogos dos amigos que a ana ainda não tem." |
| `0` | Menu do usuário | |
| `6`, `5` | Saldo insuficiente. | "Cyberpunk custa 199,90, então a compra é recusada." |
| `6`, `3` | Portal 2 adicionado, saldo R$ 30,01 | "Portal 2 cabe no saldo. O valor foi debitado, o pedido criado e o jogo entrou na biblioteca, tudo em uma transação." |
| `7`, `3`, `5`, `muito bom` | Avaliação registrada! | "Agora que possui o jogo, a ana pode avaliá-lo." |
| `7`, `3`, `4`, ENTER | Você já avaliou esse jogo. | "Mas só uma vez." |
| `4`, `-10` | O valor deve ser maior que zero. | "Valores negativos são recusados." |
| `4`, `25,50` | Saldo atual: R$ 55,51 | "E um valor válido é somado ao saldo." |

## 4. Usuário: amizades (Pessoa 1, 0:45)

| Digite | O que aparece | Fala |
|---|---|---|
| `2` | bruno, carla e diego | "Estes são os amigos da ana." |
| `1`, `fabio@email.com` | Pedido enviado para fabio! | "Enviamos um pedido ao fabio." |
| `1`, `fabio@email.com` | Você já enviou um pedido... | "Um pedido repetido não é aceito." |
| `0`, `0` | Menu inicial | "Agora entramos como fabio." |
| `1`, `fabio@email.com`, `senha6` | Bem-vindo(a), fabio! | |
| `2` | Pedidos recebidos (1) | "Ele tem um pedido pendente." |
| `3`, `1`, `1` | Pedido aceito! | "Só o destinatário pode aceitar, e a amizade passa a valer para os dois." |
| `0`, `0` | Menu inicial | "Passo para a [Pessoa 2], com o modo administrador." |

## 5. Administrador: consultas (Pessoa 2, 1:30)

| Digite | O que aparece | Fala |
|---|---|---|
| `2`, `1` | Consultas sem parâmetro | "São as dez consultas da etapa 2." |
| `1` | 6 gêneros; Estratégia com 0 | "A primeira usa a visão, com `group by` e `left join`. Por isso Estratégia aparece mesmo sem jogos." |
| `5` | 6 linhas | "Esta usa subconsulta correlacionada: quem jogou mais que a média daquele jogo." |
| `7` | ana com **Supergiant e Valve**, bruno com CD Projekt, carla com Supergiant | "Esta, com `not exists` e `except`, mostra quem tem **todos** os jogos de uma desenvolvedora. A ana só aparece com a Valve por causa do Portal 2 que acabou de comprar: era o que faltava." |
| `0`, `2` | Consultas com parâmetro | "As parametrizadas usam `PreparedStatement`, o que também protege contra injeção de SQL." |
| `2`, `RPG`, `80` | Hades e The Witcher 3 | "Jogos de um gênero até um preço." |
| `3`, `ana` | Histórico com 8 linhas | "E o histórico da ana, com `union all`. A compra e a avaliação de agora há pouco já estão aqui." |
| `0` | Menu do administrador | |

## 6. Integridade do banco (Pessoa 2, 1:30)

**Fala de entrada:** "No modo usuário, as regras são verificadas antes de chegar ao banco. Aqui, a avaliação vai direto, então quem recusa é o próprio SQLite."

| Digite | O que aparece | Fala |
|---|---|---|
| `3` | Operações e integridade | |
| `5`, `1`, `5`, `5`, `x` | `SQLITE_CONSTRAINT_FOREIGNKEY` | "**Chave estrangeira:** a ana não possui Cyberpunk, então não pode avaliá-lo." |
| `5`, `1`, `4`, `5`, `x` | `SQLITE_CONSTRAINT_PRIMARYKEY` | "**Chave primária:** ela já avaliou The Witcher 3." |
| `5`, `1`, `1`, `9`, `x` | `SQLITE_CONSTRAINT_CHECK` | "**Check:** ela possui Half-Life 2, mas a nota 9 está fora do intervalo." |
| `0`, `2`, `3`, `bruno` | Histórico com 5 linhas | "Agora a cascata. O bruno tem compras e avaliações." |
| `0`, `3`, `6`, `2` | Conta 2 removida (ON DELETE CASCADE) | "Excluímos só a linha da conta dele." |
| `0`, `2`, `3`, `bruno` | Nenhum registro encontrado | "O histórico sumiu junto." |
| `0`, `1`, `7` | Sem bruno; ana e carla continuam | "Na consulta 7, ele também não aparece mais." |
| `0`, `3`, `2` | 8 jogos | "Mas o catálogo continua inteiro: apagar uma conta não apaga jogos." |
| `0`, `0` | Menu inicial | |
| `1`, `ana@email.com`, `senha1`, `2` | carla, diego e **fabio** | "E na lista da ana, o bruno saiu, e o fabio, que aceitou o pedido, entrou." |
| `0`, `0` | Menu inicial | |

## 7. Transação e testes automatizados (Pessoa 1 e 2, 0:50)

**Pessoa 1, na tela:** o teste `falhaNoMeioDaCompraDesfazTudo` no editor.

**Fala:** "E se a compra falhar no meio? Este teste provoca um erro no último passo, depois do débito e da criação do pedido, e confirma que tudo foi desfeito: saldo, pedido e biblioteca voltam ao que eram."

**Pessoa 2, no segundo terminal:**

```powershell
mvn test
```

**Fala:** "São 63 testes, num banco em memória, sem tocar no banco do programa. Eles cobrem também o que a tela não permite tentar: email repetido, saldo negativo, sessão no futuro, jogo com desenvolvedora inexistente e amizade consigo mesmo. Todos passam."

**O que aparece:** `Tests run: 63, Failures: 0` e `BUILD SUCCESS` (leva alguns segundos).

## 8. Encerramento (Pessoa 1 e 2, 0:20)

- **Pessoa 1:** "Mostramos o uso completo por um usuário: login, loja com filtros, compra, avaliação e amizades."
- **Pessoa 2:** "E vimos o banco garantir a consistência com chaves, `check`, cascata e transações. Obrigado!"

Depois de gravar, **resete o banco** outra vez (administrador → `3` → `7`).

---

## Se precisar encurtar (cerca de 6 minutos)

Corte nesta ordem. Nada do que sobra depende dos cortes:

1. Bloco 3: o perfil, as avaliações de The Witcher 3 e os dois testes de saldo. O saldo final da ana passa a ser R$ 30,01.
2. Bloco 5: a consulta 5 e a parametrizada de RPG.
3. Bloco 6: o catálogo de jogos e a volta à lista de amigos da ana.

**Não corte** a compra de Portal 2 (bloco 3) nem os três erros de restrição e a cascata (bloco 6): são o centro da apresentação.

## Perguntas prováveis

| Pergunta | Resposta curta |
|---|---|
| Como garantem a atomicidade da compra? | `setAutoCommit(false)`, `commit` no fim e `rollback` em qualquer erro (`CompraService`). Todos os DAOs usam a mesma conexão. |
| Por que a chave da avaliação é `(id_jogo, id_conta)`? | Cada conta avalia um jogo uma vez só. |
| Por que o jogo gratuito não gera pedido? | O modelo registra pedidos como compras pagas com saldo; o gratuito entra direto na biblioteca. |
| Por que guardar `preco_pago` se o jogo já tem preço? | O preço do jogo pode mudar, e o pedido precisa manter o valor da época. |
| A média da loja fica gravada? | Não, é calculada com `avg` a cada consulta, para não haver dado redundante. |
| Como evitam injeção de SQL? | Valores digitados vão como parâmetros do `PreparedStatement`; nos filtros da loja, só as condições fixas são montadas em texto. |
