# Minecraft Mobs

Mod de mobs para Minecraft feito com **Fabric**. Adiciona animais novos e adapta animais do jogo às mesmas regras.

| | |
|---|---|
| Minecraft | 26.4.1 |
| Fabric Loader | ≥ 0.20.1 |
| Fabric API | 0.170.1+26.4.1 |
| Java | 25 |
| Versão do mod | 0.1.0 |

## Animais

Clique no nome para ver a ficha completa.

### Novos

| Animal | Onde vive | Destaque |
|---|---|---|
| [Elefante](docs/mobs/elefante.md) | Savanas | Manadas que defendem os filhotes |
| [Chimpanzé](docs/mobs/chimpanze.md) | Selvas | Escala árvores e joga fezes |
| [Suricato](docs/mobs/suricato.md) | Desertos | Vigia em pé e se esconde na toca |
| [Leão-marinho](docs/mobs/leao-marinho.md) | Praias | Mergulha e bate palmas |
| [Leão](docs/mobs/leao.md) | Savanas | Leoas defendem o bando e caçam juntas, macho de juba ruge |
| [Canguru](docs/mobs/canguru.md) | Savanas | Anda aos pulos, fica em pé para vigiar e o macho chuta quem ataca o grupo |

### Do jogo, adaptados

| Animal | O que tem de diferente |
|---|---|
| [Camelo](docs/mobs/camelo.md) | Ajoelha para dormir |
| [Tatu](docs/mobs/tatu.md) | Dorme enrolado na carapaça |
| [Raposa](docs/mobs/raposa.md) | Continua dormindo de dia, como no jogo |
| [Sapo](docs/mobs/sapo.md) | Bem menor, em escala realista |

### Regras de todos

- **Sexo:** macho ou fêmea, e só um casal gera filhotes. Machos são maiores.
- **Variantes de pele:** albino e melânico, raros e herdados dos pais. [Mais detalhes](docs/projeto/genetica.md)
- **Barra de informações:** nome, sexo e vida acima do animal.
- **Regeneração:** a vida volta sozinha fora de combate, e a comida cura. [Mais detalhes](docs/projeto/regeneracao.md)
- **Sono:** à noite cada animal dorme na sua pose. [Mais detalhes](docs/projeto/sono.md)

## Como usar

1. Instale o [Fabric Loader](https://fabricmc.net/use/) para o Minecraft 26.4.1.
2. Coloque o [Fabric API](https://modrinth.com/mod/fabric-api) na pasta `mods`.
3. Coloque o `mobmod-0.1.0.jar` na pasta `mods`.

## Desenvolvimento

Requer **JDK 25**.

```bash
./gradlew build               # compila e gera build/libs/mobmod-0.1.0.jar
./gradlew runClient           # abre o Minecraft com o mod
./gradlew runGameTestServer   # roda os testes automáticos
```

Para saber mais, veja o [índice da documentação](docs/README.md), a [visão geral do projeto](docs/projeto/visao-geral.md) e os guias para [criar um mob](docs/projeto/como-adicionar-um-mob.md) e [adaptar um animal do jogo](docs/projeto/animais-vanilla.md).

## Licença

All Rights Reserved. Autor: Otavi.
