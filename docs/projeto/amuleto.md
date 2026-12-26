# Amuleto de Domesticação

Item mágico (`mobmod:taming_amulet`) que domestica animais, dá nome a eles com cor e faz com que sigam o dono.

## Como usar

| Ação com o amuleto na mão | Efeito |
|---|---|
| Clicar num animal sem dono | Domestica, gasta 1 carga, abre a tela de nome e o animal já fica seguindo |
| Clicar num animal seu | Liga ou desliga o seguir (sem gastar carga) |
| Shift + clicar num animal seu | Abre a tela de nome outra vez (sem gastar carga) |
| Clicar num animal de outro jogador | É recusado |

Animais que você já domou pelo jogo (lobo com ossos, por exemplo) contam como seus: não gastam carga.

O animal domesticado não desaparece do mundo. Ele só anda atrás do dono **enquanto o dono segura um amuleto** (qualquer um, em qualquer das mãos) e está a até 32 blocos; para a cerca de 3 blocos. Não há teleporte, e os aquáticos só seguem pela água.

## Cargas

Cada amuleto domestica **5 animais**. O contador aparece na descrição do item, e uma barra surge quando há cargas gastas. Com 0 cargas o amuleto não some: continua fazendo os animais seguirem e serem renomeados. No modo criativo não gasta.

## Receitas

Criação:

| | | |
|---|---|---|
| Bloco de ouro | Coração do mar | Bloco de ouro |
| Fragmento de ametista | Totem da imortalidade | Fragmento de ametista |
| Bloco de ouro | Diamante | Bloco de ouro |

Recarga (sem forma), volta para 5/5: amuleto + 2 lingotes de ouro + 1 fragmento de ametista. O amuleto recarregado é um item novo, então um nome dado a ele na bigorna se perde.

## Animais

Os da tag de entidade `mobmod:amulet_tameable`:

- do jogo: axolote, morcego, gato, galinha, vaca, golfinho, burro, lula, lula brilhante, cabra, cavalo, lhama, mula, náutilo, jaguatirica, panda, papagaio, porco, urso polar, coelho, ovelha, tartaruga e lobo;
- do mod e adaptados: todos (elefante, chimpanzé, suricato, leão-marinho, leão, canguru, camelo, tatu, raposa e sapo). Um mob novo entra na tag sozinho pelo datagen.

Variantes que não estão na lista ficam de fora: cogumelo-vaca, lhama do mercador, náutilo zumbi, camelo husk.

## Código

| Peça | Onde |
|---|---|
| Item e contador de cargas (componente `mobmod:amulet_charges`) | `item/amulet/TamingAmuletItem` |
| Domesticar, ligar o seguir, renomear | `taming/AmuletTaming` |
| Dono e estado de seguir, salvos com o animal | `taming/PetBond` |
| Movimento (no fim da IA de todo mob) | `taming/AmuletFollow`, `mixin/MobFollowMixin`, `mixin/SquidAccessor` |
| Pacotes de rede | `taming/OpenPetNamePayload`, `taming/RenamePetPayload` |
| Tela de nome | `client/taming/PetNameScreen` |
| Receitas e tag | `client/datagen/ModRecipeProvider`, `ModEntityTagProvider` |
| Textura | `tools/textures/AmuletTexture.java` |
| Testes | `gametest/AmuletGameTests` |
