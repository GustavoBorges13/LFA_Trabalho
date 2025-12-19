package ui;

import model.Automato;
import utils.LeitorArquivos;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;
import java.util.Scanner;

public class InterfaceCLI {
    public void executar() {
        Scanner scanner = new Scanner(System.in);
        try {
            System.out.println("=== Simulador de Autômatos (Modo Texto) ===");
            
            // 1. Leitura do Autômato
            System.out.print("Digite o caminho do arquivo do Autômato: ");
            String pathAuto = scanner.nextLine();
            File arquivoAuto = new File(pathAuto);
            if (!arquivoAuto.exists()) {
                System.out.println("Erro: Arquivo não encontrado!");
                return;
            }
            Automato automato = LeitorArquivos.lerAutomato(arquivoAuto);

            // 2. Leitura das Strings
            System.out.print("Digite o caminho do arquivo de Strings: ");
            String pathStrings = scanner.nextLine();
            File arquivoStrings = new File(pathStrings);
            if (!arquivoStrings.exists()) {
                System.out.println("Erro: Arquivo não encontrado!");
                return;
            }
            List<String> strings = LeitorArquivos.lerStrings(arquivoStrings);

            // 3. Definição da Saída
            System.out.print("Digite o nome do arquivo de SAÍDA (ex: saida.txt): ");
            String pathSaida = scanner.nextLine();
            if (pathSaida.trim().isEmpty()) pathSaida = "saida.txt"; // Valor padrão

            // Preparando para escrever no arquivo
            PrintWriter escritor = new PrintWriter(new FileWriter(pathSaida));

            System.out.println("\n--- Processando e Salvando ---");
            
            for (String s : strings) {
                String resultado = automato.processarString(s);
                
                // Formato exigido: string aceita/não-aceita
                // Se a string for vazia, representamos como ε para visualização, mas no arquivo pode ir vazia ou ε dependendo do gosto
                String stringVisual = s.isEmpty() ? "ε" : s; 
                String linhaSaida = stringVisual + ": " + resultado; // Ex: 101: não-aceita

                // 1. Mostra na tela
                System.out.println(linhaSaida);
                
                // 2. Escreve no arquivo
                escritor.println(linhaSaida); 
            }
            
            escritor.close(); // Importante fechar o arquivo!
            System.out.println("\n[SUCESSO] Resultados salvos no arquivo: " + pathSaida);
            
        } catch (Exception e) {
            System.err.println("Erro durante a execução: " + e.getMessage());
            e.printStackTrace();
        }
    }
}