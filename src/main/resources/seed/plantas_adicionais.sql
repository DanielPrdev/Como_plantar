INSERT INTO plantas (
  nome_comum, nome_cientifico, descricao, rega, luz_solar, tipo_solo,
  tipo_vaso, dificuldade, imagem_url, comestivel, toxica
)
SELECT novas.*
FROM (
  SELECT 'Eucalipto Citriodora' AS nome_comum, 'Corymbia citriodora' AS nome_cientifico, 'Árvore perenifólia de grande porte, podendo atingir de 30 a 50 metros de altura na natureza. Possui casca lisa, creme ou rosada, e folhas com forte aroma de limão. É muito utilizada em paisagismo e reflorestamento, mas exige espaço amplo, pois seu porte é imponente. Prefere sol pleno e solo bem drenado.' AS descricao, 'Moderada (tolerante a períodos secos após estabelecida)' AS rega, 'Sol pleno (no mínimo 6 horas de sol direto)' AS luz_solar, 'Bem drenado, prefere solos ácidos a neutros (argila, franco ou areia)' AS tipo_solo, 'Grande (inadequado para vasos; plantar em quintal amplo ou área rural)' AS tipo_vaso, 'Média' AS dificuldade, 'https://images.unsplash.com/photo-1592841200221-a6898f307baa' AS imagem_url, FALSE AS comestivel, FALSE AS toxica
  FROM DUAL
  UNION ALL SELECT 'Araucária (Pinheiro-brasileiro)', 'Araucaria angustifolia', 'Conífera nativa do Brasil, de porte majestoso, podendo ultrapassar 30 metros de altura. Possui copa em forma de candelabro e é símbolo da região Sul. Produz pinhões (sementes comestíveis), mas não é uma árvore frutífera no sentido convencional. É uma espécie de crescimento lento e exige espaço definitivo.', 'Regular (prefere umidade, mas não tolera encharcamento)', 'Sol pleno (exige luz abundante desde jovem)', 'Fértil, profundo e bem drenado', 'Grande (exclusivo para quintais amplos, sítios ou reflorestamento)', 'Média', 'https://images.unsplash.com/photo-1593482892290-f54927ae1bb6', TRUE, FALSE FROM DUAL
  UNION ALL SELECT 'Paineira', 'Ceiba speciosa', 'Árvore de grande porte, alcançando até 30 metros de altura, com tronco robusto e geralmente espinhoso. Suas flores rosas são muito ornamentais e aparecem no inverno. É amplamente utilizada em parques e praças, mas não deve ser plantada em calçadas devido ao sistema radicular superficial.', 'Moderada (crescimento rápido em condições adequadas)', 'Sol pleno', 'Fértil, bem drenado', 'Grande (apenas para quintais amplos, parques ou áreas rurais)', 'Fácil', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Pau-ferro', 'Caesalpinia ferrea', 'Árvore semidecídua de grande porte, podendo atingir de 20 a 30 metros de altura. Seu tronco marmorizado é muito ornamental. É resistente à seca e não possui raízes agressivas, sendo indicada para arborização de áreas urbanas amplas. Não produz frutos comestíveis.', 'Moderada (tolerante à seca após estabelecida)', 'Sol pleno', 'Bem drenado, adapta-se a solos pobres', 'Grande', 'Fácil', 'https://images.unsplash.com/photo-1592841200221-a6898f307baa', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Guaritá', 'Astronium graveolens', 'Árvore caducifólia de médio a grande porte, com 15 a 25 metros de altura (podendo chegar a 30 m em condições favoráveis). Possui copa ampla e é excelente para composição de maciços florestais e arborização de parques. Não produz frutos apreciáveis.', 'Regular', 'Sol pleno', 'Fértil, bem drenado', 'Grande', 'Média', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Paricá (Esponjeira)', 'Parkia ulei', 'Árvore de grande porte, podendo alcançar 30 a 40 metros de altura na Amazônia. Possui flores cheirosas em capítulos brancos e vagens grandes e avermelhadas, que são ornamentais. É uma espécie de terra firme, indicada para áreas amplas e reflorestamento.', 'Regular', 'Sol pleno', 'Arenoso ou argiloso, bem drenado', 'Grande', 'Média', 'https://images.unsplash.com/photo-1592841200221-a6898f307baa', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Olho-de-boi', 'Ormosia arborea', 'Árvore de 15 a 20 metros de altura, com copa ampla e globosa. É bastante ornamental e proporciona ótima sombra. Pode ser utilizada na arborização de ruas e avenidas, desde que haja espaço adequado. Não produz frutos comestíveis.', 'Regular', 'Sol pleno', 'Fértil, bem drenado', 'Grande', 'Fácil', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Faveira Amarela', 'Vataireopsis iglesiasi', 'Árvore grande da mata de terra firme da Amazônia, podendo atingir de 20 a 40 metros de altura. Floresce com belíssimas flores azul-violáceas. É uma espécie imponente, adequada para reflorestamento e paisagismo de grandes áreas.', 'Regular', 'Sol pleno', 'Bem drenado, fértil', 'Grande', 'Média', 'https://images.unsplash.com/photo-1592841200221-a6898f307baa', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Figueira-da-folha-miúda', 'Ficus organensis', 'Árvore perenifólia de 12 a 22 metros de altura, com copa ampla e densa. Nativa do Sul e Sudeste do Brasil, fornece excelente sombra e é muito utilizada em paisagismo de grandes espaços, como parques e praças.', 'Regular', 'Sol pleno a meia-sombra', 'Fértil, úmido, bem drenado', 'Grande', 'Fácil', 'https://images.unsplash.com/photo-1614594975525-e45190c55d0b', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Figueira-grande', 'Ficus drupacea', 'Árvore de médio a grande porte (8 a 15 metros), com copa ampla e densa, originária da Ásia. É ornamental e proporciona boa sombra, sendo indicada para áreas amplas. Não deve ser plantada em calçadas por causa das raízes.', 'Regular', 'Sol pleno', 'Fértil, bem drenado', 'Grande', 'Fácil', 'https://images.unsplash.com/photo-1614594975525-e45190c55d0b', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Palheteira', 'Clitoria fairchildiana', 'Árvore de 6 a 12 metros de altura, com copa que fornece ótima sombra. É ornamental e adequada para arborização urbana e rural, especialmente em áreas com espaço para seu desenvolvimento.', 'Regular', 'Sol pleno', 'Fértil, bem drenado', 'Médio a Grande', 'Fácil', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Pau-sangue', 'Machaerium brasiliense', 'Árvore de 8 a 14 metros de altura, com copa alongada. É recomendada para arborização urbana e apresenta características ornamentais. Não produz frutos comestíveis.', 'Regular', 'Sol pleno', 'Bem drenado', 'Médio a Grande', 'Fácil', 'https://images.unsplash.com/photo-1592841200221-a6898f307baa', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Pau-de-lança', 'Terminalia triflora', 'Árvore de 9 a 12 metros de altura, ornamental principalmente pela delicadeza de sua folhagem. Pode ser incluída em projetos de paisagismo e arborização urbana. Não frutífera para consumo humano.', 'Regular', 'Sol pleno', 'Fértil, bem drenado', 'Médio a Grande', 'Fácil', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Pau-marfim', 'Agonandra brasiliensis', 'Árvore de 4 a 8 metros de altura (porte menor, mas ainda assim adequada para composição de maciços). Possui caule rugoso e madeira muito dura. É ornamental e não produz frutos comestíveis.', 'Regular', 'Sol pleno', 'Bem drenado', 'Médio', 'Fácil', 'https://images.unsplash.com/photo-1592841200221-a6898f307baa', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Sibipiruna', 'Poincianella pluviosa', 'Árvore de grande porte, podendo atingir 20 metros de altura. É nativa da Mata Atlântica e muito utilizada em arborização urbana e reflorestamento. Possui flores amarelas ornamentais e não produz frutos comestíveis.', 'Regular', 'Sol pleno', 'Fértil, bem drenado', 'Grande', 'Fácil', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Angico-branco', 'Albizia polycephala', 'Árvore de grande porte, com tronco de 40 a 60 cm de diâmetro, muito utilizada em arborização de praças e ruas. Não produz frutos comestíveis e é adequada para áreas amplas.', 'Regular', 'Sol pleno', 'Bem drenado', 'Grande', 'Fácil', 'https://images.unsplash.com/photo-1592841200221-a6898f307baa', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Tapi-guaçu', 'Alchornea triplinervia', 'Árvore de grande porte, podendo atingir de 15 a 30 metros de altura. É nativa e adequada para composição de áreas verdes e reflorestamento. Não frutífera para consumo humano.', 'Regular', 'Sol pleno a meia-sombra', 'Fértil, úmido', 'Grande', 'Fácil', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Pau-formiga', 'Triplaris brasiliana', 'Árvore de porte ereto e copa piramidal, podendo chegar a 20 metros. Apresenta crescimento rápido e é utilizada em paisagismo e arborização. Não produz frutos comestíveis.', 'Regular', 'Sol pleno', 'Bem drenado', 'Grande', 'Fácil', 'https://images.unsplash.com/photo-1592841200221-a6898f307baa', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Jequitibá', 'Cariniana estrellensis', 'Árvore de grande porte, símbolo da Mata Atlântica, podendo ultrapassar 30 metros de altura. É imponente e adequada para reflorestamento e paisagismo de grandes áreas. Não produz frutos comestíveis.', 'Regular', 'Sol pleno', 'Fértil, profundo, bem drenado', 'Grande', 'Média', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Copaíba', 'Copaifera langsdorffii', 'Árvore de médio a grande porte (10 a 30 metros), nativa do Brasil. É ornamental e conhecida pelo óleo de copaíba extraído do tronco. Não produz frutos comestíveis e é adequada para áreas amplas.', 'Regular', 'Sol pleno', 'Bem drenado', 'Grande', 'Média', 'https://images.unsplash.com/photo-1592841200221-a6898f307baa', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Estrelícia (Ave-do-Paraíso)', 'Strelitzia reginae', 'Herbácea perene entouceirada, de 1,2 a 1,5 m de altura. Muito usada como flor de corte e em paisagismo tropical. A inflorescência lembra a cabeça de uma ave exótica, com brácteas verdes, laranjas e azuis. Prefere clima ameno e solo fértil, com regas frequentes sem encharcar.', 'Irrigada com frequência (solo fértil, sem encharcar)', 'Sol pleno', 'Fértil, rico em matéria orgânica', 'Grande', 'Média', 'https://images.unsplash.com/photo-1592841200221-a6898f307baa', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Hibisco', 'Hibiscus rosa-sinensis', 'Arbusto de até 5 m de altura, muito utilizado em cercas-vivas e maciços. Floresce quase o ano inteiro em clima quente e úmido. As flores são grandes e vistosas, e a espécie atrai beija-flores e borboletas. Exige sol pleno para floração abundante.', 'Gosta de água, mas não de solo encharcado (regar 2 vezes por semana em média)', 'Sol pleno', 'Arenoso, bem drenado', 'Grande', 'Fácil', 'https://images.unsplash.com/photo-1499002238440-d264edd596ec', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Hortênsia', 'Hydrangea macrophylla', 'Arbusto de até 2 m de altura, ideal para maciços em regiões de clima ameno e frio. As flores formam grandes buquês e podem variar de cor conforme o pH do solo. Prefere sol pleno em climas amenos, mas pode sofrer com o calor intenso. É uma planta tóxica se ingerida.', 'Gosta de água, sem encharcar (regar 2 vezes por semana)', 'Sol pleno (em climas amenos e frios)', 'Arenoso, fértil, bem drenado', 'Médio', 'Média', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', FALSE, TRUE FROM DUAL
  UNION ALL SELECT 'Gerânio', 'Pelargonium x hortorum', 'Herbácea perene, ideal para maciços, bordaduras e vasos. Muito cultivada em jardineiras e varandas. Suporta solo mais seco e exige pouca manutenção. Floresce na primavera e no verão, com cores variadas (vermelho, rosa, branco).', 'Suporta solo mais seco (regar cerca de 1 vez por semana)', 'Sol pleno', 'Areno-argiloso, bem drenado', 'Médio', 'Fácil', 'https://images.unsplash.com/photo-1499002238440-d264edd596ec', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Bromélia Imperial', 'Alcantarea imperialis', 'Bromélia de grande porte, nativa do Sudeste brasileiro (RJ e MG), podendo atingir 1 a 1,5 m de altura. Excelente para paisagismo e atrai beija-flores. Em regiões quentes, prefere meia-sombra; em climas mais frios, tolera sol pleno. É resistente à falta de água.', 'Moderada (observar a umidade do solo; resistente à seca)', 'Sol pleno (climas frios) a meia-sombra (climas quentes)', 'Bem drenado, rico em matéria orgânica', 'Grande', 'Fácil', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Helicônia', 'Heliconia spp.', 'Planta tropical de porte arbustivo (2 a 3 m ou mais), com inflorescências vistosas e coloridas. Originária da América do Sul, é muito usada em paisagismo e como flor de corte. Prefere calor e umidade, mas tolera sol pleno desde que o solo seja rico em matéria orgânica e bem drenado.', 'Moderada (as raízes armazenam água; não exagerar nas regas)', 'Sol pleno a meia-sombra', 'Rico em matéria orgânica, profundo, poroso e bem drenado', 'Grande', 'Média', 'https://images.unsplash.com/photo-1592841200221-a6898f307baa', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Onze-horas', 'Portulaca grandiflora', 'Planta suculenta rasteira, muito usada em vasos, jardineiras e bordaduras. As flores coloridas abrem-se durante o dia e fecham-se à tarde. Extremamente resistente ao calor e à seca. Exige sol pleno e solo bem drenado para florescer bem.', 'Esparsa (regar quando o substrato estiver seco)', 'Sol pleno', 'Arenoso, bem drenado', 'Pequeno', 'Fácil', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Bem-me-quer', 'Leucanthemum vulgare', 'Margarida perene de flores brancas com centro amarelo, símbolo de simplicidade nos jardins. Originária da Europa, adaptou-se bem ao clima ameno brasileiro. Precisa de pelo menos 6 horas de sol direto para florescer com fartura e tolera curtos períodos de seca.', 'Moderada (tolera períodos secos; regar quando o solo estiver seco)', 'Sol pleno (mínimo de 6 horas de sol direto)', 'Bem drenado, fértil', 'Médio', 'Fácil', 'https://images.unsplash.com/photo-1499002238440-d264edd596ec', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Capuchinha', 'Tropaeolum majus', 'Planta herbácea de flores vibrantes (laranja, amarela, vermelha) e folhas arredondadas. Flores e folhas são comestíveis, com sabor levemente picante que lembra agrião ou rúcula. É rústica, fácil de cultivar e atrai polinizadores. Pode ser plantada em vasos e canteiros.', 'Regular (manter solo úmido, sem encharcar)', 'Sol pleno a meia-sombra', 'Fértil, bem drenado', 'Médio', 'Fácil', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', TRUE, FALSE FROM DUAL
  UNION ALL SELECT 'Amor-perfeito', 'Viola tricolor', 'Flor pequena e colorida (roxa, amarela e branca), muito usada em vasos, jardineiras e bordaduras. As flores são comestíveis e podem decorar saladas e sobremesas. Prefere climas amenos e meia-sombra, mas floresce bem com algumas horas de sol direto.', 'Regular (manter solo levemente úmido)', 'Meia-sombra (tolera sol da manhã)', 'Fértil, úmido, bem drenado', 'Pequeno', 'Fácil', 'https://images.unsplash.com/photo-1499002238440-d264edd596ec', TRUE, FALSE FROM DUAL
  UNION ALL SELECT 'Calêndula', 'Calendula officinalis', 'Planta anual de flores alaranjadas ou amarelas, muito usada em chás, cosméticos e culinária. As pétalas são comestíveis e têm sabor levemente amargo. Prefere sol pleno e solo bem drenado. É uma flor rústica e fácil de cultivar.', 'Moderada (regar quando o solo estiver secando)', 'Sol pleno', 'Bem drenado, fértil', 'Médio', 'Fácil', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', TRUE, FALSE FROM DUAL
  UNION ALL SELECT 'Lavanda', 'Lavandula angustifolia', 'Arbusto perene de flores lilás e aroma inconfundível. As flores são comestíveis e muito usadas em chás, doces e aromaterapia. Originária do Mediterrâneo, exige sol pleno e solo muito bem drenado. O excesso de umidade é o principal inimigo do cultivo.', 'Escassa (solo deve secar completamente entre regas)', 'Sol pleno', 'Arenoso, pobre a moderadamente fértil, muito bem drenado', 'Médio', 'Média', 'https://images.unsplash.com/photo-1499002238440-d264edd596ec', TRUE, FALSE FROM DUAL
  UNION ALL SELECT 'Rosa', 'Rosa spp.', 'Arbusto clássico de jardins, com flores de cores e formas variadas. As pétalas são comestíveis (desde que cultivadas sem agrotóxicos) e têm sabor delicado. A maioria das variedades exige sol pleno (pelo menos 4 a 6 horas de sol direto) e solo fértil e bem drenado.', 'Regular (solo úmido, mas sem encharcar)', 'Sol pleno', 'Fértil, profundo, bem drenado', 'Médio a Grande', 'Média', 'https://images.unsplash.com/photo-1499002238440-d264edd596ec', TRUE, FALSE FROM DUAL
  UNION ALL SELECT 'Flor-de-maio (Schlumbergera)', 'Schlumbergera truncata', 'Cacto epífito nativo da Mata Atlântica, muito cultivado em vasos por suas flores pendentes que surgem no outono/inverno. Prefere meia-sombra ou luz indireta e solo rico em matéria orgânica, com boa drenagem. É uma planta de interior clássica.', 'Moderada (regar quando o substrato estiver seco ao toque)', 'Meia-sombra (luz indireta)', 'Rico em matéria orgânica, leve e bem drenado', 'Pequeno', 'Fácil', 'https://images.unsplash.com/photo-1614594975525-e45190c55d0b', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Maracujá-do-mato (Flor)', 'Passiflora cincinnata', 'Trepadeira nativa do Brasil, com flores exóticas em forma de estrela e perfume adocicado. Ideal para cobrir pergolados, muros e cercas. Prefere sol pleno, mas tolera meia-sombra. A rega deve ser moderada, mantendo o solo levemente úmido e bem drenado.', 'Moderada (solo levemente úmido, sem encharcar)', 'Sol pleno a meia-sombra', 'Arenoso, com boa drenagem e matéria orgânica', 'Grande', 'Média', 'https://images.unsplash.com/photo-1592841200221-a6898f307baa', FALSE, FALSE FROM DUAL
  UNION ALL SELECT 'Cipó-de-São-João', 'Pyrostegia venusta', 'Trepadeira lenhosa e vigorosa, nativa do Brasil, que atinge de 5 a 10 metros e floresce no inverno com flores laranjas vibrantes. Muito usada para cobrir muros e cercas. Exige sol pleno e solo bem drenado. É uma das flores mais marcantes do inverno brasileiro.', 'Moderada (regar quando o solo estiver secando)', 'Sol pleno', 'Bem drenado, fértil', 'Grande', 'Fácil', 'https://images.unsplash.com/photo-1509937528035-ad76254b0356', FALSE, FALSE FROM DUAL
) AS novas
WHERE NOT EXISTS (
  SELECT 1 FROM plantas existente WHERE existente.nome_comum = novas.nome_comum
);

UPDATE plantas
SET nome_cientifico = 'Poincianella pluviosa',
    descricao = 'Árvore de grande porte, podendo atingir 20 metros de altura. É nativa da Mata Atlântica e muito utilizada em arborização urbana e reflorestamento. Possui flores amarelas ornamentais e não produz frutos comestíveis.',
    rega = 'Regular',
    luz_solar = 'Sol pleno',
    tipo_solo = 'Fértil, bem drenado',
    tipo_vaso = 'Grande',
    dificuldade = 'Fácil',
    imagem_url = 'https://images.unsplash.com/photo-1509937528035-ad76254b0356',
    comestivel = FALSE,
    toxica = FALSE
WHERE nome_comum = 'Sibipiruna';

UPDATE plantas
SET descricao = 'Arbusto de até 5 m de altura, muito utilizado em cercas-vivas e maciços. Floresce quase o ano inteiro em clima quente e úmido. As flores são grandes e vistosas, e a espécie atrai beija-flores e borboletas. Exige sol pleno para floração abundante.',
    rega = 'Gosta de água, mas não de solo encharcado (regar 2 vezes por semana em média)',
    luz_solar = 'Sol pleno',
    tipo_solo = 'Arenoso, bem drenado',
    tipo_vaso = 'Grande',
    dificuldade = 'Fácil',
    imagem_url = 'https://images.unsplash.com/photo-1499002238440-d264edd596ec',
    comestivel = FALSE,
    toxica = FALSE
WHERE nome_comum = 'Hibisco';

UPDATE plantas
SET descricao = 'Planta herbácea de flores vibrantes (laranja, amarela, vermelha) e folhas arredondadas. Flores e folhas são comestíveis, com sabor levemente picante que lembra agrião ou rúcula. É rústica, fácil de cultivar e atrai polinizadores. Pode ser plantada em vasos e canteiros.',
    rega = 'Regular (manter solo úmido, sem encharcar)',
    luz_solar = 'Sol pleno a meia-sombra',
    tipo_solo = 'Fértil, bem drenado',
    tipo_vaso = 'Médio',
    dificuldade = 'Fácil',
    imagem_url = 'https://images.unsplash.com/photo-1509937528035-ad76254b0356',
    comestivel = TRUE,
    toxica = FALSE
WHERE nome_comum = 'Capuchinha';

UPDATE plantas
SET descricao = 'Arbusto perene de flores lilás e aroma inconfundível. As flores são comestíveis e muito usadas em chás, doces e aromaterapia. Originária do Mediterrâneo, exige sol pleno e solo muito bem drenado. O excesso de umidade é o principal inimigo do cultivo.',
    rega = 'Escassa (solo deve secar completamente entre regas)',
    luz_solar = 'Sol pleno',
    tipo_solo = 'Arenoso, pobre a moderadamente fértil, muito bem drenado',
    tipo_vaso = 'Médio',
    dificuldade = 'Média',
    imagem_url = 'https://images.unsplash.com/photo-1499002238440-d264edd596ec',
    comestivel = TRUE,
    toxica = FALSE
WHERE nome_comum = 'Lavanda';

UPDATE plantas
SET temp_min_ideal = 18.0, temp_max_ideal = 30.0,
    necessidade_agua = 'MEDIA', necessidade_sol = 'PLENO',
    ph_min = 5.5, ph_max = 6.5, drenagem = 'BOA',
    fertilidade_exigida = 'MEDIA'
WHERE nome_comum IN (
  'Eucalipto Citriodora', 'Araucária (Pinheiro-brasileiro)', 'Paineira',
  'Pau-ferro', 'Guaritá', 'Paricá (Esponjeira)', 'Olho-de-boi',
  'Faveira Amarela', 'Figueira-da-folha-miúda', 'Figueira-grande',
  'Palheteira', 'Pau-sangue', 'Pau-de-lança', 'Pau-marfim',
  'Sibipiruna', 'Angico-branco', 'Tapi-guaçu', 'Pau-formiga',
  'Jequitibá', 'Copaíba', 'Estrelícia (Ave-do-Paraíso)', 'Hibisco',
  'Hortênsia', 'Gerânio', 'Bromélia Imperial', 'Helicônia',
  'Onze-horas', 'Bem-me-quer', 'Capuchinha', 'Amor-perfeito',
  'Calêndula', 'Lavanda', 'Rosa', 'Flor-de-maio (Schlumbergera)',
  'Maracujá-do-mato (Flor)', 'Cipó-de-São-João'
);
