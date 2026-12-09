# TP3_ACD
TP3 - Aplicação de Navegação e Simulação de Diretórios e Terminal Usando a Estrutura de Dados Trie

## Menu de navegação

- [Sobre o projeto](#sobre-o-projeto)
- [Como utilizar](#como-utilizar)
  - [Comandos do Makefile](#comandos-do-makefile)
  - [Comandos da aplicação](#comandos-da-aplicação)

## Sobre o projeto

O projeto consiste no desenvolvimento de um navegador de diretórios virtuais em Java utilizando a estrutura de dados Trie.

A aplicação simula um terminal, permitindo navegar entre diretórios, criar novas pastas e consultar diretórios por meio de seus nomes ou prefixos. Cada diretório utiliza uma Trie para armazenar e localizar seus subdiretórios.

O ambiente inicial é carregado a partir de arquivos de amostra localizados em `samples/`, que fornecem nomes para a criação de diretórios virtuais.

## Como utilizar

Para executar o projeto, é necessário ter o Java e o Make instalados. Os comandos devem ser executados a partir da raiz do repositório.

### Comandos do Makefile

| Comando | Descrição |
|---|---|
| `make` | Compila o projeto e inicia a aplicação. |
| `make clear` | Limpa as pastas e os arquivos de compilação. |

### Comandos da aplicação

Após iniciar o programa, digite `help` para visualizar a lista de comandos disponíveis:

| Comando | Descrição | Exemplo de uso |
|---|---|---|
| `ls` | Lista os diretórios presentes no local atual. | `ls` |
| `cd` | Acessa um diretório pelo nome ou por um prefixo. | `cd CambridgeWords` |
| `pwd` | Exibe o caminho completo do diretório atual. | `pwd` |
| `mkdir` | Cria um novo diretório no local atual. | `mkdir Projetos` |
| `clear` | Limpa a tela do terminal simulado. | `clear` |
| `help` | Exibe a lista de comandos disponíveis. | `help` |
| `exit` | Encerra a aplicação. | `exit` |
| `quit` | Encerra a aplicação. | `quit` |

**Observações:**
- O comando `cd` permite utilizar apenas parte do nome do diretório, desde que o prefixo informado permita localizar a pasta desejada.
- Diferentemente de um terminal convencional, a tecla `Tab` funciona como a tecla `Enter`, confirmando a entrada do comando em vez de completar automaticamente o nome de um diretório.