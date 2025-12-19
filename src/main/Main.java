package main;

import ui.InterfaceCLI;
import ui.InterfaceGUI;
import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Define o modo padrão como Interface Gráfica
        String modo = "gui";

        // Verifica se o usuário passou o argumento "-cli" no terminal
        if (args.length > 0) {
            if (args[0].equalsIgnoreCase("-cli")) {
                modo = "cli";
            }
        }

        if (modo.equals("cli")) {
            new InterfaceCLI().executar();
        } else {
            // Usa o tema FlatLaf para deixar a GUI mais bonito
            try {
                FlatDarkLaf.setup(); 
                UIManager.put("Button.arc", 999); // buttons arredondados
            } catch (Exception ex) {
                System.err.println("Aviso: Tema FlatLaf não carregado. Usando padrão do Java.");
            }
            
            new InterfaceGUI().exibir();
        }
    }
}