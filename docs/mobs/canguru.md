# Canguru

| | |
|---|---|
| ID | `mobmod:kangaroo` |
| Nome | Kangaroo / Canguru |
| Inspiração | Canguru-vermelho (*Osphranter rufus*) |
| Categoria | `CREATURE` (animal passivo, conta no limite de animais) |
| Classe base | `ModAnimal` → `Animal` |
| Temperamento | Neutro: só os machos adultos lutam, fêmeas e filhotes fogem |
| Adicionado em | 0.1.0 |

![Variantes do canguru](../imagens/canguru-variantes.png)

Um herbívoro das savanas que vive em grupos e segue os hábitos dos cangurus de verdade. Ele se move sempre aos pulos, com as duas patas de trás juntas. De vez em quando para, fica em pé apoiado nas patas e na cauda e vigia o lugar, encarando o jogador que estiver por perto. Quando um canguru do grupo é ferido, os machos adultos por perto partem para cima do agressor, se apoiam na cauda e dão um coice com as duas patas que joga o alvo longe. Fêmeas e filhotes nunca lutam: fogem aos pulos. A fêmea adulta tem a bolsa na barriga.

## Arquivos

| O quê | Onde |
|---|---|
| Definição (tamanho, spawn, comida, loot, nome) | [`mob/kangaroo/KangarooMob.java`](../../src/main/java/com/otavi/mobmod/mob/kangaroo/KangarooMob.java) |
| Entidade (atributos, IA, pulos, defesa do grupo, coice, sons) | [`mob/kangaroo/Kangaroo.java`](../../src/main/java/com/otavi/mobmod/mob/kangaroo/Kangaroo.java) |
| Vigia em pé | [`mob/kangaroo/KangarooWatchGoal.java`](../../src/main/java/com/otavi/mobmod/mob/kangaroo/KangarooWatchGoal.java) |
| Modelo e animações | [`client/mob/kangaroo/KangarooModel.java`](../../src/client/java/com/otavi/mobmod/client/mob/kangaroo/KangarooModel.java) |
| Renderer e render state | [`KangarooRenderer.java`](../../src/client/java/com/otavi/mobmod/client/mob/kangaroo/KangarooRenderer.java), [`KangarooRenderState.java`](../../src/client/java/com/otavi/mobmod/client/mob/kangaroo/KangarooRenderState.java) |
| Registro cliente (camadas e renderer) | [`KangarooClient.java`](../../src/client/java/com/otavi/mobmod/client/mob/kangaroo/KangarooClient.java) |
| Texturas | `src/client/resources/assets/mobmod/textures/entity/kangaroo/` |
| Gerador das texturas e do ovo | [`tools/textures/KangarooTexture.java`](../../tools/textures/KangarooTexture.java) |
| Imagem das variantes | [`tools/render/KangarooRender.java`](../../tools/render/KangarooRender.java) (gera `docs/imagens/canguru-variantes.png`) |
| JSON gerados (lang, loot, tag, modelo do ovo) | `src/main/generated/` (via `./gradlew runDatagen`) |
| Testes do canguru | [`gametest/MobGameTests.java`](../../src/main/java/com/otavi/mobmod/gametest/MobGameTests.java), seção `KANGAROO` |

## Atributos

| Atributo | Valor | Observação |
|---|---|---|
| Vida máxima | 20 | 10 corações (vaca: 10) |
| Velocidade de movimento | 0.3 | Os goals multiplicam esse valor: passeia a 1.0×, ataca a 1.4× e foge a 1.8× |
| Dano de ataque | 5 | 2,5 corações por coice, antes da armadura |
| Knockback do ataque | 1.5 | O coice empurra o alvo para longe |
| Alcance de perseguição | 16 | Também é o raio em que um canguru ferido chama os machos |
| Escala | 1.0 fêmea / 1.3 macho | `maleScaleBonus()` sobrescrito para 30%: o macho real é bem maior que a fêmea |

Os demais atributos vêm de `Animal.createAnimalAttributes()`, com os valores padrão do jogo.

## Tamanho e hitbox

| | Largura × altura (blocos) | Altura dos olhos |
|---|---|---|
| Fêmea adulta | 0.8 × 1.25 | 1.05 |
| Macho adulto | 1.04 × 1.625 | 1.365 |
| Filhote fêmea | 0.4 × 0.625 | 0.525 |
| Filhote macho | 0.52 × 0.8125 | 0.6825 |

A altura é a da postura agachada da referência, com a cabeça pouco acima das costas; em pé para vigiar, a cabeça sobe acima da hitbox, como a de um canguru real (a fêmea do canguru-vermelho tem cerca de 1 m de altura). O filhote usa a escala de idade vanilla (0.5), que multiplica a escala de sexo. A distância de rastreamento do cliente é de 10 chunks (`clientTrackingRange(10)`).

## Comportamento e IA

### Goals (por prioridade, menor = mais importante)

| Prioridade | Goal | Detalhes |
|---|---|---|
| 0 | `FloatGoal` | Nada para não afundar |
| 1 | `AdultMeleeAttackGoal` | Só machos adultos (`canFight()`). Persegue o alvo a 1.4× a velocidade e continua mesmo sem vê-lo |
| 1 | `PanicGoal` | Só fêmeas e filhotes. Ao levar dano, fogem aos pulos a 1.8× a velocidade |
| 2 | `SleepGoal` | Adicionado por `ModAnimal`: dorme à noite |
| 2 | `BreedGoal` | Procura parceiro em love mode (1.0×) |
| 3 | `TemptGoal` | Segue o jogador segurando trigo, grama ou samambaia (1.1×). Não se assusta com movimentos bruscos |
| 4 | `FollowParentGoal` | Filhotes seguem um adulto (1.1×) |
| 5 | `KangarooWatchGoal` | Para, fica em pé e vigia (veja abaixo) |
| 6 | `WaterAvoidingRandomStrollGoal` | Passeia aos pulos (1.0×), evitando a água |
| 7 | `LookAtPlayerGoal` | Olha para jogadores a até 8 blocos |
| 8 | `RandomLookAroundGoal` | Olha ao redor quando está parado |

### Alvos

| Prioridade | Goal | Detalhes |
|---|---|---|
| 1 | `HurtByTargetGoal` com `setAlertOthers()` | Quem fere um canguru vira alvo dele e dos outros cangurus a até 16 blocos (o alcance de perseguição) |

`Kangaroo.setTarget` é sobrescrito: fêmeas e filhotes nunca aceitam um alvo. Assim, quando qualquer canguru é ferido (até uma fêmea ou um filhote), quem responde ao chamado são só os machos adultos. Um alvo acorda o canguru, porque um animal com alvo não pode dormir.

### O grupo

O grupo são os outros cangurus a até **16 blocos**. Não existe um líder: qualquer grupo de cangurus próximos age junto.

| Situação | O que acontece | Como cangurus reais fazem |
|---|---|---|
| Um canguru é ferido (macho, fêmea ou filhote) | **Todos os machos adultos** por perto atacam o agressor, mesmo os que estavam dormindo. Fêmeas e filhotes não lutam: fogem | Os machos grandes enfrentam ameaças com chutes; fêmeas e filhotes fogem aos saltos |
| Um macho alcança o alvo | Se inclina para trás, apoiado na cauda, e dá um **coice com as duas patas**, que empurra o alvo para longe | O coice com as duas patas, apoiado na cauda, é a arma do canguru |
| Está em movimento | Anda sempre **aos pulos**, com as duas patas juntas | Em velocidade, o canguru só se move saltando |
| De vez em quando, ou com um jogador por perto | **Fica em pé** apoiado nas patas e na cauda e vigia | Cangurus se levantam para observar o que se aproxima |

Jogadores no criativo ou espectador não são atacados (o `HurtByTargetGoal` do jogo os ignora).

### Pulos

Todo movimento é feito aos pulos. Enquanto anda (no chão, fora da água, com um caminho a seguir e algum impulso para a frente), ele pula de novo assim que pousa; o intervalo mínimo do jogo entre pulos (10 ticks) marca o ritmo. No ar, `getFlyingSpeed()` devolve 26% da velocidade de chão (`HOP_AIR_CONTROL`), o bastante para manter a velocidade de um pulo para o outro. A altura do pulo é a padrão do jogo (pouco mais de 1 bloco), então ele também sobe degraus de 1 bloco pulando.

### Vigia em pé

| | |
|---|---|
| Quando | Em média a cada 25 s sozinho, e a cada 5 s com um jogador a até 12 blocos |
| Duração | 4 a 10 s |
| O que faz | Para, fica em pé e encara o jogador mais próximo; sem ninguém por perto, vira a cabeça para um lado e outro a cada 1 a 2,5 s, mexendo as orelhas |
| Quando para | Qualquer goal mais importante (fugir, lutar, comida, reprodução, sono), água, laço ou love mode o fazem voltar a se agachar |
| Sincronização | O estado em pé é sincronizado (`DATA_STANDING`) e suavizado no cliente |

### Ataque

- Corpo a corpo com 5 de dano e knockback 1.5, perseguindo o alvo a 1.4× a velocidade.
- A cada golpe que acerta, toca `entity.goat.ram_impact` e dispara a animação de coice, que dura 14 ticks (0,7 s) e é sincronizada pelo evento de entidade `4`.

## Sono

Usa o sistema global de [sono](../projeto/sono.md), com o `SleepGoal` padrão:

| | |
|---|---|
| Quando dorme | À noite, como os outros animais |
| Como começa | Cada canguru deita num momento aleatório depois que escurece (em média 5 s) |
| Quando acorda | De manhã. Ser ferido, ganhar um alvo (o grupo chamando os machos), água, laço ou love mode o acordam na hora |
| Pose | Deitado de lado, como os cangurus reais (pose padrão do `ModMobRenderer`): pernas de trás esticadas para a frente, braços soltos, cauda reta no chão, orelhas deitadas para trás, olhos fechados e o flanco subindo e descendo com a respiração |

## Reprodução

Usa o sistema global de [genética](../projeto/genetica.md):

| | |
|---|---|
| Comida (tag `mobmod:kangaroo_food`) | Trigo, grama e samambaia |
| Quem pode acasalar | Somente macho + fêmea |
| Love mode, cooldown e XP | Iguais aos animais vanilla |
| Filhote | Sexo 50/50 e variante herdada de um dos pais (1% de mutação para cada variante) |
| Crescimento | Igual aos animais vanilla. A comida acelera o crescimento do filhote |

A mesma comida atrai o canguru (`TemptGoal`) e é usada em `isFood`.

## Regeneração

Usa o sistema global de [regeneração](../projeto/regeneracao.md):

| | |
|---|---|
| Por tempo | 0,17 por segundo, vida cheia em 2 min |
| Começa | 10 s depois do último dano, e só fora de combate (sem alvo) |
| Comida | Cada item da comida cura 2 de vida (1 coração), sem entrar em love mode (com a vida cheia, serve para reproduzir) |

## Sexo e variantes

| | Fêmea | Macho |
|---|---|---|
| Tamanho | 100% | 130% (hitbox e modelo) |
| Visual | Bolsa na barriga (só a adulta) | Sem bolsa, bem maior |
| Comportamento | Foge quando o grupo é atacado | Defende o grupo com coices |
| Símbolo na barra | ♀ rosa | ♂ azul |

| Variante | Chance no spawn | Textura | Visual |
|---|---|---|---|
| Normal | 98% | `kangaroo.png` | Pelo castanho-areia, garganta, barriga, canelas e pés creme, dedos e garras cinza-escuros, nariz e olhos pretos, orelhas com o interior castanho-avermelhado |
| Albino | 1% | `kangaroo_albino.png` | Pelo branco, pele, nariz, dedos e orelhas rosados, olhos vermelhos |
| Melânico | 1% | `kangaroo_melanistic.png` | Pelo marrom quase preto, barriga um pouco mais clara |

Sexo e variante são salvos no NBT (`Sex`, `SkinVariant`) e aparecem na barra de informações acima do canguru (nome, variante rara, sexo e vida), a até 16 blocos.

## Spawn natural

| | |
|---|---|
| Biomas | Tag `#minecraft:is_savanna` (savana, planalto de savana, savana fustigada pelo vento e biomas de outros mods que usem a tag) |
| Peso | 6 |
| Tamanho do grupo | 2 a 5 |
| Posicionamento | No chão (`ON_GROUND`), heightmap `MOTION_BLOCKING_NO_LEAVES` |
| Regras | `Animal.checkAnimalSpawnRules`: precisa de bloco de grama embaixo e luz suficiente, como os animais vanilla |

As savanas também têm elefantes, leões e tatus. As leoas não caçam cangurus.

## Drops

| Item | Quantidade | Pilhagem (Looting) |
|---|---|---|
| Couro | 0 a 2 | +0 a 1 por nível |

Tabela gerada: `data/mobmod/loot_table/entities/kangaroo.json`. Também solta a XP padrão de animal ao ser morto por um jogador.

## Sons

Emprestados da cabra e do coelho, com o tom da voz em **0.7×** (grunhidos graves):

| Evento | Som | Detalhe |
|---|---|---|
| Ambiente | `entity.goat.ambient` | A cada 300 ticks (15 s) em média |
| Pulo | `entity.rabbit.jump` | A cada pulo, volume 0.4, grave |
| Ataque | `entity.goat.ram_impact` | Só quando o coice acerta |
| Dano | `entity.goat.hurt` | |
| Morte | `entity.goat.death` | |
| Passos | `entity.goat.step` | Volume 0.15 |
| Dormindo | Ronco de `ModCreature` (`entity.fox.sleep`) | Sem chamados de ambiente enquanto dorme |

## Modelo

Feito em código Java, sem Blockbench nem GeckoLib. Como no leão, a geometria é construída em **detalhe dobrado** (pixels de meio tamanho) e reduzida à metade (`ADULT_SCALE = 0.5`), para o rosto caber em detalhe. Textura de 128×128. Cabeça, braços, bolsa e cauda são filhos do corpo, então acompanham a inclinação dele (no pulo, na vigia e no coice); as pernas de trás ficam na raiz e sustentam o peso. Medidas em pixels detalhados (divida por 2 para pixels normais; 32 = 1 bloco), para a fêmea adulta:

| Parte | Tamanho (L × A × C) | Observação |
|---|---|---|
| Quadril | 16 × 18 × 20 | Grande, atrás; o pivô do corpo fica nele |
| Peito | 12 × 15 × 16 | Mais estreito e mais baixo que o quadril |
| Garganta | 8 × 15 × 8 | Frente creme, sobe do peito até a cabeça |
| Bolsa | 11 × 5 × 12 | Só fêmeas adultas; um volume na barriga com a fenda da abertura |
| Cabeça | 9 × 8 × 10 | Pequena, em cima da garganta |
| Focinho | 6 × 4 × 6 | Comprido, com o nariz escuro na ponta |
| Orelhas (2) | 3 × 9 × 2 | Altas, inclinadas um pouco para fora e para trás |
| Braços (2) | 4 × 13 × 4 | Curtos, pendurados na frente do peito, com as mãos escuras |
| Coxas (2) | 5 × 14 × 12 | Fortes, nas laterais do quadril |
| Canelas (2) | 4 × 10 × 4 | Finas, descendo até o calcanhar |
| Pés (2) | 5 × 4 × 18 | Compridos, deitados no chão, com os dedos escuros para a frente |
| Cauda | 7×7×16 → 5×5×18 | Grossa na base, baixa no quadril, afinando em dois segmentos |
| Pálpebras (2) | 0 × 2 × 3 | Nas laterais da cabeça, sobre os olhos pintados, só enquanto dorme |

O filhote é o mesmo modelo reduzido mais uma vez à metade, com a cabeça 40% maior (filhotes têm cabeça grande) e sem bolsa.

O layout UV de cada peça está documentado no topo de `tools/textures/KangarooTexture.java`.

## Texturas

Geradas por `tools/textures/KangarooTexture.java`, no mesmo estilo dos outros mobs (ruído em duas camadas, topo mais claro e base mais escura):

| Parte | Detalhes |
|---|---|
| Pelo | Castanho-areia com grão fino de pelos curtos, uma linha mais escura ao longo da espinha, ombros e quadril mais claros (músculos) |
| Barriga | Creme por baixo, subindo pelas laterais com borda ondulada; garganta e peito creme; bolsa creme com a fenda escura da abertura |
| Olhos | Pretos com um brilho, nas laterais da cabeça, com uma sombra em cima e um anel claro embaixo |
| Rosto | Testa mais clara, cara creme em volta do focinho, bochechas creme e uma linha escura atrás da mandíbula |
| Focinho | Ponte do nariz mais clara, nariz largo com duas narinas, linha até a boca e lábio creme |
| Orelhas | Interior castanho-avermelhado com borda de pelo, mais escuro na base; pontas mais escuras |
| Pernas | Coxas com o músculo mais claro do lado de fora; canelas e pés creme acinzentados, calcanhar mais escuro |
| Pés e mãos | Dedos e garras cinza-escuros, com as linhas entre os dedos; sola escura |
| Cauda | Mais escura em cima e creme embaixo; a ponta escurece até o fim |

O ovo é desenhado como um mapa de pixels: o rosto de frente com as orelhas altas, com fundo transparente.

Para regerar as texturas:

```bash
java tools/textures/KangarooTexture.java src/client/resources/assets/mobmod/textures
```

Para regerar a imagem das variantes:

```bash
./gradlew renderMob -Pmob=Kangaroo
```

## Animações

Todas procedurais, calculadas em `KangarooModel.setupAnim`:

| Animação | Como funciona |
|---|---|
| Cabeça | Acompanha o olhar, até 60° para os lados, e fica nivelada qualquer que seja a inclinação do corpo |
| Pulo | As duas pernas juntas: esticadas para trás na subida, trazidas para a frente na descida; o corpo inclina um pouco, os braços se recolhem, a cauda fica esticada para equilibrar e as orelhas vão para trás |
| Orelhas | Cada uma gira sozinha de vez em quando, no seu ritmo; mais rápido durante a vigia |
| Cauda | Balança de leve de um lado para o outro |
| Vigia | O corpo se ergue quase na vertical sobre o quadril, os braços na frente do peito, a cauda apoiada no chão como uma terceira perna |
| Ataque | O coice: corpo inclinado para trás, as duas pernas chutando para a frente e os braços para cima (0,7 s) |
| Sono | Deitado de lado, pernas e braços soltos, cauda reta, orelhas deitadas, olhos fechados e o flanco respirando devagar |

## Itens e creative

| | |
|---|---|
| Ovo gerador | `mobmod:kangaroo_spawn_egg` ("Kangaroo Spawn Egg" / "Ovo Gerador de Canguru") |
| Aba criativa | Spawn Eggs, logo depois do ovo de Golem de Ferro |
| Textura do ovo | `textures/item/kangaroo_spawn_egg.png`: o rosto de frente com as orelhas altas, com fundo transparente |

## Traduções

| Chave | en_us | pt_br |
|---|---|---|
| `entity.mobmod.kangaroo` | Kangaroo | Canguru |
| `item.mobmod.kangaroo_spawn_egg` | Kangaroo Spawn Egg | Ovo Gerador de Canguru |
| `tag.item.mobmod.kangaroo_food` | Food for Kangaroos | Comida para Cangurus |

## Comandos úteis

```
/summon mobmod:kangaroo
/summon mobmod:kangaroo ~ ~ ~ {Age:-24000}
/data merge entity @e[type=mobmod:kangaroo,limit=1,sort=nearest] {Sex:"male"}
/data merge entity @e[type=mobmod:kangaroo,limit=1,sort=nearest] {SkinVariant:"albino"}
/data get entity @e[type=mobmod:kangaroo,limit=1,sort=nearest]
```

`Age:-24000` cria um filhote. O `/summon` sorteia sexo e variante de novo, então use `/data merge` depois de invocar. Para ver o coice, invoque um macho e bata nele (ou numa fêmea perto dele) no modo sobrevivência.

## Testes automáticos

Coberto pelos gametests genéricos (`./gradlew runGameTestServer`), que percorrem todos os mobs:
- nasce e sobrevive;
- tem loot table;
- macho maior que fêmea;
- só macho + fêmea acasalam;
- dois pais albinos nunca têm filhote normal;
- regenera fora de combate, não regenera logo depois do dano, a comida cura;
- dorme e acorda quando é ferido.

E por testes do canguru:

| Teste | O que verifica |
|---|---|
| `kangarooMalesDefendTheMobAndFemalesDoNotFight` | Ferir uma fêmea faz o macho atacar o agressor, e as fêmeas não pegam alvo |
| `kangarooStandsUpToKeepWatch` | Ao vigiar, fica em pé por completo em menos de um segundo |
| `kangarooHopsWhenItMoves` | Andando, sai do chão a cada pulo |

A fuga das fêmeas, o coice contra jogadores e a vigia por sorteio não têm teste automático: verifique no jogo.
