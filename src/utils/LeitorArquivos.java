package utils;

import model.Automato;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class LeitorArquivos {

    /**
     * Método principal que decide qual leitor usar.
     * Verifica se o arquivo parece ser do Formato V1 (Lista) ou V2 (Tabela Professor).
     */
    public static Automato lerAutomato(File arquivo) throws Exception {
        if (isFormatoV1(arquivo)) {
            // Chama o seu código original
            return lerAutomatoOriginal(arquivo);
        } else {
            // Chama o novo código para as tabelas do professor
            return LeitorArquivosV2.lerTabela(arquivo);
        }
    }

    /**
     * Tenta detectar se é o formato original (V1).
     * Critério: Se encontrar "->" (definição de inicial antiga) ou vírgulas soltas separando transições.
     */
    private static boolean isFormatoV1(File arquivo) {
        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty()) continue;
                // Formato V1 usa ->q0 ou q0,a,q1 (com vírgulas fora de chaves)
                if (linha.startsWith("->")) return true;
                if (linha.contains(",") && !linha.contains("{")) return true; 
            }
        } catch (IOException e) {
            return false;
        }
        return false;
    }

    // --- CÓDIGO ORIGINAL MANTIDO ABAIXO (RENOMEADO PARA lerAutomatoOriginal) ---

    private static Automato lerAutomatoOriginal(File arquivo) throws Exception {
        // usa UTF-8 para garantir que símbolos como ε sejam lidos corretamente
        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8));
        
        String estadoInicial = null;
        Set<String> estadosFinais = new HashSet<>();
        Map<String, Map<String, List<String>>> transicoes = new HashMap<>();
        
        String linha;

        // Lógica alterada para ser flexível (sem 'etapas' fixas) para ler múltiplas linhas de finais
        while ((linha = br.readLine()) != null) {
            linha = linha.trim();
            if (linha.isEmpty()) continue; // pula linhas em branco

            // Identifica o estado inicial (->)
            if (linha.startsWith("->")) {
                estadoInicial = linha.substring(2).trim(); // remove o "->"
            } 
            // Identificar estados finais (*)
            else if (linha.startsWith("*")) {
                // separa os estados por vírgula
                String[] partes = linha.substring(1).split(",");
                for (String s : partes) {
                    if(!s.trim().isEmpty()) estadosFinais.add(s.trim());
                }
            } 
            // Ler função de transição (identifica pela vírgula)
            else if (linha.contains(",")) {
                // Formato esperado: origem, [simbolos], destino
                // exemplos -> q0,a,q0 ou q0, [a], q1
                int primeiraVirgula = linha.indexOf(",");
                int ultimaVirgula = linha.lastIndexOf(",");

                if (primeiraVirgula == -1 || ultimaVirgula == -1 || primeiraVirgula == ultimaVirgula) {
                    continue; // ignora linhas mal formatadas
                }

                String origem = linha.substring(0, primeiraVirgula).trim();
                String destino = linha.substring(ultimaVirgula + 1).trim();
                String padraoSimbolos = linha.substring(primeiraVirgula + 1, ultimaVirgula).trim();

                // Expande expressões como [a-z] ou [0-9] para símbolos individuais
                List<String> simbolosExpandidos = expandirSimbolos(padraoSimbolos);

                for (String simbolo : simbolosExpandidos) {
                    // Padroniza o símbolo vazio para a constante do sistema
                    if (simbolo.equals("&") || simbolo.equals("ε")) {
                        simbolo = Automato.EPSILON;
                    }

                    // Cria a estrutura do mapa se não existir e adiciona a transição
                    transicoes.putIfAbsent(origem, new HashMap<>());
                    transicoes.get(origem).putIfAbsent(simbolo, new ArrayList<>());
                    transicoes.get(origem).get(simbolo).add(destino);
                }
            }
        }
        br.close();

        if (estadoInicial == null) throw new Exception("Arquivo incompleto: Estado inicial não encontrado.");
        return new Automato(estadoInicial, estadosFinais, transicoes);
    }

    /**
     * Função auxiliar para tratar intervalos de caracteres.
     * Exemplo >> converte "[a-c]" em uma lista ["a", "b", "c"].
     */
    private static List<String> expandirSimbolos(String entrada) {
        List<String> resultado = new ArrayList<>();

        // SE não tiver colchetes, é apenas um símbolo simples (ex: "a")
        if (!entrada.startsWith("[") || !entrada.endsWith("]")) {
            resultado.add(entrada);
            return resultado;
        }

        // Remove os colchetes e processa o conteúdo interno
        String conteudo = entrada.substring(1, entrada.length() - 1);
        String[] partes = conteudo.split(",");

        for (String parte : partes) {
            parte = parte.trim();
            
            // Verifica se é um intervalo do tipo x-y
            if (parte.length() == 3 && parte.charAt(1) == '-') {
                char inicio = parte.charAt(0);
                char fim = parte.charAt(2);
                
                if (inicio > fim) { char t = inicio; inicio = fim; fim = t; }

                for (char c = inicio; c <= fim; c++) {
                    resultado.add(String.valueOf(c));
                }
            } else {
                resultado.add(parte);
            }
        }
        return resultado;
    }

    public static List<String> lerStrings(File arquivo) throws IOException {
        List<String> strings = new ArrayList<>();
        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8));
        String linha;
        while ((linha = br.readLine()) != null) {
            // Se a linha for o símbolo de vazio explicitamente, tratamos como string vazia ""
            String processada = linha.trim();
            if (processada.equals("&") || processada.equals("ε")) {
                strings.add(""); 
            } else {
                strings.add(processada);
            }
        }
        br.close();
        return strings;
    }
}