import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Main {

    /*
     * Os arquivos de palavras podem ser grandes. Para a demonstração, lemos no
     * máximo 5.000 nomes válidos de cada arquivo. Se quiser alterar esse limite,
     * mude este número.
     */
    private static final int MAX_WORDS_PER_SAMPLE = 5000;

    // Evita despejar milhares de nomes no terminal quando um prefixo é curto.
    private static final int MAX_SUGGESTIONS = 15;

    // O comando ls também limita a listagem para manter o terminal legível.
    private static final int MAX_LISTED_DIRECTORIES = 30;

    /**
     * Método principal obrigatório em uma aplicação Java executável.
     * Aqui criamos a raiz da simulação, carregamos os exemplos e iniciamos
     * o ciclo que recebe comandos digitados pelo usuário.
     */
    public static void main(String[] args) {
        // A raiz é o ponto inicial da árvore de diretórios simulada.
        Directory root = new Directory("Computador", null);

        // Os arquivos de exemplo são listas de palavras, não caminhos reais.
        // Por isso, cada palavra válida será usada como nome de pasta virtual.
        loadSample(root, "CambridgeWords", "CambridgeWords.txt", true);
        loadSample(root, "EnglishWords", "words.txt", false);

        System.out.println("Navegador de diretórios simulado com Trie");
        System.out.println("Os arquivos de samples/ fornecem nomes para pastas virtuais.");
        System.out.println("Digite 'help' para ver os comandos.\n");

        // O programa permanece lendo comandos até o usuário digitar exit/quit.
        runShell(root);
    }

    /**
     * Lê um arquivo de amostra e transforma alguns dos seus termos em
     * subdiretórios virtuais de uma pasta de categoria.
     *
     * @param root raiz da árvore de diretórios simulada
     * @param folderName nome da categoria que será criada na raiz
     * @param fileName nome do arquivo que será lido dentro de samples/
     * @param cambridgeFormat true quando o arquivo tem verbetes e linhas indentadas
     */
    private static void loadSample(Directory root, String folderName,
                                   String fileName, boolean cambridgeFormat) {
        Directory sampleFolder = root.addChild(folderName);

        Path file = findSampleFile(fileName);
        
        if (file == null) {
            System.out.println("Aviso: não encontrei samples/" + fileName + ".");
            return;
        }

        // Carrega as palavras do arquivo em uma lista.
        List<String> words = new ArrayList<>();

        try (BufferedReader reader =
                Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;

            while ((line = reader.readLine()) != null) {
                String word = readFolderName(line, cambridgeFormat);

                if (word != null) {
                    words.add(word);
                }
            }
         } catch (IOException e) {
            System.out.println("Não foi possível ler " + file + ": " + e.getMessage());
            return;
         }

         int loaded = insertRandomWords(sampleFolder, words);
         System.out.println("Carregadas " + loaded + " pastas de " + fileName + ".");
    }

        private static int insertRandomWords(Directory folder, List<String> words) { //função que aleatoriza as palavras dos samples e insere na pasta virtual
        Collections.shuffle(words); // embaralha a própria lista

        int loaded = 0;

        for (String word : words) {
            if (loaded >= MAX_WORDS_PER_SAMPLE) {
                break;
            }

            // addChild retorna null se essa pasta já existe.
            // Nesse caso, não aumenta loaded e o laço continua procurando outra.
            if (folder.addChild(word) != null) {
                loaded++;
            }
        }

        return loaded;
        }

    /**
     * Procura o arquivo no local esperado ao executar da raiz do projeto
     * e também no caso de o usuário executar o programa a partir de src/.
     */
    private static Path findSampleFile(String fileName) {
        Path[] candidates = {
            Paths.get("samples", fileName),
            Paths.get("..", "samples", fileName)
        };

        // Verificamos cada caminho possível e devolvemos o primeiro arquivo real.
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static String readFolderName(String line, boolean cambridgeFormat) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        if (cambridgeFormat && Character.isWhitespace(line.charAt(0))) {
            return null;
        }

        // trim remove espaços externos; split separa o primeiro termo do restante.
        String candidate = line.trim().split("\\s+", 2)[0];

        if (!candidate.matches("[A-Za-z0-9_-]+")) {
            return null;
        }
        return candidate;
    }

    /**
     * Laço principal do terminal simulado. Lê uma linha, separa o comando
     * do argumento e chama o método responsável por aquele comando.
     */
    private static void runShell(Directory root) {
        Directory current = root; // mantém a pasta em que o usuário está agora
        Scanner input = new Scanner(System.in); // lê o teclado (entrada padrão)

        while (true) {
            System.out.print(current.path() + "> ");
            String line = input.nextLine().trim();

            // Ignora uma linha vazia e volta a exibir o prompt.
            if (line.isEmpty()) {
                continue;
            }

            // Divide no primeiro grupo de espaços: comando e restante da linha.
            String[] commandParts = line.split("\\s+", 2);
            String command = commandParts[0].toLowerCase(Locale.ROOT);
            String argument = commandParts.length > 1 ? commandParts[1].trim() : "";

            // Cada ramo abaixo trata um comando do terminal simulado.
            if (command.equals("exit") || command.equals("quit")) {
                System.out.println("Encerrando o navegador.");
                break; // encerra o while e, portanto, a aplicação
            } else if (command.equals("help")) {
                printHelp();
            } else if (command.equals("pwd")) {
                System.out.println(current.path());
            } else if (command.equals("ls")) {
                ls(current);
            } else if (command.equals("cd")) {
                // O retorno pode ser outra pasta ou a mesma pasta se não houver escolha.
                current = cd(current, argument);
            } else if (command.equals("mkdir")) {
                mkdir(current, argument, input);
            } else if (command.equals("clear")) {
                clear();
            }else {
                System.out.println("Comando desconhecido. Digite 'help'.");
            }
        }
    }

    /** Mostra os comandos aceitos pela sinulação. */
    private static void printHelp() {
        System.out.println("Comandos disponíveis:");
        System.out.println("  ls                 lista subdiretórios");
        System.out.println("  cd <prefixo/nome>  entra na pasta correspondente");
        System.out.println("  cd ..              volta para a pasta anterior");
        System.out.println("  pwd                mostra o caminho atual");
        System.out.println("  mkdir <nome>       cria uma subpasta na simulação");
        System.out.println("  clear              limpa a tela do terminal");
        System.out.println("  exit               encerra a aplicação");
    }
    /** Limpa o conteudo visivel do terminal */
    private static void clear () {
        System.out.print("\033[H\033[2J");
        System.out.flush();

    }

    /** Lista os filhos da pasta atual, usando a Trie em ordem alfabética. */
    private static void ls(Directory directory) { //ListDirectory
        if (directory.children.isEmpty()) {
            System.out.println("Este diretório não possui subdiretórios.");
            return;
        }

        // Prefixo vazio significa: sugerir nomes a partir da raiz da Trie.
        for (String name : directory.childNames.suggest("", MAX_LISTED_DIRECTORIES)) {
            System.out.println("  " + name);
        }

        if (directory.children.size() > MAX_LISTED_DIRECTORIES) {
            System.out.println("  ... e mais "
                    + (directory.children.size() - MAX_LISTED_DIRECTORIES));
        }
    }

    /**
     * Implementa cd. Primeiro tenta um nome exato; se não existir, consulta a
     * Trie por prefixo. Um único resultado entra automaticamente; vários
     * resultados são mostrados para o usuário completar o nome.
     */
    private static Directory cd(Directory current, String prefix) { //ChangeDirectory
        if (prefix.isEmpty()) {
            System.out.println("Uso: cd <nome ou prefixo> (ou cd ..)");
            return current;
        }

        // ".." usa o vínculo com o pai, não precisa fazer busca na Trie.
        if (prefix.equals("..")) {
            return current.parent == null ? current : current.parent;
        }

        // A busca exata é mais clara quando o usuário digitou o nome completo.
        Directory exact = current.children.get(normalize(prefix));
        if (exact != null) {
            return exact;
        }

        // Aqui ocorre a busca por prefixo que justifica o uso da Trie.
        java.util.List<String> matches = current.childNames.suggest(prefix, MAX_SUGGESTIONS);
        if (matches.isEmpty()) {
            System.out.println("Nenhum subdiretório começa com '" + prefix + "'.");
        } else if (matches.size() == 1) {
            // O nome sugerido também é usado como chave para obter o objeto pasta.
            Directory selected = current.children.get(normalize(matches.get(0)));
            System.out.println("Autocompletado: " + selected.name);
            return selected;
        } else {
            // Barreira de ambiguidade: não escolhemos uma pasta por conta própria.
            System.out.println("Prefixo ambíguo. Continue digitando; opções:");
            printMatches(matches, current.children.size(), prefix);
        }
        return current;
    }

    /**
     * Cria uma pasta apenas dentro da simulação. Se já houver nomes começando
     * com o que foi digitado, mostra sugestões antes de confirmar a criação.
     */
    private static void mkdir(Directory current, String name, Scanner input) { //MKDIR
        if (name.isEmpty()) {
            System.out.println("Uso: mkdir <nome>");
            return;
        }

        if (!name.matches("[A-Za-z0-9_-]+")) {
            System.out.println("Use apenas letras, números, hífen e sublinhado no nome.");
            return;
        }

        if (current.children.containsKey(normalize(name))) {
            System.out.println("Já existe um subdiretório com esse nome.");
            return;
        }

        // O aviso usa a Trie para procurar nomes que compartilham este prefixo.
        java.util.List<String> similar = current.childNames.suggest(name, MAX_SUGGESTIONS);
        if (!similar.isEmpty()) {
            System.out.println("Já existem pastas que começam com '" + name + "':");
            printMatches(similar, current.children.size(), name);
            System.out.print("Criar '" + name + "' mesmo assim? (s/n): ");
            String answer = input.nextLine().trim();

            // Só a resposta s confirma a ação; qualquer outra resposta cancela.
            if (!answer.equalsIgnoreCase("s")) {
                System.out.println("Criação cancelada.");
                return;
            }
        }
        current.addChild(name);
        System.out.println("Diretório '" + name + "' criado na simulação.");
    }

    /** Imprime as sugestões devolvidas pela Trie. */
    private static void printMatches(java.util.List<String> matches, int totalChildren, String prefix) {
        for (String match : matches) {
            System.out.println("  " + match);
        }

        // Se atingimos o limite, podem existir mais correspondências não exibidas.
        if (matches.size() == MAX_SUGGESTIONS && totalChildren > matches.size()) {
            System.out.println("  (mostrando até " + MAX_SUGGESTIONS + " sugestões)");
        }
    }

    /**
     * Padroniza nomes para comparar sem diferenciar maiúsculas/minúsculas.
     * Locale.ROOT evita regras especiais de letras de acordo com o idioma do PC.
     */
    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT);
    }

    /**
     * Representa uma pasta da árvore simulada. O campo parent permite voltar
     * com cd ..; children permite entrar em um filho; childNames é o índice Trie.
     */
    private static class Directory {
        private final String name; // nome que será exibido ao usuário
        private final Directory parent; // pasta anterior; null apenas na raiz


        private final Map<String, Directory> children = new TreeMap<>();

        private final Trie childNames = new Trie();

        private Directory(String name, Directory parent) {
            this.name = name;
            this.parent = parent;
        }

        /**
         * Insere uma pasta filha e atualiza os dois índices.
         * @return a nova pasta; null se já havia um filho com esse nome
         */
        private Directory addChild(String childName) {
            String key = normalize(childName);
            if (children.containsKey(key)) {
                return null;
            }

            Directory child = new Directory(childName, this);
            children.put(key, child);
            childNames.insert(childName);
            return child;
        }

        /** Monta o caminho completo voltando recursivamente até a raiz. */
        private String path() {
            if (parent == null) {
                return name;
            }
            return parent.path() + "/" + name;
        }
    }
}
