# Nome do mob

> Modelo para a ficha de um mob. Copie para `docs/mobs/<nome-em-portugues>.md`, preencha **todas** as seções com os valores reais do código, na mesma ordem, e adicione o mob no [índice](README.md). Use [leao.md](leao.md) e [canguru.md](canguru.md) como exemplos completos. Uma seção só sai se não se aplicar ao mob (por exemplo, `Texturas` de um animal vanilla adaptado); comportamentos próprios ganham subseções em "Comportamento e IA". Apague este bloco ao terminar.
>
> Checklist da ficha:
> - a imagem das variantes em `docs/imagens/<nome-em-portugues>-variantes.png`, gerada do modelo real (veja [Imagem das variantes](#imagem-das-variantes) abaixo);
> - os testes rodando (`./gradlew runGameTestServer`) e listados no fim;
> - o mob nas tabelas do [README](../../README.md), do [índice](README.md), de [regeneração](../projeto/regeneracao.md), de [sono](../projeto/sono.md) (pose e pálpebras) e, se mudar algo de sexo ou variante, de [genética](../projeto/genetica.md); o gerador de texturas na tabela de [visão geral](../projeto/visao-geral.md).

| | |
|---|---|
| ID | `mobmod:<id>` |
| Nome | English / Português |
| Inspiração | Animal real (*nome científico*) |
| Categoria | `CREATURE` (animal passivo, conta no limite de animais) / ... |
| Classe base | `ModAnimal` → `Animal` |
| Temperamento | Passivo / Neutro / Hostil, e com quem |
| Adicionado em | versão |

![Variantes do <nome>](../imagens/<nome-em-portugues>-variantes.png)

Um parágrafo: o que o animal é, onde vive e o que faz de especial, ligado aos hábitos do animal real.

## Arquivos

| O quê | Onde |
|---|---|
| Definição (tamanho, spawn, comida, loot, nome) | `mob/<id>/<Nome>Mob.java` |
| Entidade (atributos, IA, ..., sons) | `mob/<id>/<Nome>.java` |
| Goals próprios | `mob/<id>/<Nome><Algo>Goal.java` |
| Modelo e animações | `client/mob/<id>/<Nome>Model.java` |
| Renderer e render state | `<Nome>Renderer.java`, `<Nome>RenderState.java` |
| Registro cliente (camadas e renderer) | `<Nome>Client.java` |
| Texturas | `src/client/resources/assets/mobmod/textures/entity/<id>/` |
| Gerador das texturas e do ovo | `tools/textures/<Nome>Texture.java` |
| Imagem das variantes | `tools/render/<Nome>Render.java` (gera `docs/imagens/<nome-em-portugues>-variantes.png`) |
| JSON gerados (lang, loot, tag, modelo do ovo) | `src/main/generated/` (via `./gradlew runDatagen`) |
| Testes do mob | `gametest/MobGameTests.java`, seção `<NOME>` |

Use links relativos para os arquivos (`[`mob/<id>/<Nome>.java`](../../src/main/java/com/otavi/mobmod/mob/<id>/<Nome>.java)`).

## Atributos

| Atributo | Valor | Observação |
|---|---|---|
| Vida máxima | | Em corações, comparado a um animal vanilla |
| Velocidade de movimento | | Multiplicadores dos goals (passeio, ataque, fuga) |
| Dano de ataque | | Em corações por golpe |
| Outros | | |
| Escala | 1.0 fêmea / 1.15 macho | Bônus de macho de `ModAnimal`, ou o valor de `maleScaleBonus()` e por quê |

Os demais atributos vêm de `Animal.createAnimalAttributes()`, com os valores padrão do jogo.

## Tamanho e hitbox

| | Largura × altura (blocos) | Altura dos olhos |
|---|---|---|
| Fêmea adulta | | |
| Macho adulto | | |
| Filhote fêmea | | |
| Filhote macho | | |

Comparação com o tamanho do animal real. O filhote usa a escala de idade vanilla (0.5), que multiplica a escala de sexo. Distância de rastreamento do cliente, se mudada.

## Comportamento e IA

### Goals (por prioridade, menor = mais importante)

| Prioridade | Goal | Detalhes |
|---|---|---|
| 0 | `FloatGoal` | Nada para não afundar |
| 2 | `SleepGoal` | Adicionado por `ModAnimal`: dorme à noite |

### Alvos

| Prioridade | Goal | Detalhes |
|---|---|---|
| 1 | | |

### Comportamentos próprios

Uma subseção para cada comportamento especial (o bando, a toca, os pulos...). Quando o comportamento imita o animal real, use uma tabela "Situação | O que acontece | Como <animais> reais fazem".

### Ataque

- Dano, velocidade da perseguição e o que acontece a cada golpe (som, animação, duração, evento de entidade).

## Sono

Usa o sistema global de [sono](../projeto/sono.md):

| | |
|---|---|
| Quando dorme | |
| Como começa | |
| Quando acorda | |
| Pose | |

## Reprodução

Usa o sistema global de [genética](../projeto/genetica.md):

| | |
|---|---|
| Comida (tag `mobmod:<id>_food`) | |
| Quem pode acasalar | Somente macho + fêmea |
| Love mode, cooldown e XP | Iguais aos animais vanilla |
| Filhote | Sexo 50/50 e variante herdada de um dos pais (1% de mutação para cada variante) |
| Crescimento | Igual aos animais vanilla. A comida acelera o crescimento do filhote |

## Regeneração

Usa o sistema global de [regeneração](../projeto/regeneracao.md) (vida máxima / 120 por segundo, a não ser que o mob sobrescreva `regenFullHealthSeconds()`):

| | |
|---|---|
| Por tempo | |
| Começa | 10 s depois do último dano, e só fora de combate (sem alvo) |
| Comida | Cada item da comida cura 10% da vida, sem entrar em love mode (com a vida cheia, serve para reproduzir) |

## Sexo e variantes

| | Fêmea | Macho |
|---|---|---|
| Tamanho | 100% | 115% (hitbox e modelo) |
| Visual | | |
| Comportamento | | |
| Símbolo na barra | ♀ rosa | ♂ azul |

| Variante | Chance no spawn | Textura | Visual |
|---|---|---|---|
| Normal | 98% | `<id>.png` | |
| Albino | 1% | `<id>_albino.png` | |
| Melânico | 1% | `<id>_melanistic.png` | |

Sexo e variante são salvos no NBT (`Sex`, `SkinVariant`) e aparecem na barra de informações acima do animal (nome, variante rara, sexo e vida), a até 16 blocos.

## Spawn natural

| | |
|---|---|
| Biomas | Tag e os biomas que ela inclui |
| Peso | |
| Tamanho do grupo | |
| Posicionamento | No chão (`ON_GROUND`), heightmap `MOTION_BLOCKING_NO_LEAVES` |
| Regras | |

Com quem divide os biomas, e se algum mob do mod o caça.

## Drops

| Item | Quantidade | Pilhagem (Looting) |
|---|---|---|
| | | |

Tabela gerada: `data/mobmod/loot_table/entities/<id>.json`. Também solta a XP padrão de animal ao ser morto por um jogador.

## Sons

De onde vêm os sons e o tom da voz:

| Evento | Som | Detalhe |
|---|---|---|
| Ambiente | | Intervalo médio |
| Ataque | | |
| Dano | | |
| Morte | | |
| Passos | | |
| Dormindo | Ronco de `ModCreature` (`entity.fox.sleep`) | Sem chamados de ambiente enquanto dorme |

## Modelo

Feito em código Java, sem Blockbench nem GeckoLib. Escala da geometria (normal ou em detalhe), tamanho da textura e como as partes se ligam. Medidas para a fêmea adulta:

| Parte | Tamanho (L × A × C) | Observação |
|---|---|---|
| | | |

Como é o filhote. O layout UV de cada peça está documentado no topo de `tools/textures/<Nome>Texture.java`.

## Texturas

Geradas por `tools/textures/<Nome>Texture.java`, no mesmo estilo dos outros mobs:

| Parte | Detalhes |
|---|---|
| | |

Como é o ovo. Para regerar as texturas e a imagem das variantes:

```bash
java tools/textures/<Nome>Texture.java src/client/resources/assets/mobmod/textures
```

```bash
./gradlew renderMob -Pmob=<Nome>
```

### Imagem das variantes

> Instruções para o autor (apague esta subseção na ficha). A imagem do topo é desenhada do modelo e das texturas reais por `tools/render/MobRender.java`, no mesmo formato para todos os mobs: fundo branco, chão em grade, um quadro por pose com o nome embaixo, todos na mesma escala. Crie `tools/render/<Nome>Render.java` copiando [`KangarooRender.java`](../../tools/render/KangarooRender.java) e liste os quadros: **fêmea, macho, as poses que mostram o comportamento próprio do mob (em pé, rugindo...), filhote, albino e melânico**. Depois rode `./gradlew renderMob -Pmob=<Nome>`, que grava `docs/imagens/<nome-em-portugues>-variantes.png`.

## Animações

Todas procedurais, calculadas em `<Nome>Model.setupAnim`:

| Animação | Como funciona |
|---|---|
| Cabeça | |
| Caminhada | |
| Ataque | |
| Sono | |

## Itens e creative

| | |
|---|---|
| Ovo gerador | `mobmod:<id>_spawn_egg` ("<Name> Spawn Egg" / "Ovo Gerador de <Nome>") |
| Aba criativa | Spawn Eggs, logo depois do ovo de ... |
| Textura do ovo | `textures/item/<id>_spawn_egg.png`: o que mostra, com fundo transparente |

## Traduções

| Chave | en_us | pt_br |
|---|---|---|
| `entity.mobmod.<id>` | | |
| `item.mobmod.<id>_spawn_egg` | | |
| `tag.item.mobmod.<id>_food` | | |

## Comandos úteis

```
/summon mobmod:<id>
/summon mobmod:<id> ~ ~ ~ {Age:-24000}
/data merge entity @e[type=mobmod:<id>,limit=1,sort=nearest] {Sex:"male"}
/data merge entity @e[type=mobmod:<id>,limit=1,sort=nearest] {SkinVariant:"albino"}
/data get entity @e[type=mobmod:<id>,limit=1,sort=nearest]
```

`Age:-24000` cria um filhote. O `/summon` sorteia sexo e variante de novo, então use `/data merge` depois de invocar. Explique como ver os comportamentos próprios.

## Testes automáticos

Coberto pelos gametests genéricos (`./gradlew runGameTestServer`), que percorrem todos os mobs:
- nasce e sobrevive;
- tem loot table;
- macho maior que fêmea;
- só macho + fêmea acasalam;
- dois pais albinos nunca têm filhote normal;
- regenera fora de combate, não regenera logo depois do dano, a comida cura;
- dorme e acorda quando é ferido.

E por testes do mob:

| Teste | O que verifica |
|---|---|
| | |

O que não tem teste automático e precisa ser verificado no jogo.
