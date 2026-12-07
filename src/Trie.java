import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Trie usada para armazenar nomes de diretórios e sugerir nomes por prefixo.
 *
 * Esta classe é pública e está em Trie.java, por isso pode ser usada pela
 * classe Main. TrieNode fica escondido dentro desta classe porque é um detalhe
 * interno da implementação da Trie.
 */
public class Trie {
    // Nó inicial: não representa nenhum caractere nem nome.
    private final TrieNode root = new TrieNode();

    /**
     * Insere um nome na Trie, criando os nós necessários caractere por caractere.
     *
     * @param directoryName nome do diretório a inserir
     */
    public void insert(String directoryName) {
        if (directoryName == null) {
            throw new IllegalArgumentException("O nome do diretório não pode ser null.");
        }

        TrieNode node = root;
        String key = normalize(directoryName);

        // Cada iteração desce um nível na Trie usando o próximo caractere.
        for (int i = 0; i < key.length(); i++) {
            char character = key.charAt(i);
            node = node.children.computeIfAbsent(character, ignored -> new TrieNode());
        }

        // Marca o nó final como um nome completo e guarda a forma original.
        node.directoryName = directoryName;
    }

    /**
     * Retorna os nomes armazenados que começam com o prefixo informado.
     *
     * @param prefix trecho inicial digitado pelo usuário
     * @param limit limite máximo de resultados
     * @return lista ordenada de nomes que começam com prefix
     */
    public List<String> suggest(String prefix, int limit) {
        List<String> results = new ArrayList<>();

        if (prefix == null || limit <= 0) {
            return results;
        }

        TrieNode node = root;
        String key = normalize(prefix);

        /*
         * Primeiro percorremos o prefixo. Se um caractere não estiver na Trie,
         * nenhum nome cadastrado começa com esse prefixo.
         */
        for (int i = 0; i < key.length(); i++) {
            node = node.children.get(key.charAt(i));
            if (node == null) {
                return results;
            }
        }

        /*
         * Agora estamos no nó correspondente ao prefixo. Percorremos os
         * descendentes para coletar os nomes completos que continuam daqui.
         */
        collect(node, results, limit);
        return results;
    }

    /**
     * Percorre em profundidade os descendentes de um nó, coletando nomes
     * completos até atingir o limite solicitado.
     */
    private void collect(TrieNode node, List<String> results, int limit) {
        if (results.size() >= limit) {
            return;
        }

        // directoryName só não é null quando este nó termina um nome cadastrado.
        if (node.directoryName != null) {
            results.add(node.directoryName);
        }

        // TreeMap visita os caracteres em ordem, então as sugestões ficam ordenadas.
        for (TrieNode child : node.children.values()) {
            collect(child, results, limit);
            if (results.size() >= limit) {
                return;
            }
        }
    }

    /**
     * Faz a comparação ignorando maiúsculas/minúsculas, mas os nomes retornados
     * continuam com a capitalização original que foi inserida.
     */
    private String normalize(String value) {
        return value.toLowerCase(Locale.ROOT);
    }

    /**
     * Nó interno da Trie.
     * children relaciona cada caractere seguinte ao nó correspondente.
     * directoryName é null para prefixos incompletos e preenchido para nomes finais.
     */
    private static class TrieNode {
        private final Map<Character, TrieNode> children = new TreeMap<>();
        private String directoryName;
    }
}
