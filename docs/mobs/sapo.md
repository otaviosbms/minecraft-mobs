# Sapo

| | |
|---|---|
| ID | `minecraft:frog` (animal do jogo, [adaptado](../projeto/animais-vanilla.md)) |
| Nome | Frog / Sapo (nomes do jogo) |
| Inspiração | Sapo |
| Categoria | `CREATURE` |
| Classe base | `Frog` → `Animal` (vanilla), com `FrogMixin` implementando `ModCreature` |
| Temperamento | Passivo, come slimes e cubos de magma pequenos, como no jogo |
| Adaptado em | 0.1.0 |

O sapo do jogo, com tudo o que ele já tem (modelo, animações, sons, as cores por bioma, a língua, IA, ovas, loot e spawn), mais os sistemas globais do mod: sexo, variantes de pele, barra de informações, regeneração e sono. Também ficou **bem menor**, numa escala realista. Todo sapo do mundo é afetado, inclusive os de mundos antigos.

## Arquivos

| O quê | Onde |
|---|---|
| Adaptação (lista e escala) | `mob/frog/FrogAdaptation.java` |
| Sono (IA de Brain) | `mob/frog/FrogSleep.java` |
| Mixins | `mixin/FrogMixin.java`, `TadpoleMixin.java` |
| Modelo (vanilla + pálpebras) | `client/mob/frog/ModFrogModel.java` |
| Renderer e render state | `client/mob/frog/ModFrogRenderer.java`, `ModFrogRenderState.java` |
| Registro cliente e texturas | `client/mob/frog/FrogClient.java` |
| Texturas | Geradas em tempo real a partir de `frog_temperate.png`, `frog_warm.png` e `frog_cold.png` do jogo (veja [animais vanilla](../projeto/animais-vanilla.md#texturas-geradas-em-tempo-real)) |

## Tamanho

A escala base é **0,35** (`FrogAdaptation.SCALE`), aplicada pelo atributo `minecraft:scale`, então modelo e hitbox encolhem juntos.

| | Largura × altura (blocos) | Comprimento do modelo |
|---|---|---|
| Fêmea | 0.175 × 0.175 | Cerca de 0,2 bloco |
| Macho (15% maior) | 0.2 × 0.2 | Cerca de 0,23 bloco |
| Sapo do jogo, para comparar | 0.5 × 0.5 | Cerca de 0,55 bloco |

Com 1 bloco = 1 metro, o sapo ficou com cerca de 20 cm, o dobro de um sapo real. É o mesmo critério do [suricato](suricato.md): do tamanho exato, seria quase impossível de ver e de acertar.

A escala é aplicada de novo ao carregar o mundo, para os sapos salvos antes do mod também encolherem.

**Girinos** encolhem com a mesma escala (`TadpoleMixin`). Do tamanho original, um sapo sairia menor que o próprio girino. Fora o tamanho, eles continuam iguais aos do jogo: sem sexo nem variante até virarem sapos.

Só o tamanho muda. A velocidade e o pulo são os do jogo, então, para o tamanho dele, o sapo anda e pula proporcionalmente mais longe. Os slimes e cubos de magma que ele come também continuam do tamanho normal.

## Atributos

Os do jogo (`Frog.createAttributes()`), mais a escala acima:

| Atributo | Valor | Observação |
|---|---|---|
| Vida máxima | 10 | |
| Velocidade de movimento | 1.0 | Valor-base da IA do jogo |
| Dano de ataque | 10 | Só no golpe da língua |
| Altura de passo | 1.0 | |
| Escala | 0.35 fêmea / 0.4025 macho | Base do sapo + bônus de macho do `ModCreature` |

## Comportamento e IA

A IA é a do jogo (`FrogAi`, Brain):
- anda, nada, pula longe e coaxa;
- come slimes e cubos de magma pequenos com a língua;
- bota ovas na água depois de acasalar.

O mod só acrescenta o sono e faz a fêmea ser quem bota as ovas.

## Reprodução

| | |
|---|---|
| Comida (tag do jogo `minecraft:frog_food`) | Bola de slime |
| Quem pode acasalar | Somente macho + fêmea |
| Quem bota as ovas | Sempre a **fêmea**. No jogo, é qualquer um dos dois |
| Ovas e girinos | Como no jogo |
| Cor | Do bioma onde o girino vira sapo, como no jogo |

**A variante de pele não é herdada.** A cria nasce de um bloco de ovas, depois vira girino e só então sapo, e nessa cadeia nada guarda quem são os pais. Ao virar sapo, ele recebe sexo aleatório e o sorteio normal de variante (98% normal, 1% albino, 1% melânico), mesmo com pais albinos. É o único animal do mod assim.

## Regeneração

Usa o sistema global de [regeneração](../projeto/regeneracao.md). O sapo do jogo não tem cura própria.

| | |
|---|---|
| Por tempo | 10 / 120 = 0,083 por segundo (vida cheia em 2 min) |
| Começa | 10 s depois do último dano, e só fora de combate |
| Comida | Cada bola de slime cura 10% da vida (1) quando ferido; com a vida cheia funciona como no jogo |

## Sono

Segue o [sono](../projeto/sono.md) global (mesmo horário, mesmos motivos para acordar). A pose é quase a normal, porque o sapo já fica agachado.

| O quê | Como |
|---|---|
| Deitar | Fica onde está e abaixa um pouco a cabeça (sem rolar: `applySleepPose` vazio no renderer) |
| Olhos | Uma pálpebra cobre cada olho saltado |
| IA | O Brain do jogo não roda enquanto ele dorme, então ele não anda, não pula e não coaxa. Continua de onde parou ao acordar |
| Silêncio | Sem coaxar; ronca baixinho |
| Na água | Não dorme, como os outros animais |

## Sexo e variantes

| | Fêmea | Macho |
|---|---|---|
| Tamanho | 100% | 115% |
| Diferenças visuais | Nenhuma além do tamanho | |

| Variante | Chance | Textura | Visual |
|---|---|---|---|
| Normal | 98% | `mobmod:textures/entity/frog/frog_temperate.png`, `frog_warm.png`, `frog_cold.png` | Cores do jogo: laranja, verde ou cinza, conforme o bioma |
| Albino | 1% | `..._albino.png` | Creme claro, olhos vermelhos |
| Melânico | 1% | `..._melanistic.png` | Marrom escuro |

As variantes raras usam as cores globais dos animais adaptados, então as três cores de bioma ficam iguais quando o sapo é albino ou melânico. Um sapo com uma cor nova de um data pack mantém a textura dele, sem variantes geradas.

## Spawn natural, drops e sons

Os do jogo: nasce em pântanos e manguezais, não solta item e usa os sons de sapo do jogo.

## Modelo e animações

O modelo e as animações (andar, nadar, pular, coaxar, língua) são os do jogo. O mod acrescenta só as pálpebras, filhas de cada olho:

| Parte | Tamanho | UV |
|---|---|---|
| Pálpebra (x2) | 3x2x3, a mesma caixa do olho, 0,05 maior | (26, 0), a mesma para as duas |

## Comandos úteis

```
/summon minecraft:frog
/summon minecraft:frog ~ ~ ~ {variant:"minecraft:cold",SkinVariant:"albino",Sex:"female"}
/summon minecraft:tadpole
/time set night
```

## Testes automáticos

Coberto pelos gametests genéricos (nasce e sobrevive, macho maior, só macho + fêmea, regeneração, cura por comida e sono). O teste de herança dos genéricos chama `getBreedOffspring` direto, sem passar pelas ovas, então não contradiz o aviso acima. Testes específicos:

| Teste | O que verifica |
|---|---|
| `frogsAndTadpolesAreSmall` | A hitbox da fêmea e a do macho ficam pequenas, e o girino tem a mesma escala do sapo |
| `frogStaysPutWhileAsleep` | Dormindo, o sapo não se move nem acorda sozinho |
| `femaleFrogLaysTheEggs` | É a fêmea que fica com as ovas, mesmo quando o macho inicia |
