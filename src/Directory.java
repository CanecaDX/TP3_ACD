import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class Directory {

    private final String name;
    private final Directory parent;

    private final Map<String, Directory> children = new TreeMap<>();
    private final Trie childNames = new Trie();

    public Directory(String name, Directory parent) {
        this.name = name;
        this.parent = parent;
    }

    /**
     * Insere uma pasta filha e atualiza os dois índices.
     * @return a nova pasta; null se já havia um filho com esse nome.
     */
    public Directory addChild(String childName) {
        String key = normalize(childName);

        if (children.containsKey(key)) {
            return null;
        }

        Directory child = new Directory(childName, this);
        children.put(key, child);
        childNames.insert(childName);

        return child;
    }

    /**
     * Retorna um filho pelo nome exato, ignorando maiúsculas e minúsculas.
     */
    public Directory getChild(String childName) {
        return children.get(normalize(childName));
    }

    /**
     * Retorna o diretório pai.
     */
    public Directory getParent() {
        return parent;
    }

    /**
     * Retorna o nome do diretório.
     */
    public String getName() {
        return name;
    }

    /**
     * Verifica se o diretório possui filhos.
     */
    public boolean hasChildren() {
        return !children.isEmpty();
    }

    /**
     * Retorna a quantidade de diretórios filhos.
     */
    public int getChildrenCount() {
        return children.size();
    }

    /**
     * Consulta a Trie e retorna sugestões de nomes por prefixo.
     */
    public List<String> suggestChildren(String prefix, int limit) {
        return childNames.suggest(prefix, limit);
    }

    /**
     * Monta o caminho completo voltando recursivamente até a raiz.
     */
    public String path() {
        if (parent == null) {
            return name;
        }

        return parent.path() + "/" + name;
    }

    /**
     * Normaliza nomes para comparação sem diferenciar maiúsculas/minúsculas.
     */
    private String normalize(String value) {
        return value.toLowerCase(Locale.ROOT);
    }
}