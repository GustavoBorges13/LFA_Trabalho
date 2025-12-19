package utils;

import model.Automato;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class LeitorArquivosV2 {

    public static Automato lerTabela(File arquivo) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8));
        
        // 1. Ler o cabeçalho (Símbolos do Alfabeto)
        String linhaHeader = null;
        while ((linhaHeader = br.readLine()) != null) {
            if (!linhaHeader.trim().isEmpty()) break;
        }

        if (linhaHeader == null) throw new Exception("Arquivo vazio ou formato tabela inválido.");

        // Divide por espaços em branco (tabs ou espaços)
        String[] simbolosCabecalho = linhaHeader.trim().split("\\s+");
        List<String> alfabeto = new ArrayList<>();
        
        for (String s : simbolosCabecalho) {
            if (s.equals("&") || s.equals("ε")) {
                alfabeto.add(Automato.EPSILON);
            } else {
                alfabeto.add(s);
            }
        }

        // 2. Ler os Estados e Transições linha a linha
        String estadoInicial = null;
        Set<String> estadosFinais = new HashSet<>();
        Map<String, Map<String, List<String>>> transicoes = new HashMap<>();

        String linha;
        while ((linha = br.readLine()) != null) {
            linha = linha.trim();
            if (linha.isEmpty()) continue;

            // Divide a linha pelos espaços/tabs
            String[] colunas = linha.split("\\s+");

            // A coluna 0 é a definição do estado (ex: >*q0 ou q1)
            String definicaoEstado = colunas[0];
            
            // --- CORREÇÃO AQUI ---
            // Primeiro limpamos o nome completamente (remove > e *)
            String nomeEstadoLimpo = definicaoEstado.replace(">", "").replace("*", "").trim();

            // Agora verificamos as flags baseadas na string original (definicaoEstado)
            // Mas usamos o nomeLimpo para salvar
            
            // Verifica se é Inicial (>)
            if (definicaoEstado.contains(">")) {
                estadoInicial = nomeEstadoLimpo;
            }
            
            // Verifica se é Final (*)
            if (definicaoEstado.contains("*")) {
                estadosFinais.add(nomeEstadoLimpo);
            }
            // ---------------------

            // Agora lemos as transições nas colunas seguintes
            // O índice i na coluna corresponde ao símbolo i-1 no alfabeto
            for (int i = 1; i < colunas.length; i++) {
                // Proteção para não estourar o array se a linha tiver colunas a menos ou a mais erradas
                if (i - 1 >= alfabeto.size()) break; 

                String simbolo = alfabeto.get(i - 1);
                String celula = colunas[i];

                List<String> destinos = parseDestinos(celula);

                if (!destinos.isEmpty()) {
                    transicoes.putIfAbsent(nomeEstadoLimpo, new HashMap<>());
                    transicoes.get(nomeEstadoLimpo).putIfAbsent(simbolo, new ArrayList<>());
                    transicoes.get(nomeEstadoLimpo).get(simbolo).addAll(destinos);
                }
            }
        }
        br.close();

        if (estadoInicial == null) throw new Exception("Estado inicial (>) não encontrado no formato Tabela.");
        return new Automato(estadoInicial, estadosFinais, transicoes);
    }

    /**
     * Auxiliar para limpar células da tabela.
     * Converte "q1" -> ["q1"]
     * Converte "{q1,q2}" -> ["q1", "q2"]
     */
    private static List<String> parseDestinos(String celula) {
        List<String> lista = new ArrayList<>();
        String limpa = celula.replace("{", "").replace("}", "").trim();
        
        if (limpa.isEmpty()) return lista; 

        if (limpa.contains(",")) {
            String[] partes = limpa.split(",");
            for (String p : partes) lista.add(p.trim());
        } else {
            lista.add(limpa);
        }
        return lista;
    }
}