# Sistema de Gerenciamento de Estúdio de Pilates

Projeto de Programação Orientada a Objetos em Java 11, com interface Swing e sem bibliotecas externas.

## Como executar

É necessário ter o Java (JDK) 11 ou superior. Abra um terminal nesta pasta:

```
java -jar estudio-pilates.jar
```

Usuário inicial: `admin` | Senha: `123`

## Como compilar novamente

```
javac --release 11 -encoding UTF-8 -d bin src/estudio/*.java src/estudio/modelo/*.java src/estudio/relatorio/*.java src/estudio/visao/*.java
jar --create --file estudio-pilates.jar --main-class estudio.Main -C bin .
```

Em uma IDE (NetBeans, IntelliJ IDEA ou Eclipse): crie um projeto Java com a pasta `src` como
pasta de código-fonte, use a codificação UTF-8 e execute a classe `estudio.Main`.

## Documentação do código

Todas as classes, construtores e métodos têm comentários Javadoc. Abra `docs/index.html`
no navegador. Para gerar novamente:

```
javadoc -private -Xdoclint:all,-missing -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 -d docs -sourcepath src -subpackages estudio
```

## Estrutura

| Pacote | Conteúdo |
|---|---|
| `estudio` | `Main` (inicia o sistema) e `DadosExemplo` (cadastros fictícios) |
| `estudio.modelo` | Classes de dados, tipos enumerados, validações e regras de negócio (`Estudio`) |
| `estudio.relatorio` | Interface `Relatorio`, `RelatorioBase` e os três relatórios |
| `estudio.visao` | Telas Swing, todas herdando de `TelaBase` |

## Para testar rapidamente

1. Entre com `admin` / `123`.
2. Clique em **Carregar dados de exemplo** (só funciona sem cadastros anteriores).
3. Abra **Relatórios** e gere os três relatórios.

Os dados ficam na memória e são perdidos quando o programa é encerrado.

A documentação completa (regras, telas e conceitos de POO) está no documento do projeto.
