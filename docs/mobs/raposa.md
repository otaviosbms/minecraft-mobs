# Raposa

| | |
|---|---|
| ID | `minecraft:fox` (animal do jogo, [adaptado](../projeto/animais-vanilla.md)) |
| Nome | Fox / Raposa (nomes do jogo) |
| Inspiração | Raposa-vermelha e raposa-do-ártico |
| Categoria | `CREATURE` |
| Classe base | `Fox` → `Animal` (vanilla), com `FoxMixin` implementando `ModCreature` |
| Temperamento | Foge de jogadores e caça animais pequenos, como no jogo |
| Adaptado em | 0.1.0 |

A raposa do jogo, com tudo o que ela já tem (modelo, animações, sons, as pelagens vermelha e ártica, o bote, o item na boca, a confiança em quem a criou, IA, loot e spawn), mais os sistemas globais do mod: sexo, variantes de pele, barra de informações, regeneração e sono visível. Toda raposa do mundo é afetada, inclusive as de mundos antigos.

É a **única exceção ao horário de sono do mod**: continua dormindo de dia, na sombra, como no jogo.

## Arquivos

| O quê | Onde |
|---|---|
| Adaptação (lista) | `mob/fox/FoxAdaptation.java` |
| Mixin | `mixin/FoxMixin.java` |
| Renderer e render state | `client/mob/fox/ModFoxRenderer.java`, `ModFoxRenderState.java` |
| Registro cliente e texturas | `client/mob/fox/FoxClient.java` |
| Texturas | Geradas em tempo real a partir das 8 texturas `minecraft:textures/entity/fox/` (veja [animais vanilla](../projeto/animais-vanilla.md#texturas-geradas-em-tempo-real)) |

Não há modelo próprio: o renderer usa `AdultFoxModel` e `BabyFoxModel` do jogo, sem alteração.

## Atributos

Os do jogo (`Fox.createAttributes()`):

| Atributo | Valor | Observação |
|---|---|---|
| Vida máxima | 10 | |
| Velocidade de movimento | 0.3 | |
| Dano de ataque | 2 | |
| Altura de queda segura | 5 | |
| Alcance de perseguição | 32 | |
| Escala | 1.0 fêmea / 1.15 macho | Bônus de macho do `ModCreature` |

## Comportamento e IA

A IA é a do jogo (goals):
- foge de jogadores que não estejam agachados, além de lobos e ursos-polares;
- caça galinhas, coelhos, peixes e filhotes de tartaruga, com o bote;
- pega itens do chão, carrega na boca e come o que for comida;
- come bagas direto do arbusto;
- confia em quem a criou e a defende.

O mod não muda nada disso.

## Reprodução

| | |
|---|---|
| Comida (tag do jogo `minecraft:fox_food`) | Bagas doces e bagas brilhantes |
| Quem pode acasalar | Somente macho + fêmea |
| Filhote | Sexo 50/50 e variante de pele herdada. A pelagem vermelha ou ártica segue a regra do jogo, separada da variante |

## Regeneração

Usa o sistema global de [regeneração](../projeto/regeneracao.md).

| | |
|---|---|
| Por tempo | 10 / 120 = 0,083 por segundo (vida cheia em 2 min) |
| Começa | 10 s depois do último dano, e só fora de combate |
| Comida | Cada baga dada na mão cura 10% da vida (1) quando ferida; com a vida cheia funciona como no jogo |

A cura do jogo ao comer o item que carrega na boca continua existindo, além da regeneração do mod.

## Sono

Quem decide é a IA do jogo (`Fox$SleepGoal` e `SeekShelterGoal`). O mod só acrescenta o "z Z z" da barra, o ronco e as regras para acordar.

| O quê | Como |
|---|---|
| Quando dorme | **De dia, na sombra**: sem ver o céu, sem trovão, sem nada que a alerte por perto. Se estiver ao sol, procura sombra antes |
| Pose | A do jogo: enrolada no chão |
| Olhos | Fechados pela textura `fox_sleep` do jogo, então não há pálpebras no modelo |
| Barra | Mostra "z Z z", como nos outros animais |
| Silêncio | Só o ronco baixinho do mod, no lugar do som de sono do jogo |
| Acordar pelo jogo | Ao ganhar um alvo, cair na água, com trovão ou se outro goal a tirar do sono |
| Acordar pelo mod | Ao levar dano, ser presa numa guia, entrar em love mode ou passar a não poder dormir (`canSleep()`) |

O `FoxMixin` mantém os dois estados (`isSleeping` do jogo e `isAsleep` do mod) iguais a cada tick do servidor, em `mobmod$syncSleep`.

`fallAsleep()` faz a raposa dormir na hora, em qualquer lugar e horário, e o sono continua até algo a acordar. Só os testes usam: no jogo, ela sempre dorme pelo goal do jogo.

## Sexo e variantes

| | Fêmea | Macho |
|---|---|---|
| Tamanho | 100% | 115% |
| Diferenças visuais | Nenhuma além do tamanho | |

| Variante | Chance no spawn | Textura | Visual |
|---|---|---|---|
| Normal | 98% | `mobmod:textures/entity/fox/fox.png`, `fox_snow.png` | Cores do jogo: vermelha ou ártica |
| Albino | 1% | `mobmod:textures/entity/fox/fox_albino.png`, `fox_snow_albino.png` | Creme claro, olhos vermelhos |
| Melânico | 1% | `mobmod:textures/entity/fox/fox_melanistic.png`, `fox_snow_melanistic.png` | Marrom quase preto, um pouco mais escuro que o do camelo e o do tatu |

O albino usa as cores globais dos animais adaptados, e o melânico tem tons próprios (`FoxClient.MELANISTIC_DARK` e `MELANISTIC_LIGHT`). Nas duas variantes, uma raposa vermelha e uma ártica ficam iguais. O mesmo vale para as texturas de dormir (`fox_sleep`, `fox_snow_sleep`) e de filhote (`fox_baby`, `fox_sleep_baby`, `fox_snow_baby`, `fox_snow_sleep_baby`).

## Spawn natural, drops e sons

Os do jogo: nasce em taigas (ártica nas nevadas), solta o que carrega na boca e usa os sons de raposa do jogo.

## Modelo e animações

Tudo do jogo: andar, sentar, agachar, bote, cair de cabeça na neve e dormir. O `ModFoxRenderer` copia o que o `FoxRenderer` faz, incluindo a camada do item na boca (`FoxHeldItemLayer`) e a inclinação do bote.

## Comandos úteis

```
/summon minecraft:fox
/summon minecraft:fox ~ ~ ~ {Type:"snow",SkinVariant:"albino",Sex:"female"}
/summon minecraft:fox ~ ~ ~ {Age:-24000}
/time set day
```

Para ver o sono, deixe uma raposa de dia sob um teto, sem ficar perto dela a não ser agachado ou no modo criativo.

## Testes automáticos

Coberto pelos gametests genéricos (nasce e sobrevive, macho maior, só macho + fêmea, herança de variante, regeneração, cura por comida e sono). Testes específicos:

| Teste | O que verifica |
|---|---|
| `foxSleepFollowsTheGameFlag` | `fallAsleep()` liga os dois estados e eles continuam ligados. Um alvo a acorda pelo jogo e o mod acompanha; o dano a acorda pelo mod e o jogo acompanha |
| `foxKeepsItsVanillaCoat` | O filhote de dois pais árticos continua ártico e recebe a genética do mod |

O sono natural, de dia e sob um teto, foi conferido no jogo, não em gametest: ele depende do relógio do mundo, que os testes compartilham.
