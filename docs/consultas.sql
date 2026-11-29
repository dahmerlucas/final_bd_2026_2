-- =====================================================================
-- VISÃO (ITEM 2.a)
-- =====================================================================
-- C1 (Enunciado): Consolida os itens da biblioteca dos usuários com os
-- dados da conta, do jogo e da desenvolvedora, facilitando consultas
-- sobre consumo e preferências de jogadores.
--
-- C2 (Comando SQL):
create view biblioteca_detalhada as
select
    c.id_conta,
    c.username,
    j.id_jogo,
    j.titulo,
    j.preco,
    d.nomed as desenvolvedora,
    b.horas_jogadas,
    b.ultima_sessao
from biblioteca b
join conta c on b.id_conta = c.id_conta
join jogo j on b.id_jogo = j.id_jogo
join desenvolvedora d on j.id_desenvolvedora = d.id_desenvolvedora;
--
-- C3 (Instâncias e justificativa): Utiliza as instâncias de conta (1 a 5),
-- jogo (1 a 7), desenvolvedora (1 a 4) e biblioteca (12 registros),
-- cobrindo contas com várias horas (ana, bruno), horas zeradas (ana e
-- diego em CS2/Half-Life 2), última sessão nula e jogos gratuitos sem
-- pedido (Counter-Strike 2).


-- =====================================================================
-- INSTÂNCIAS DE TESTE (BASE COMPARTILHADA DAS CONSULTAS)
-- =====================================================================
insert into conta values
    (1, 'ana', 'ana@email.com', 'senha1', '2000-05-10', 'Brasil', 50.00),
    (2, 'bruno', 'bruno@email.com', 'senha2', '1998-11-22', 'Brasil', 10.00),
    (3, 'carla', 'carla@email.com', 'senha3', '2001-02-14', 'Portugal', 0.00),
    (4, 'diego', 'diego@email.com', 'senha4', '1995-07-30', 'Argentina', 5.50),
    (5, 'eva', 'eva@email.com', 'senha5', '2003-09-01', 'Brasil', 0.00),
    (6, 'fabio', 'fabio@email.com', 'senha6', '1999-12-25', 'Portugal', 100.00);

insert into amizade values
    (1, 2, 'aceita'),
    (1, 3, 'aceita'),
    (4, 1, 'aceita'),
    (2, 4, 'pendente'),
    (5, 1, 'recusada'),
    (3, 5, 'aceita'),
    (6, 2, 'pendente');

insert into desenvolvedora values
    (1, 'Valve', 'EUA'),
    (2, 'CD Projekt', 'Polônia'),
    (3, 'Supergiant', 'EUA'),
    (4, 'Aquiris', 'Brasil');

insert into genero values
    (1, 'Ação'),
    (2, 'RPG'),
    (3, 'FPS'),
    (4, 'Indie'),
    (5, 'Corrida'),
    (6, 'Estratégia');

insert into jogo values
    (1, 1, 'Half-Life 2', 29.99),
    (2, 1, 'Counter-Strike 2', 0.00),
    (3, 1, 'Portal 2', 19.99),
    (4, 2, 'The Witcher 3', 79.99),
    (5, 2, 'Cyberpunk 2077', 199.90),
    (6, 3, 'Hades', 47.49),
    (7, 4, 'Horizon Chase Turbo', 37.99),
    (8, 4, 'Ballistic Overkill', 47.49);

insert into jogo_genero values
    (1, 1), (1, 3),
    (2, 1), (2, 3),
    (3, 1),
    (4, 1), (4, 2),
    (5, 1), (5, 2), (5, 3),
    (6, 1), (6, 2), (6, 4),
    (7, 4), (7, 5),
    (8, 3), (8, 4);

insert into pedido values
    (1, 1, '2026-01-10'),
    (2, 1, '2026-02-05'),
    (3, 2, '2026-01-15'),
    (4, 2, '2026-03-01'),
    (5, 3, '2026-02-20'),
    (6, 3, '2026-02-21'),
    (7, 4, '2026-03-10'),
    (8, 5, '2026-01-05'),
    (9, 1, '2026-03-15');

insert into item_pedido values
    (1, 4, 79.99),
    (2, 6, 47.49),
    (3, 5, 199.90),
    (4, 4, 79.99),
    (5, 6, 47.49),
    (6, 3, 19.99),
    (7, 1, 29.99),
    (8, 7, 37.99),
    (9, 1, 29.99);

insert into biblioteca values
    (1, 4, 120.50, '2026-01-10'),
    (1, 6, 45.00, '2026-02-05'),
    (1, 1, 0.00, null),
    (1, 2, 300.00, '2025-12-01'),
    (2, 5, 80.00, '2026-01-15'),
    (2, 4, 15.00, '2026-03-01'),
    (2, 2, 500.00, '2025-11-20'),
    (3, 6, 60.00, '2026-02-20'),
    (3, 3, 10.00, '2026-02-21'),
    (4, 1, 2.50, '2026-03-10'),
    (4, 2, 0.00, null),
    (5, 7, 33.00, '2026-01-05');

insert into avaliacao values
    (4, 1, 5, 'Obra-prima', '2026-02-01'),
    (6, 1, 5, 'Viciante', '2026-03-01'),
    (2, 1, 3, null, '2026-01-10'),
    (5, 2, 3, 'Muitos bugs no lançamento', '2026-02-10'),
    (4, 2, 4, null, '2026-03-20'),
    (2, 2, 4, 'Clássico', '2025-12-15'),
    (6, 3, 4, null, '2026-03-05'),
    (3, 3, 5, 'Genial', '2026-03-01'),
    (1, 4, 1, 'Não gostei', '2026-03-11'),
    (7, 5, 5, 'Orgulho nacional', '2026-02-01');


-- =====================================================================
-- CONSULTAS (ITEM 2.b)
-- =====================================================================

-- ---------------------------------------------------------------------
-- Consulta 1: Popularidade de cada gênero
-- C1 (Enunciado): Retorna, para cada gênero cadastrado, o número de
-- jogadores distintos e o total de horas jogadas nos jogos associados ao
-- gênero, ordenados do maior para o menor total de horas.
--
-- C2 (Comando SQL):
select g.nomeg as genero,
       count(distinct v.id_conta) as jogadores,
       coalesce(sum(v.horas_jogadas), 0.00) as total_horas
from genero g
left join jogo_genero jg on jg.id_genero = g.id_genero
left join biblioteca_detalhada v on v.id_jogo = jg.id_jogo
group by g.id_genero, g.nomeg
order by total_horas desc;
--
-- C3 (Instâncias e justificativa): Jogos multigênero (ex.: Cyberpunk 2077
-- em Ação, RPG e FPS) somam em cada gênero; Estratégia (id_genero=6) não
-- tem jogos e testa LEFT JOIN com zeros; Ballistic Overkill (id_jogo=8)
-- não possui donos na biblioteca e não altera totais.

-- ---------------------------------------------------------------------
-- Consulta 2: Desenvolvedoras bem avaliadas
-- C1 (Enunciado): Lista as desenvolvedoras cujos jogos receberam ao
-- menos 2 avaliações e cuja média de notas seja maior ou igual a 4.0,
-- exibindo quantidade de avaliações e média arredondada em 2 casas.
--
-- C2 (Comando SQL):
select d.nomed as desenvolvedora,
       count(*) as avaliacoes,
       round(avg(a.nota), 2) as nota_media
from desenvolvedora d
join jogo j on j.id_desenvolvedora = d.id_desenvolvedora
join avaliacao a on a.id_jogo = j.id_jogo
group by d.id_desenvolvedora, d.nomed
having count(*) >= 2 and avg(a.nota) >= 4
order by nota_media desc;
--
-- C3 (Instâncias e justificativa): Testa o limiar exato de média (CD
-- Projekt com 3 avaliações e média 4.00 entra), o limiar de quantidade
-- (Supergiant com 2 avaliações e média 4.50 entra), reprovação por média
-- (Valve com 4 avaliações e média 3.25) e reprovação por quantidade
-- (Aquiris com nota 5 mas apenas 1 avaliação).

-- ---------------------------------------------------------------------
-- Consulta 3: Faturamento da loja por país
-- C1 (Enunciado): Apresenta, por país das contas compradoras, a
-- quantidade de contas distintas que realizaram pedidos, o total de
-- pedidos e a soma dos preços de catálogo dos itens comprados.
--
-- C2 (Comando SQL):
select c.pais,
       count(distinct c.id_conta) as compradores,
       count(distinct p.id_pedido) as pedidos,
       sum(j.preco) as total_gasto
from conta c
join pedido p on p.id_conta = c.id_conta
join item_pedido ip on ip.id_pedido = p.id_pedido
join jogo j on j.id_jogo = ip.id_jogo
group by c.pais
order by total_gasto desc;
--
-- C3 (Instâncias e justificativa): Brasil (ana, bruno, eva) testa
-- múltiplos compradores e pedidos; Portugal tem fabio (conta 6) sem
-- pedidos, garantindo que apenas contas compradoras entrem; jogos
-- gratuitos adicionados diretamente à biblioteca sem pedido não entram.

-- ---------------------------------------------------------------------
-- Consulta 4: Recomendações para a conta 'ana'
-- C1 (Enunciado): Lista jogos presentes nas bibliotecas de amigos com
-- amizade aceita da conta 'ana' que ela ainda não possui, mostrando o
-- username do amigo, título, desenvolvedora, horas jogadas pelo amigo e
-- preço do jogo.
--
-- C2 (Comando SQL):
select v.username as amigo,
       v.titulo,
       v.desenvolvedora,
       v.horas_jogadas as horas_do_amigo,
       v.preco
from conta c
join amizade a on a.status = 'aceita'
     and c.id_conta in (a.id_solicitante, a.id_destinatario)
join biblioteca_detalhada v
     on v.id_conta = case when a.id_solicitante = c.id_conta
                          then a.id_destinatario
                          else a.id_solicitante end
left join biblioteca b on b.id_conta = c.id_conta
     and b.id_jogo = v.id_jogo
where c.username = 'ana'
  and b.id_jogo is null
order by v.horas_jogadas desc;
--
-- C3 (Instâncias e justificativa): Testa amizade nos dois sentidos
-- (ana como solicitante com bruno/carla e como destinatária com diego),
-- filtra amizade recusada (eva), amizade pendente e exclui jogos que a
-- conta 'ana' já possui.

-- ---------------------------------------------------------------------
-- Consulta 5: Jogadores dedicados
-- C1 (Enunciado): Identifica registros da biblioteca em que o jogador
-- acumulou estritamente mais horas do que a média de horas de todos os
-- proprietários daquele mesmo jogo, exibindo usuário, título, horas
-- jogadas e a média do jogo.
--
-- C2 (Comando SQL):
select c.username,
       j.titulo,
       b.horas_jogadas,
       (select round(avg(b2.horas_jogadas), 2)
        from biblioteca b2
        where b2.id_jogo = b.id_jogo) as media_do_jogo
from biblioteca b
join conta c on c.id_conta = b.id_conta
join jogo j on j.id_jogo = b.id_jogo
where b.horas_jogadas > (select avg(b2.horas_jogadas)
                         from biblioteca b2
                         where b2.id_jogo = b.id_jogo)
order by j.titulo, c.username;
--
-- C3 (Instâncias e justificativa): Usa subconsulta correlacionada por
-- jogo; cobre casos acima da média (ana e bruno em CS2, carla em Hades),
-- dono único igual à média (excluído pela desigualdade estrita) e
-- comparação com horas zeradas (diego em Half-Life 2).

-- ---------------------------------------------------------------------
-- Consulta 6: Jogo mais caro de cada gênero
-- C1 (Enunciado): Retorna, para cada gênero que possua jogos
-- cadastrados, o(s) jogo(s) de maior preço dentro daquele gênero,
-- preservando empates.
--
-- C2 (Comando SQL):
select g.nomeg as genero,
       j.titulo,
       j.preco
from genero g
join jogo_genero jg on jg.id_genero = g.id_genero
join jogo j on j.id_jogo = jg.id_jogo
where j.preco = (select max(j2.preco)
                 from jogo j2
                 join jogo_genero jg2 on jg2.id_jogo = j2.id_jogo
                 where jg2.id_genero = g.id_genero)
order by g.nomeg, j.titulo;
--
-- C3 (Instâncias e justificativa): Subconsulta correlacionada com MAX
-- por gênero; testa empate no maior preço em Indie (Hades e Ballistic
-- Overkill por 47.49), gênero com jogo único (Corrida) e gênero sem
-- jogos (Estratégia).

-- ---------------------------------------------------------------------
-- Consulta 7: Colecionadores por desenvolvedora
-- C1 (Enunciado): Lista os pares de conta e desenvolvedora para os
-- quais a conta possui na biblioteca todos os jogos cadastrados daquela
-- desenvolvedora.
--
-- C2 (Comando SQL):
select c.username,
       d.nomed as desenvolvedora
from conta c
cross join desenvolvedora d
where not exists (
    select j.id_jogo
    from jogo j
    where j.id_desenvolvedora = d.id_desenvolvedora
    except
    select b.id_jogo
    from biblioteca b
    where b.id_conta = c.id_conta
)
order by c.username, d.nomed;
--
-- C3 (Instâncias e justificativa): Divisão relacional via NOT EXISTS +
-- EXCEPT; testa posse completa (bruno em CD Projekt; ana e carla em
-- Supergiant), posse parcial (ana com 2 de 3 da Valve), posse de apenas
-- 1 jogo (eva na Aquiris) e conta sem jogos (fabio).

-- ---------------------------------------------------------------------
-- Consulta 8: Amigos com jogos em comum
-- C1 (Enunciado): Para cada amizade com status 'aceita' onde ambos os
-- usuários possuem ao menos um jogo em comum, exibe os usernames, a
-- quantidade de jogos compartilhados e a lista de títulos em comum.
--
-- C2 (Comando SQL):
select c1.username as conta_1,
       c2.username as conta_2,
       count(*) as jogos_em_comum,
       group_concat(j.titulo, ', ') as titulos
from amizade a
join conta c1 on c1.id_conta = a.id_solicitante
join conta c2 on c2.id_conta = a.id_destinatario
join biblioteca b1 on b1.id_conta = a.id_solicitante
join biblioteca b2 on b2.id_conta = a.id_destinatario
     and b2.id_jogo = b1.id_jogo
join jogo j on j.id_jogo = b1.id_jogo
where a.status = 'aceita'
group by a.id_solicitante, a.id_destinatario, c1.username, c2.username
order by jogos_em_comum desc, conta_1;
--
-- C3 (Instâncias e justificativa): Testa amizade pendente com jogo em
-- comum (bruno e diego não entram), amizade aceita sem jogos em comum
-- (carla e eva não entram) e empates na contagem de jogos em comum.

-- ---------------------------------------------------------------------
-- Consulta 9: Avaliações com poucas horas de jogo ou sem posse
-- C1 (Enunciado): Lista avaliações registradas por contas que não
-- possuem o jogo na biblioteca ou que acumularam menos de 20 horas
-- jogadas, classificando a situação ('não possui o jogo' ou 'jogou
-- pouco').
--
-- C2 (Comando SQL):
select c.username,
       j.titulo,
       a.nota,
       b.horas_jogadas,
       case when b.id_conta is null then 'não possui o jogo'
            else 'jogou pouco' end as situacao
from avaliacao a
join conta c on c.id_conta = a.id_conta
join jogo j on j.id_jogo = a.id_jogo
left join biblioteca b on b.id_conta = a.id_conta
     and b.id_jogo = a.id_jogo
where b.id_conta is null
   or b.horas_jogadas < 20
order by case when b.horas_jogadas is null then 0 else 1 end,
         b.horas_jogadas;
--
-- C3 (Instâncias e justificativa): Testa avaliações com menos de 20h
-- (diego 2.50h, carla 10.00h, bruno 15.00h), exclui avaliações com >=20h
-- (eva 33.00h e demais) e mantém o LEFT JOIN com CASE como defesa
-- estrutural caso haja avaliação sem correspondência na biblioteca.

-- ---------------------------------------------------------------------
-- Consulta 10: Histórico de atividades da conta 'bruno'
-- C1 (Enunciado): Reunifica compras e avaliações realizadas pela conta
-- 'bruno' em uma única linha do tempo ordenada da data mais recente
-- para a mais antiga, com tipo de atividade, título e detalhe.
--
-- C2 (Comando SQL):
select p.data_pedido as data,
       'compra' as atividade,
       j.titulo,
       'R$ ' || j.preco as detalhe
from conta c
join pedido p on p.id_conta = c.id_conta
join item_pedido ip on ip.id_pedido = p.id_pedido
join jogo j on j.id_jogo = ip.id_jogo
where c.username = 'bruno'

union all

select a.data_avaliacao,
       'avaliação',
       j.titulo,
       'nota ' || a.nota
from conta c
join avaliacao a on a.id_conta = c.id_conta
join jogo j on j.id_jogo = a.id_jogo
where c.username = 'bruno'

order by data desc;
--
-- C3 (Instâncias e justificativa): Usa UNION ALL combinando eventos de
-- origens distintas; mostra jogos que aparecem duas vezes (compra e
-- avaliação de Cyberpunk 2077 e The Witcher 3), jogo gratuito com apenas
-- avaliação (Counter-Strike 2) e isola apenas as atividades de 'bruno'.