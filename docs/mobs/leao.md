# Leão

| | |
|---|---|
| ID | `mobmod:lion` |
| Nome | Lion / Leão |
| Inspiração | Leão-africano (*Panthera leo*) |
| Categoria | `CREATURE` (animal passivo, conta no limite de animais) |
| Classe base | `ModAnimal` → `Animal` |
| Temperamento | Neutro com jogadores; as leoas caçam animais de criação |
| Adicionado em | 0.1.0 |

![Variantes do leão](../imagens/leao-variantes.png)

Um predador das savanas que vive em bandos e segue os hábitos dos leões de verdade. As leoas defendem o bando: quem fere um leão, seja macho, leoa ou filhote, enfrenta o próprio leão e todas as leoas por perto. Quem caça são as leoas, sempre juntas, e a presa é dividida com o bando inteiro. A leoa vigia os filhotes e rosna para quem chega perto deles. O macho tem juba e ruge para marcar território. Como os leões reais, ele passa boa parte do dia descansando: dorme à noite e tira uma sesta no calor do meio-dia.

## Arquivos

| O quê | Onde |
|---|---|
| Definição (tamanho, spawn, comida, loot, nome) | [`mob/lion/LionMob.java`](../../src/main/java/com/otavi/mobmod/mob/lion/LionMob.java) |
| Entidade (atributos, IA, bando, caça, rugido, sons) | [`mob/lion/Lion.java`](../../src/main/java/com/otavi/mobmod/mob/lion/Lion.java) |
| Sono (noite e sesta) | [`mob/lion/LionSleepGoal.java`](../../src/main/java/com/otavi/mobmod/mob/lion/LionSleepGoal.java) |
| Modelo e animações | [`client/mob/lion/LionModel.java`](../../src/client/java/com/otavi/mobmod/client/mob/lion/LionModel.java) |
| Renderer e render state | [`LionRenderer.java`](../../src/client/java/com/otavi/mobmod/client/mob/lion/LionRenderer.java), [`LionRenderState.java`](../../src/client/java/com/otavi/mobmod/client/mob/lion/LionRenderState.java) |
| Registro cliente (camadas e renderer) | [`LionClient.java`](../../src/client/java/com/otavi/mobmod/client/mob/lion/LionClient.java) |
| Texturas | `src/client/resources/assets/mobmod/textures/entity/lion/` |
| Gerador das texturas e do ovo | [`tools/textures/LionTexture.java`](../../tools/textures/LionTexture.java) |
| JSON gerados (lang, loot, tag, modelo do ovo) | `src/main/generated/` (via `./gradlew runDatagen`) |
| Testes do bando | [`gametest/MobGameTests.java`](../../src/main/java/com/otavi/mobmod/gametest/MobGameTests.java), seção `LION` |

## Atributos

| Atributo | Valor | Observação |
|---|---|---|
| Vida máxima | 30 | 15 corações (vaca: 10) |
| Velocidade de movimento | 0.25 | Os goals multiplicam esse valor: passeia a 0.8× e dá o bote a 1.6× |
| Dano de ataque | 6 | 3 corações por golpe, antes da armadura |
| Resistência a knockback | 0.3 | Ignora 30% do knockback recebido |
| Alcance de perseguição | 24 | Enxerga presas e inimigos de longe (padrão: 16) |
| Escala | 1.0 fêmea / 1.2 macho | `maleScaleBonus()` sobrescrito para 20%, como a diferença real entre leão e leoa |

Os demais atributos vêm de `Animal.createAnimalAttributes()`, com os valores padrão do jogo.

## Tamanho e hitbox

| | Largura × altura (blocos) | Altura dos olhos |
|---|---|---|
| Fêmea adulta | 0.9 × 1.2 | 1.0 |
| Macho adulto | 1.08 × 1.44 | 1.2 |
| Filhote fêmea | 0.45 × 0.6 | 0.5 |
| Filhote macho | 0.54 × 0.72 | 0.6 |

A leoa tem 1 bloco de altura nos ombros, como uma leoa real (cerca de 1 m). O filhote usa a escala de idade vanilla (0.5), que multiplica a escala de sexo. A distância de rastreamento do cliente é de 10 chunks (`clientTrackingRange(10)`).

## Comportamento e IA

### Goals (por prioridade, menor = mais importante)

| Prioridade | Goal | Detalhes |
|---|---|---|
| 0 | `FloatGoal` | Nada para não afundar |
| 1 | `AdultMeleeAttackGoal` | Só adultos. Persegue o alvo a 1.6× a velocidade (o bote) e continua mesmo sem vê-lo |
| 1 | `BabyPanicGoal` | Só filhotes. Ao levar dano, foge a 1.6× a velocidade |
| 2 | `LionSleepGoal` | Adicionado por `ModAnimal` (via `createSleepGoal`): dorme à noite e na sesta do meio-dia |
| 2 | `BreedGoal` | Procura parceiro em love mode (1.0×) |
| 3 | `TemptGoal` | Segue o jogador segurando carne crua (1.1×). Não se assusta com movimentos bruscos |
| 4 | `FollowParentGoal` | Filhotes seguem um adulto (1.1×) |
| 5 | `WaterAvoidingRandomStrollGoal` | Passeia devagar (0.8×), evitando a água, e com metade da frequência dos outros animais (intervalo de 240 ticks em vez de 120) |
| 6 | `LookAtPlayerGoal` | Olha para jogadores a até 10 blocos |
| 7 | `RandomLookAroundGoal` | Olha ao redor quando está parado |

### Alvos

| Prioridade | Goal | Detalhes |
|---|---|---|
| 1 | `HurtByTargetGoal` (ignorando outros leões) | Revida quem o feriu. Brigas dentro do bando não viram combate |
| 2 | `NearestAttackableTargetGoal` (ovelha, porco, vaca, coelho) | A caça. Só leoas adultas com fome (`isHungry()`): sem ter comido nos últimos 5 min, fora do love mode e acordadas. Precisa ver a presa; em média começa uma caçada a cada 25 s com presa à vista |

Além dos goals, `Lion` chama o bando por conta própria (veja abaixo). Um alvo definido assim acorda o leão, porque um animal com alvo não pode dormir.

### O bando

O bando são os outros leões a até **20 blocos** (`PRIDE_RANGE`). Não existe um "dono" do bando: qualquer grupo de leões próximos age junto.

| Situação | O que acontece | Como leões reais fazem |
|---|---|---|
| Um leão é ferido (macho, leoa ou filhote) | O próprio leão revida e **todas as leoas adultas** do bando atacam o agressor (`defendPride`), mesmo as que estavam dormindo. Os outros machos não entram na briga. Filhotes não lutam: fogem, se forem eles os feridos | As leoas, que vivem juntas a vida toda, defendem o bando e os filhotes |
| Uma leoa começa a caçar | As outras **leoas com fome** do bando se juntam e perseguem a mesma presa. Os machos não caçam | Quem caça são as leoas, em grupo, cercando a presa |
| Uma presa morre na mordida de um leão | **O bando inteiro come** (machos, leoas e filhotes): todos ficam saciados por 5 minutos (`FedTicks`) e param qualquer caçada em andamento | A presa é dividida com o bando |
| Um jogador chega a até 7 blocos de um filhote | Uma leoa a até 10 blocos do filhote **olha para ele e rosna** (no máximo a cada 3 s) | Leoas protegem os filhotes com ameaças antes de atacar |
| Um jogador chega a até 3 blocos de um filhote | A leoa **ataca** | |
| Ambiente, macho adulto | 30% dos chamados de ambiente são um **rugido**, alto (volume 2), com a cabeça erguida e a boca aberta | O macho ruge para marcar território, ouvido de longe |

Jogadores no criativo ou espectador são ignorados pela defesa do bando e pela proteção dos filhotes.

Cuidado com fazendas perto de savanas: as leoas caçam os animais delas.

### Ataque

- Corpo a corpo com 6 de dano, perseguindo o alvo a 1.6× a velocidade.
- A cada golpe que acerta, ruge baixo (`entity.polar_bear.warning`) e dispara a animação de patada, que dura 10 ticks (0,5 s) e é sincronizada pelo evento de entidade `4`.
- O rugido do macho usa o evento `5` (40 ticks) e o rosnado da leoa o evento `6` (20 ticks).

## Sono

Usa o sistema global de [sono](../projeto/sono.md), com o seu próprio goal (`LionSleepGoal`):

| | |
|---|---|
| Quando dorme | À noite, como os outros animais, **e na sesta do meio-dia**: do tempo 5000 ao 9000 (o meio-dia é 6000), cerca de 3 minutos e meio reais |
| Como começa | Cada leão deita num momento aleatório depois que chega a hora (em média 5 s), para o bando não deitar todo de uma vez |
| Quando acorda | Confere a cada 10 s se ainda é hora de descansar. Ser ferido, ganhar um alvo (o bando chamando para defender), água, laço ou love mode o acordam na hora |
| Pose | Deitado de lado, esticado, as patas soltas, a cauda no chão, os olhos fechados e o flanco subindo e descendo com a respiração. O macho fica um pouco mais alto, para a juba não entrar no chão |

## Reprodução

Usa o sistema global de [genética](../projeto/genetica.md):

| | |
|---|---|
| Comida (tag `mobmod:lion_food`) | Carne crua: bife, costeleta de porco, carneiro, frango e coelho |
| Quem pode acasalar | Somente macho + fêmea |
| Love mode, cooldown e XP | Iguais aos animais vanilla |
| Filhote | Sexo 50/50 e variante herdada de um dos pais (1% de mutação para cada variante, inclusive a juba preta) |
| Crescimento | Igual aos animais vanilla. A comida acelera o crescimento do filhote |

A mesma comida atrai o leão (`TemptGoal`) e é usada em `isFood`. Dar comida a um leão **não** o deixa saciado: só uma presa abatida faz isso.

## Regeneração

Usa o sistema global de [regeneração](../projeto/regeneracao.md):

| | |
|---|---|
| Por tempo | 0,25 por segundo, vida cheia em 2 min |
| Começa | 10 s depois do último dano, e só fora de combate (sem alvo; uma caçada também conta como combate) |
| Comida | Cada item da comida cura 3 de vida (1,5 coração), sem entrar em love mode (com a vida cheia, serve para reproduzir) |

## Sexo e variantes

| | Fêmea | Macho |
|---|---|---|
| Tamanho | 100% | 120% (hitbox e modelo) |
| Visual | Orelhas largas à mostra, com o miolo marrom-escuro e as costas pretas | Juba marrom em volta da cabeça e gola sobre o pescoço e o peito; a juba esconde as orelhas. Filhotes machos ainda não têm juba |
| Comportamento | Caça (em grupo), protege os filhotes | Não caça, ruge para marcar território |
| Símbolo na barra | ♀ rosa | ♂ azul |

| Variante | Chance no spawn | Textura | Visual |
|---|---|---|---|
| Normal | 79% | `lion.png` | Pelo fulvo, focinho, garganta e barriga creme, juba marrom, olhos âmbar |
| Albino | 1% | `lion_albino.png` | Leão-branco: pelo branco-creme, juba creme, nariz, boca e almofadas rosados, olhos azul-claros |
| Melânico | **20%** | `lion_melanistic.png` | O leão de juba preta: igual ao normal, com a juba, a gola e o tufo da cauda quase pretos. Só os machos adultos mostram a diferença; leoas e filhotes melânicos são iguais aos normais, mas passam a juba preta para os filhotes |

A juba preta é comum na natureza, então o leão sobrescreve `melanisticChance()` (de `ModCreature`) com `Lion.MELANISTIC_CHANCE` (20%) no spawn natural. O albino continua raro (1%).

Sexo e variante são salvos no NBT (`Sex`, `SkinVariant`) e aparecem na barra de informações acima do leão (nome, variante rara, sexo e vida), a até 16 blocos.

## Spawn natural

| | |
|---|---|
| Biomas | Tag `#minecraft:is_savanna` (savana, planalto de savana, savana fustigada pelo vento e biomas de outros mods que usem a tag) |
| Peso | 4 |
| Tamanho do grupo | 2 a 5 (o bando) |
| Posicionamento | No chão (`ON_GROUND`), heightmap `MOTION_BLOCKING_NO_LEAVES` |
| Regras | `Animal.checkAnimalSpawnRules`: precisa de bloco de grama embaixo e luz suficiente, como os animais vanilla |

As savanas também têm elefantes, tatus e as presas das leoas (ovelhas, porcos, vacas).

## Drops

| Item | Quantidade | Pilhagem (Looting) |
|---|---|---|
| Couro | 0 a 2 | +0 a 1 por nível |

Tabela gerada: `data/mobmod/loot_table/entities/lion.json`. Também solta a XP padrão de animal ao ser morto por um jogador.

## Sons

Emprestados do urso-polar e do Ravager, com o tom da voz em **0.75×** (mais grave):

| Evento | Som | Detalhe |
|---|---|---|
| Ambiente | `entity.polar_bear.ambient` | A cada 200 ticks (10 s) em média |
| Rugido (macho adulto) | `entity.ravager.roar` | 30% dos chamados de ambiente; volume 2, ouvido de longe |
| Rosnado (leoa protegendo filhotes) | `entity.polar_bear.warning` | Volume 0.8, no máximo a cada 3 s |
| Ataque | `entity.polar_bear.warning` | Só quando o golpe acerta |
| Dano | `entity.polar_bear.hurt` | |
| Morte | `entity.polar_bear.death` | |
| Passos | `entity.polar_bear.step` | Volume 0.1, passos silenciosos de felino |
| Dormindo | Ronco de `ModCreature` (`entity.fox.sleep`) | Sem chamados de ambiente enquanto dorme |

## Modelo

Feito em código Java, sem Blockbench nem GeckoLib. Como no leão-marinho e no chimpanzé, a geometria é construída em **detalhe dobrado** (pixels de meio tamanho) e reduzida à metade (`ADULT_SCALE = 0.5`), para o rosto caber em detalhe. Textura de 256×256. Medidas em pixels detalhados (divida por 2 para pixels normais; 32 = 1 bloco), para a fêmea adulta:

| Parte | Tamanho (L × A × C) | Observação |
|---|---|---|
| Peito | 18 × 17 × 22 | Fundo, dos ombros (1 bloco do chão) até a barriga |
| Quadril | 16 × 15 × 21 | Mais estreito e um pouco mais baixo que o peito, como num felino |
| Pernas da frente (2) | 7×13×7 + pata 8×2×9 | Colunas retas sobre patas largas que avançam para a frente |
| Pernas de trás (2) | coxa 8×10×10, canela 6×8×6, pata 7×2×8 | A coxa sai um pouco para fora do quadril |
| Cabeça | 15 × 14 × 13 | Na frente dos ombros, o topo um pouco acima das costas |
| Focinho | 9 × 6 × 5 | Largo, na metade de baixo da cara, com o nariz escuro na ponta |
| Mandíbula | 7 × 2 × 5 | Embaixo do focinho, articulada atrás: abre para rugir, rosnar e morder, mostrando dentes, presas e língua |
| Orelhas (2) | 5 × 4 × 3 | Só leoas e filhotes. Blocos largos nos cantos da cabeça, saindo um pouco para os lados |
| Juba | 24 × 23 × 14 | Só machos adultos; em volta da cabeça, só a cara e o focinho saem dela |
| Gola da juba | 21 × 20 × 16 | Só machos adultos; sobre o pescoço e o peito |
| Cauda | 2×2×10 → 2×2×10 → 2×2×8 | Fina (1 px no jogo), em três segmentos, caída em J: desce para trás e a ponta curva para cima |
| Tufo | 4 × 4 × 5 | Escuro, na ponta da cauda |
| Pálpebras (2) | 3 × 2 × 0 | Sobre os olhos pintados, só enquanto dorme |

O filhote é o mesmo modelo reduzido mais uma vez à metade, com a cabeça 30% maior (filhotes têm cabeça grande) e sem juba.

O layout UV de cada peça está documentado no topo de `tools/textures/LionTexture.java`.

## Texturas

Geradas por `tools/textures/LionTexture.java`, no mesmo estilo dos outros mobs (ruído em duas camadas, topo mais claro e base mais escura):

| Parte | Detalhes |
|---|---|
| Pelo | Fulvo, com grão fino de pelos curtos, uma linha mais escura ao longo da espinha, ombros e coxas mais claros (músculos) e a sombra embaixo deles |
| Barriga | Creme por baixo, subindo pelas laterais com borda ondulada; garganta e peito creme; parte interna das pernas creme |
| Olhos | Íris âmbar, pupila escura, brilho branco no canto, pelo branco embaixo e a marca escura de lágrima descendo até o focinho |
| Rosto | Sobrancelha escura, sulco na testa, ponte do nariz mais clara, bochechas creme com pontos de bigode |
| Focinho | Nariz largo em T com duas narinas, linha até a boca, lábios curvando para os lados, fileiras de pontos de bigode |
| Boca | Céu da boca escuro com dentes e duas presas em cima; língua, dentes e presas embaixo (aparecem quando a mandíbula abre) |
| Orelhas | Miolo marrom-escuro com borda de pelo; costas pretas |
| Juba | Mechas longas, dourada em volta da cara e no topo, escurecendo para as bordas, para trás e para baixo (a barba) |
| Patas | Dedos marcados na frente e no topo, almofadas escuras embaixo |
| Cauda | Escurece a cada segmento até o tufo escuro em mechas |

O ovo é desenhado como um mapa de pixels: o rosto de um macho de frente, emoldurado pela juba, com fundo transparente.

Para regerar as texturas:

```bash
java tools/textures/LionTexture.java src/client/resources/assets/mobmod/textures
```

## Animações

Todas procedurais, calculadas em `LionModel.setupAnim`:

| Animação | Como funciona |
|---|---|
| Cabeça | Acompanha o olhar, até 50° para os lados, e balança um pouco a cada passo |
| Caminhada | Pernas diagonais juntas, passada de felino |
| Orelhas | Giram um pouco de vez em quando, cada uma no seu ritmo |
| Cauda parada | Balança devagar numa onda que vai da base até a ponta (cada segmento atrasado em relação ao anterior) |
| Cauda: sacudida | A cada ~4,5 s a ponta dá uma sacudida rápida para cima, e o tufo junto |
| Cauda andando | Balança de um lado para o outro no ritmo dos passos e sobe um pouco com a velocidade |
| Cauda irritada | Caçando, lutando, rugindo ou rosnando: a cauda sobe e chicoteia rápido de um lado para o outro |
| Rugido | A cabeça sobe e a mandíbula abre bem, por 2 s |
| Rosnado | A cabeça abaixa e a mandíbula abre pela metade, por 1 s |
| Ataque | Ergue a cabeça com a boca aberta e levanta as patas da frente, depois desce na patada (0,5 s) |
| Sono | Deitado de lado, patas soltas, cauda esticada no chão, olhos fechados e o flanco respirando devagar |

## Itens e creative

| | |
|---|---|
| Ovo gerador | `mobmod:lion_spawn_egg` ("Lion Spawn Egg" / "Ovo Gerador de Leão") |
| Aba criativa | Spawn Eggs, logo depois do ovo de Jaguatirica |
| Textura do ovo | `textures/item/lion_spawn_egg.png`: o rosto de um macho de frente, emoldurado pela juba, com fundo transparente |

## Traduções

| Chave | en_us | pt_br |
|---|---|---|
| `entity.mobmod.lion` | Lion | Leão |
| `item.mobmod.lion_spawn_egg` | Lion Spawn Egg | Ovo Gerador de Leão |
| `tag.item.mobmod.lion_food` | Food for Lions | Comida para Leões |

## Comandos úteis

```
/summon mobmod:lion
/summon mobmod:lion ~ ~ ~ {Age:-24000}
/data merge entity @e[type=mobmod:lion,limit=1,sort=nearest] {Sex:"male"}
/data merge entity @e[type=mobmod:lion,limit=1,sort=nearest] {SkinVariant:"albino"}
/data merge entity @e[type=mobmod:lion,limit=1,sort=nearest] {FedTicks:0}
/data get entity @e[type=mobmod:lion,limit=1,sort=nearest]
/time set 6000
```

`Age:-24000` cria um filhote. O `/summon` sorteia sexo e variante de novo, então use `/data merge` depois de invocar. `FedTicks:0` deixa a leoa com fome para caçar na hora. `/time set 6000` (meio-dia) mostra a sesta.

## Testes automáticos

Coberto pelos gametests genéricos (`./gradlew runGameTestServer`), que percorrem todos os mobs:
- nasce e sobrevive;
- tem loot table;
- macho maior que fêmea;
- só macho + fêmea acasalam;
- dois pais albinos nunca têm filhote normal;
- regenera fora de combate, não regenera logo depois do dano, a comida cura;
- dorme e acorda quando é ferido.

E por testes do leão:

| Teste | O que verifica |
|---|---|
| `lionessesDefendTheMaleOfThePride` | Ferir o macho faz as duas leoas atacarem o agressor, e o outro macho não |
| `lionessesDefendTheCubs` | Ferir um filhote faz a leoa atacar o agressor, e o macho não |
| `lionessesHuntTogetherAndMalesDoNot` | O macho não tem fome de caça; quando uma leoa ataca uma ovelha, a outra se junta e o macho não |
| `thePrideSharesTheKill` | Quando a leoa mata a ovelha, ela e o macho ficam saciados e ela para de caçar |

A proteção dos filhotes contra jogadores, o rugido e a sesta não têm teste automático (dependem de jogador real ou de sorteio): verifique no jogo.
