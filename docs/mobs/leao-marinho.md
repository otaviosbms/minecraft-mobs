# Leão-marinho

| | |
|---|---|
| ID | `mobmod:sea_lion` |
| Nome | Sea Lion / Leão-marinho |
| Inspiração | Leão-marinho (família *Otariidae*) |
| Categoria | `CREATURE` (animal passivo, conta no limite de animais) |
| Classe base | `ModAnimal` → `Animal` |
| Temperamento | Neutro |
| Adicionado em | 0.1.0 |

![Variantes do leão-marinho](../imagens/leao-marinho-variantes.png)

Um animal anfíbio das praias. Vive em grupos entre a areia e o mar: desajeitado em terra, rápido na água, onde mergulha mas precisa voltar à superfície para respirar. Descansa e dorme na areia. De vez em quando, em terra, para, senta nas nadadeiras traseiras e bate palma com as dianteiras, latindo e olhando para o jogador que estiver por perto.

## Arquivos

| O quê | Onde |
|---|---|
| Definição (tamanho, spawn, comida, nome) | [`mob/sealion/SeaLionMob.java`](../../src/main/java/com/otavi/mobmod/mob/sealion/SeaLionMob.java) |
| Entidade (atributos, IA, nado, palmas, ataque, sons, regra de spawn) | [`mob/sealion/SeaLion.java`](../../src/main/java/com/otavi/mobmod/mob/sealion/SeaLion.java) |
| Sentar e bater palma | [`SeaLionClapGoal.java`](../../src/main/java/com/otavi/mobmod/mob/sealion/SeaLionClapGoal.java) |
| Ir para a água e voltar para a areia | [`SeaLionCommuteGoal.java`](../../src/main/java/com/otavi/mobmod/mob/sealion/SeaLionCommuteGoal.java) |
| Subir para respirar | [`SeaLionBreatheGoal.java`](../../src/main/java/com/otavi/mobmod/mob/sealion/SeaLionBreatheGoal.java) |
| Modelo e animações | [`client/mob/sealion/SeaLionModel.java`](../../src/client/java/com/otavi/mobmod/client/mob/sealion/SeaLionModel.java) |
| Renderer e render state | [`SeaLionRenderer.java`](../../src/client/java/com/otavi/mobmod/client/mob/sealion/SeaLionRenderer.java), [`SeaLionRenderState.java`](../../src/client/java/com/otavi/mobmod/client/mob/sealion/SeaLionRenderState.java) |
| Registro cliente | [`SeaLionClient.java`](../../src/client/java/com/otavi/mobmod/client/mob/sealion/SeaLionClient.java) |
| Texturas | `src/client/resources/assets/mobmod/textures/entity/sea_lion/` |
| Gerador das texturas e do ovo | [`tools/textures/SeaLionTexture.java`](../../tools/textures/SeaLionTexture.java) |
| JSON gerados (lang, tag, modelo do ovo) | `src/main/generated/` (via `./gradlew runDatagen`) |

## Atributos

| Atributo | Valor | Observação |
|---|---|---|
| Vida máxima | 30 | 15 corações |
| Velocidade de movimento | 1.0 | Valor-base do controle de nado (como o axolote). Na prática, 0.16 em terra e cerca de 6 blocos/s na água (`LAND_SPEED`, `WATER_SPEED`) |
| Dano de ataque | 4 | 2 corações por mordida, antes da armadura |
| Altura de passo | 1.0 | Sobe um bloco sem pular, para conseguir sair da água |
| Ar | 4800 ticks | 4 minutos de fôlego, como o golfinho |
| Escala | 1.0 fêmea / 1.35 macho | Bônus de macho maior que o dos outros animais (`maleScaleBonus`), aplicado com `minecraft:scale`. Machos reais são bem maiores que as fêmeas |

## Tamanho e hitbox

| | Largura × altura (blocos) | Altura dos olhos |
|---|---|---|
| Fêmea adulta | 1.1 × 0.85 | 0.7 |
| Macho adulto | 1.49 × 1.15 | 0.95 |
| Filhote fêmea | 0.55 × 0.43 | 0.35 |
| Filhote macho | 0.74 × 0.57 | 0.47 |

Do focinho às nadadeiras, a fêmea tem cerca de 2,6 blocos e o macho cerca de 3,5. A hitbox cobre o meio do corpo e é a mesma em todas as poses: sentado, a cabeça fica acima dela, a cerca de 1,1 bloco do chão na fêmea e 1,5 no macho. A distância de rastreamento do cliente é de 10 chunks.

## Comportamento e IA

### Goals (por prioridade, menor = mais importante)

| Prioridade | Goal | Detalhes |
|---|---|---|
| 0 | `SeaLionBreatheGoal` | Com pouco ar, sobe para a superfície (veja abaixo) |
| 1 | `AdultMeleeAttackGoal` | Só adultos. Persegue o alvo a 1.3× a velocidade |
| 1 | `BabyPanicGoal` | Só filhotes. Ao levar dano, foge a 1.6× a velocidade |
| 2 | `BreedGoal` | Procura parceiro quando está em love mode (1.0×) |
| 2 | `SleepGoal` | Sono global, adicionado por `ModAnimal`. Só em terra |
| 3 | `TemptGoal` | Segue o jogador segurando comida da tag `mobmod:sea_lion_food` (1.1×) |
| 4 | `FollowParentGoal` | Filhotes seguem um adulto (1.1×) |
| 5 | `SeaLionClapGoal` | Senta e bate palma (veja abaixo) |
| 6 | `SeaLionCommuteGoal` | Vai da areia para a água e volta (veja abaixo) |
| 7 | `RandomSwimmingGoal` | Nada ao acaso, só dentro da água. Sem `FloatGoal`: mergulha em vez de ficar boiando |
| 8 | `WaterAvoidingRandomStrollGoal` | Passeia, só em terra |
| 9 | `LookAtPlayerGoal` | Olha para jogadores a até 8 blocos |
| 10 | `RandomLookAroundGoal` | Olha ao redor quando está parado |

### Alvos

| Prioridade | Goal | Detalhes |
|---|---|---|
| 1 | `HurtByTargetGoal` + `setAlertOthers()` | Quem ataca um leão-marinho vira alvo dele **e dos leões-marinhos próximos** |

Sem provocação, nunca ataca. Atacar um filhote faz o filhote fugir e os adultos próximos atacarem.

### Bater palma

| | |
|---|---|
| Frequência | Em média a cada **5 min** sozinho, ou a cada **1 min** com um jogador a até 10 blocos (`SeaLionClapGoal.CHANCE = 6000` e `CHANCE_WITH_PLAYER = 1200` ticks) |
| Duração | **5 a 10 s** |
| O que faz | Para de andar, senta em 0,5 s e bate palma a cada 0,4 s. Encara o jogador próximo e late em média a cada 1,5 s |
| Quando não faz | Na água, fora do chão, dormindo, em love mode, com um alvo ou preso numa guia |
| Interrupção | Qualquer goal mais importante (lutar, fugir, seguir comida, acasalar, seguir os pais) faz ele voltar a ficar de quatro |

O estado é sincronizado com o cliente (`DATA_CLAPPING`). O ritmo é contado nos dois lados, e o som toca no cliente, para cair no instante em que as nadadeiras se encontram na tela.

### Nado

Usa a navegação anfíbia do jogo (`AmphibiousPathNavigation`) e o controle de nado do axolote e do golfinho (`SmoothSwimmingMoveControl`): na água ele se move nas três dimensões, sem gravidade, e o corpo inteiro inclina para onde está nadando. Olhar em volta debaixo d'água só vira a cabeça.

| | |
|---|---|
| Dia | Fica de 30 a 60 s na areia, vai nadar, fica de 1 a 2 min na água e volta |
| Noite | Sai da água para dormir na areia, sem esperar o tempo do mergulho acabar |
| Destino | Água com pelo menos 2 blocos de fundo, ou chão firme e seco, a até 20 blocos (distância de Manhattan). Sem destino alcançável, fica onde está e procura de novo em 5 s |
| Respirar | Com menos de 20 s de ar, nada direto para cima e boia até ter 50 s de ar. Com um teto no caminho (gelo, caverna), procura a margem |
| Longe de tudo | Em mar aberto, sem margem por perto, não dorme: continua nadando |

O goal `BreathAirGoal` do jogo não serve aqui: ele traça um caminho até o ar acima da água, que a navegação anfíbia não alcança, e o animal se afoga.

### Ataque

- Mordida corpo a corpo com 4 de dano.
- A cada mordida toca o som de mordida do panda e dispara a animação de ataque, que dura 8 ticks (0,4 s) e é sincronizada pelo evento de entidade `4`.

## Reprodução

Usa o sistema global de [genética](../projeto/genetica.md):

| | |
|---|---|
| Comida (tag `mobmod:sea_lion_food`) | Bacalhau cru e salmão cru (leões-marinhos comem peixe) |
| Quem pode acasalar | Somente macho + fêmea |
| Love mode, cooldown e XP | Iguais aos animais vanilla |
| Filhote | Sexo 50/50 e variante herdada de um dos pais (1% de mutação para cada variante rara) |
| Crescimento | Igual aos animais vanilla. A comida acelera o crescimento do filhote |

A mesma comida atrai o leão-marinho (`TemptGoal`), é usada em `isFood` e cura quando ele está ferido.

## Regeneração

Usa o sistema global de [regeneração](../projeto/regeneracao.md):

| | |
|---|---|
| Por tempo | 0,25 por segundo, vida cheia em 2 min |
| Começa | 10 s depois do último dano, e só fora de combate (sem alvo) |
| Comida | Cada item da comida cura 3 de vida, sem entrar em love mode (com a vida cheia, serve para reproduzir) |

## Sexo e variantes

| | Fêmea | Macho |
|---|---|---|
| Tamanho | 100% | 135% (hitbox e modelo) |
| Diferenças visuais | Nenhuma além do tamanho | Nenhuma além do tamanho |
| Símbolo na barra | ♀ rosa | ♂ azul |

| Variante | Chance no spawn | Textura | Visual |
|---|---|---|---|
| Normal | 98% | `sea_lion.png` | Pelo marrom-avermelhado, mais escuro nas costas e mais claro na barriga, focinho claro, nariz e boca pretos, pontos claros de bigode, nadadeiras quase pretas |
| Albino | 1% | `sea_lion_albino.png` | Amarelado, quase ruivo: pelo dourado, barriga e focinho creme, nadadeiras e nariz cor de pêssego, olhos vermelhos |
| Melânico | 1% | `sea_lion_melanistic.png` | Quase preto, com a barriga e o focinho um pouco mais claros |

Sexo e variante são salvos no NBT (`Sex`, `SkinVariant`) e aparecem na barra de informações, a até 16 blocos.

## Spawn natural

| | |
|---|---|
| Biomas | Tag `#minecraft:is_beach` (praia e praia nevada) |
| Peso | 8 |
| Tamanho do grupo | 2 a 5 |
| Posicionamento | No chão (`ON_GROUND`), heightmap `MOTION_BLOCKING_NO_LEAVES` |
| Regras | `SeaLion.checkSeaLionSpawnRules`: precisa de **areia** (`#minecraft:sand`) ou de um bloco onde os animais vanilla nascem embaixo, e luz suficiente |

## Drops

Nenhum item ao morrer (sem loot table). Solta só a XP padrão de animal ao ser morto por um jogador.

## Sons

Emprestados de outros animais, com o tom da voz em **0.8×**. O jogo não tem som de foca: os sons ainda não foram avaliados de ouvido, então são os primeiros candidatos a ajuste.

| Evento | Som | Detalhe |
|---|---|---|
| Ambiente | Latido do lobo (`adultSounds` do conjunto `CLASSIC`) | A cada 200 ticks (10 s) em média. Quieto debaixo d'água |
| Dano | `entity.polar_bear.hurt` | |
| Morte | `entity.polar_bear.death` | |
| Passos | `entity.turtle.shamble` | Volume 0.3, tom 0.8 (nadadeiras arrastando) |
| Nado | `entity.dolphin.swim` | |
| Palma | `entity.player.attack.weak` | Volume 0.6, tom 1.3 a 1.5. Toca quando as nadadeiras se encontram |
| Ataque | `entity.panda.bite` | Só quando a mordida acerta |

## Modelo

Feito em código Java, sem Blockbench nem GeckoLib. Textura de 256×256.

Como no chimpanzé, o modelo é construído com mais pixels por peça e reduzido com `MeshTransformer.scaling(0.45F)` (filhote: `0.225F`), para o rosto ter detalhe. Tudo parte da cintura (`waist`), em duas cadeias: peito, pescoço, cabeça e nadadeiras da frente para a frente; traseira, cauda e nadadeiras de trás para trás.

Medidas em pixels da geometria detalhada:

| Parte | Tamanho (L × A × C) | Observação |
|---|---|---|
| Peito | 20 × 19 × 24 | Maciço, a parte mais larga do corpo |
| Traseira | 16 × 15 × 23 | Longa. O corpo afina daqui para trás |
| Cauda | 11 × 9 × 11 | Já escurecendo para a cor das nadadeiras |
| Cabeça | 14 × 13 × 14 | Comprida e estreita, sem pescoço aparente |
| Focinho | 8 × 7 × 8 | Parte da cabeça, sai da metade de baixo do rosto. Nariz e boca pretos, pontos de bigode |
| Nadadeira da frente | 3 × 10 × 7 + 3 × 13 × 8 | Duas lâminas finas com os lados planos virados um para o outro, para as palmas se encontrarem chapadas |
| Nadadeira de trás | 6 × 3 × 10 + 9 × 3 × 6 | Achatada, abrindo em leque na ponta. As duas formam um Y |

O pescoço (`neck`) é uma peça vazia: sentado, ele deixa a cabeça de novo na horizontal, para ela continuar girando em volta do eixo vertical. O layout UV está documentado no topo de `tools/textures/SeaLionTexture.java`.

### Textura

Gerada com a base dos outros mobs (`MobTexture`), mas com o ruído reduzido (`SOFT`), para seguir o padrão vanilla: áreas de cor limpas em vez de manchas.
- costas mais escuras, com a borda variando um pixel para não parecer uma linha reta;
- barriga clara, que sobe pela parte de baixo das laterais e fica à mostra quando ele senta;
- focinho claro, com nariz preto, boca em "T" e pontos claros de bigode;
- olhos de 2×2 pixels com um brilho na frente;
- nadadeiras escuras, com o pelo do ombro cobrindo o início das da frente e linhas nas de trás.

## Animações

Todas procedurais, calculadas em `SeaLionModel.setupAnim`. Quatro poses se misturam suavemente:

| Animação | Como funciona |
|---|---|
| Andar | O peito fica mais alto que a traseira, as nadadeiras da frente descem e a ponta fica chapada no chão, abrindo para fora. As nadadeiras se alternam e o corpo rola para a frente como uma onda |
| Nadar | Corpo esticado, inclinado para onde está indo. Uma onda vai do peito às nadadeiras de trás, as da frente batem como asas e as de trás seguem em Y, levantadas. Mais rápido quanto mais rápido ele nada |
| Sentar e bater palma | O peito fica quase na vertical e as nadadeiras de trás giram para a frente, apoiadas no chão ao lado do corpo. As da frente ficam à frente do peito, abaixo do focinho, e fecham mais depressa do que abrem, batendo chapadas. A cabeça acompanha o ritmo |
| Dormir | De barriga no chão, sem rolar (`applySleepPose` vazio no renderer), com o queixo no chão, as nadadeiras coladas ao corpo e os olhos fechados |
| Cabeça | Acompanha o olhar, até 60° para os lados |
| Respiração (parado) | O corpo sobe e desce devagar |
| Ataque | Bote rápido: a cabeça avança e o peito desce (0,4 s) |

## Itens e creative

| | |
|---|---|
| Ovo gerador | `mobmod:sea_lion_spawn_egg` ("Sea Lion Spawn Egg" / "Ovo Gerador de Leão-marinho") |
| Aba criativa | Spawn Eggs, logo depois do ovo de Salmão (em ordem alfabética, como os ovos vanilla) |
| Textura do ovo | `textures/item/sea_lion_spawn_egg.png`: o rosto de frente, com fundo transparente. Desenhado à mão como um mapa de pixels em `SeaLionTexture.EGG` |

## Traduções

| Chave | en_us | pt_br |
|---|---|---|
| `entity.mobmod.sea_lion` | Sea Lion | Leão-marinho |
| `item.mobmod.sea_lion_spawn_egg` | Sea Lion Spawn Egg | Ovo Gerador de Leão-marinho |
| `tag.item.mobmod.sea_lion_food` | Food for Sea Lions | Comida para Leões-marinhos |

## Comandos úteis

```
/summon mobmod:sea_lion
/summon mobmod:sea_lion ~ ~ ~ {Sex:"female",SkinVariant:"albino"}
/summon mobmod:sea_lion ~ ~ ~ {Age:-24000}
```

`Age:-24000` cria um filhote. Para ver as palmas, fique a até 10 blocos dele, em terra: em média ele bate palma a cada minuto.

## Testes automáticos

Coberto pelos gametests genéricos (`./gradlew runGameTestServer`), que percorrem todos os mobs: nasce e sobrevive, macho maior que fêmea, só macho + fêmea acasalam, herança de variante, regeneração, cura com comida, dorme e acorda ao levar dano.

Testes específicos:

| Teste | O que verifica |
|---|---|
| `seaLionSitsUpAndClaps` | Senta por completo, as nadadeiras batem e ele fica parado. Ao levar dano e ganhar um agressor, para de bater palma |
| `seaLionDoesNotClapInTheWater` | Na piscina, o pedido de palmas não tem efeito |
| `seaLionComesUpForAir` | Com pouco ar no fundo da piscina, sobe e recupera o fôlego |
| `seaLionGoesToTheWaterAndBackAshore` | Da areia, entra na água e mergulha; depois sai e volta para o chão seco |

Para os testes, `requestClap()` pula o sorteio de chance das palmas, e `requestCommute()` manda ele para a água ou para a margem na hora.
