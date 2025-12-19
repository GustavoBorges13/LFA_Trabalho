package ui;

import model.Automato;
import utils.LeitorArquivos;
import java.io.File;
import java.util.List;
import java.util.Scanner;

public class InterfaceCLI {
    public void executar() {
        Scanner scanner = new Scanner(System.in);
        try {
            System.out.println("=== Simulador de Autômatos (Modo Texto) ===");
            
            // 1. Leitura do arquivo de definição do autômato
            System.out.print("Caminho do arquivo do Autômato: ");
            String pathAuto = scanner.nextLine();
            Automato automato = LeitorArquivos.lerAutomato(new File(pathAuto));

            // 2. Leitura do arquivo de entradas para teste
            System.out.print("Caminho do arquivo de Strings: ");
            String pathStrings = scanner.nextLine();
            List<String> strings = LeitorArquivos.lerStrings(new File(pathStrings));

            System.out.println("\n--- Processamento ---");
            
            // 3. Loop de verificação de aceitação
            for (String s : strings) {
                String resultado = automato.processarString(s);
                System.out.println("Entrada: [" + s + "] -> " + resultado);
            }
            
        } catch (Exception e) {
            System.err.println("Erro durante a execução: " + e.getMessage());
        }
    }
}