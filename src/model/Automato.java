package model;

import java.util.*;

public class Automato {
    // símbolo padrão para transições vazias
    public static final String EPSILON = "ε"; 

    private String estadoInicial;
    private Set<String> estadosFinais;
    // tabela Hash mapeando: Estado Origem -> (Símbolo -> Lista de Destinos)
    private Map<String, Map<String, List<String>>> transicoes;

    public Automato(String estadoInicial, Set<String> estadosFinais, Map<String, Map<String, List<String>>> transicoes) {
        this.estadoInicial = estadoInicial;
        this.estadosFinais = estadosFinais;
        this.transicoes = transicoes;
    }

    /*
     * Calcula o Epsilon-Closure (Fecho-E): conjunto de estados alcançáveis 
     * a partir de um conjunto 'estados' sem ler nenhum caractere da entrada.
     * Usei ArrayList para a lógica das lista de pendências.
     */
    private Set<String> epsilonClosure(Set<String> estados) {
        // 'fecho' acumula todos os estados alcançáveis (sem repetição)
        Set<String> fecho = new HashSet<>(estados);
        
        // lista de processamento
        // vai funcionar como uma fila de tarefas, onde: se descubro um novo estado, adiciono no fim da lista.
        List<String> paraProcessar = new ArrayList<>(estados);

        // percorre a lista dinamicamente (o tamanho pode aumentar durante o loop)
        for (int i = 0; i < paraProcessar.size(); i++) {
            String estadoAtual = paraProcessar.get(i);

            // verifica se o estado atual tem transições por Vazio (Epsilon)
            if (transicoes.containsKey(estadoAtual) && transicoes.get(estadoAtual).containsKey(EPSILON)) {
                
                // pega todos os destinos possíveis via Epsilon
                List<String> destinos = transicoes.get(estadoAtual).get(EPSILON);
                
                for (String destino : destinos) {
                    // se encontrei um estado novo, adiciono ao fecho e à lista para ser verificado depois
                    if (!fecho.contains(destino)) {
                        fecho.add(destino);
                        paraProcessar.add(destino);
                    }
                }
            }
        }
        return fecho;
    }

    /**
     * Processa a entrada simulando o funcionamento do autômato (suporta NFA e ε-NFA).
     */
    public String processarString(String entrada) {
        // conjunto de estados em que o autômato se encontra num dado momento
        Set<String> estadosAtuais = new HashSet<>();
        estadosAtuais.add(estadoInicial);
        
        // expande os estados iniciais levando em contaa as transições vazias
        estadosAtuais = epsilonClosure(estadosAtuais);

        // loop de leitura da fita (string de entrada)
        for (char c : entrada.toCharArray()) {
            String simbolo = String.valueOf(c);
            Set<String> proximosEstados = new HashSet<>();

            // para cada estado atual, verifica para onde podemos ir com o símbolo lido
            for (String estado : estadosAtuais) {
                if (transicoes.containsKey(estado) && transicoes.get(estado).containsKey(simbolo)) {
                    proximosEstados.addAll(transicoes.get(estado).get(simbolo));
                }
            }

            // SE conjunto ficar vazio, significa que o autômato travou (rejeição imediata)
            if (proximosEstados.isEmpty()) return "não-aceita";
            
            // antes de ler o próximo char, calcula o Fecho-E dos novos estados
            estadosAtuais = epsilonClosure(proximosEstados);
        }

        // verifica se ao final da leitura, algum dos estados atuais é de aceitação
        for (String estado : estadosAtuais) {
            if (estadosFinais.contains(estado)) {
                return "aceita";
            }
        }
        return "não-aceita";
    }

    // --- Getters e Métodos Auxiliares ---
    
    public String getEstadoInicial() { return estadoInicial; }
    public Set<String> getEstadosFinais() { return estadosFinais; }
    public Map<String, Map<String, List<String>>> getTransicoes() { return transicoes; }

    // Retorna todos os símbolos usados nas transições (Alfabeto)
    public Set<String> getAlfabeto() {
        Set<String> alfabeto = new HashSet<>();
        for (var mapa : transicoes.values()) alfabeto.addAll(mapa.keySet());
        return alfabeto;
    }
    
    // Retorna lista completa de estados (para montar a tabela na GUI)
    public Set<String> getTodosEstados() {
        Set<String> estados = new HashSet<>();
        if(estadoInicial != null) estados.add(estadoInicial);
        estados.addAll(transicoes.keySet());
        for (var mapa : transicoes.values()) {
            for (var lista : mapa.values()) estados.addAll(lista);
        }
        return estados;
    }
}