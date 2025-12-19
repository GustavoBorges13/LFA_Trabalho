package ui;

import model.Automato;
import utils.LeitorArquivos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn; // Import necessário para ajustar largura
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.FileWriter;  // Necessário para salvar o arquivo
import java.io.PrintWriter; // Necessário para escrever no arquivo
import java.nio.file.Files;
import java.util.*;
import java.util.List;

public class InterfaceGUI extends JFrame {
    
    // Componentes da interface
    private JTextArea areaLogResultados;
    private JTextArea areaConteudoArquivos;
    private JTable tabelaTransicao;
    private DefaultTableModel modeloTabela;
    private JTabbedPane painelAbas;
    
    // Objetos de lógica
    private Automato automatoCarregado;
    private File arquivoStrings;

    public InterfaceGUI() {
        setTitle("Simulador LFA - DFA/NFA/ε-NFA");
        setSize(1000, 700); // Aumentei um pouco para caber o novo botão
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // : : BARRA DE FERRAMENTAS (Topo) : :
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setMargin(new Insets(5, 5, 5, 5));
        
        JButton btnAutomato = new JButton("1. Carregar Autômato");
        JButton btnStrings = new JButton("2. Carregar Strings");
        
        // Novo botão para salvar o arquivo txt exigido no enunciado
        JButton btnSalvar = new JButton("3. Salvar Saída");
        btnSalvar.setForeground(new Color(0, 153, 255)); // Verde escuro para destacar
        
        JButton btnReset = new JButton("Resetar");
        btnReset.setForeground(new Color(200, 50, 50));

        // Painel informativo sobre a notação
        JLabel lblInfo = new JLabel("Vazio: 'ε' ou '&' | Inicial: '->' | Final: '*'");
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        
        // Botão utilitário para copiar o símbolo ε (difícil de digitar)
        JButton btnCopyEpsilon = new JButton("Copiar 'ε'");
        btnCopyEpsilon.putClientProperty("JButton.buttonType", "roundRect");
        btnCopyEpsilon.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection("ε"), null);
            JOptionPane.showMessageDialog(this, "Copiado!");
        });

        toolBar.add(btnAutomato);
        toolBar.addSeparator();
        toolBar.add(btnStrings);
        toolBar.addSeparator();
        toolBar.add(btnSalvar); // Adiciona o botão de salvar na barra
        toolBar.addSeparator();
        toolBar.add(btnReset);
        
        // Alinhamento à direita
        toolBar.add(Box.createHorizontalGlue());
        toolBar.add(lblInfo);
        toolBar.add(Box.createHorizontalStrut(10));
        toolBar.add(btnCopyEpsilon);
        
        add(toolBar, BorderLayout.NORTH);

        // : : 2. ÁREA CENTRAL (Abas) : : 
        painelAbas = new JTabbedPane();

        // Aba 1: tabela visual da função de transição
        modeloTabela = new DefaultTableModel();
        tabelaTransicao = new JTable(modeloTabela);
        tabelaTransicao.setRowHeight(25);
        
        // Permite scroll horizontal desligando o redimensionamento automático
        tabelaTransicao.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        painelAbas.addTab("Tabela de Transição", new JScrollPane(tabelaTransicao));

        // Aba 2: resultados do processamento
        areaLogResultados = new JTextArea();
        areaLogResultados.setEditable(false);
        areaLogResultados.setFont(new Font("Monospaced", Font.PLAIN, 14));
        painelAbas.addTab("Resultados da Simulação", new JScrollPane(areaLogResultados));

        // Aba 3: visualização do arquivo de texto bruto
        areaConteudoArquivos = new JTextArea();
        areaConteudoArquivos.setEditable(false);
        painelAbas.addTab("Conteúdo dos Arquivos", new JScrollPane(areaConteudoArquivos));

        add(painelAbas, BorderLayout.CENTER);

        // : : EVENTOS DOS BOTÕES : : 

        btnAutomato.addActionListener(e -> {
            JFileChooser fc = new JFileChooser(new File("."));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    File arquivo = fc.getSelectedFile();
                    // Chama o parser para criar o objeto automato
                    automatoCarregado = LeitorArquivos.lerAutomato(arquivo);
                    
                    // Exibe o conteúdo cru do arquivo
                    String conteudoTexto = Files.readString(arquivo.toPath());
                    areaConteudoArquivos.setText("=== AUTÔMATO (" + arquivo.getName() + ") ===\n" + conteudoTexto + "\n\n");
                    
                    // Gera a tabela visual (estados x alfabeto)
                    gerarTabelaVisual();
                    
                    // Log de sucesso
                    areaLogResultados.setText("=== Status ===\nAutômato carregado com sucesso!\n");
                    areaLogResultados.append("Estado Inicial: " + automatoCarregado.getEstadoInicial() + "\n");
                    areaLogResultados.append("Estados Finais: " + automatoCarregado.getEstadosFinais() + "\n");
                    
                    painelAbas.setSelectedIndex(0); // Foca na tabela
                    
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao ler arquivo: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnStrings.addActionListener(e -> {
            if (automatoCarregado == null) {
                JOptionPane.showMessageDialog(this, "Carregue o autômato primeiro!", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JFileChooser fc = new JFileChooser(new File("."));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    arquivoStrings = fc.getSelectedFile();
                    
                    // Adiciona conteúdo (APPEND) em vez de substituir
                    String conteudoTexto = Files.readString(arquivoStrings.toPath());
                    areaConteudoArquivos.append("--------------------------------------------------\n");
                    areaConteudoArquivos.append("=== STRINGS (" + arquivoStrings.getName() + ") ===\n");
                    areaConteudoArquivos.append(conteudoTexto + "\n\n");
                    
                    List<String> strings = LeitorArquivos.lerStrings(arquivoStrings);
                    
                    areaLogResultados.append("\n--- Processando Strings ---\n");
                    
                    // Processa cada string no autômato carregado
                    for (String s : strings) {
                    	String resultado = automatoCarregado.processarString(s);
                    	String visual = s.isEmpty() ? Automato.EPSILON : s;
                    	areaLogResultados.append("String [" + visual + "] -> " + resultado.toUpperCase() + "\n");
                    }
                    painelAbas.setSelectedIndex(1); // Foca nos resultados
                    
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
                }
            }
        });
        
        // Lógica do botão Salvar Saída
        btnSalvar.addActionListener(e -> {
            String log = areaLogResultados.getText();
            if (log.isEmpty() || !log.contains("->")) {
                JOptionPane.showMessageDialog(this, "Não há resultados para salvar ainda.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JFileChooser fc = new JFileChooser(new File("."));
            fc.setDialogTitle("Salvar Arquivo de Saída");
            fc.setSelectedFile(new File("saida_resultados.txt")); // Nome sugerido

            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    File file = fc.getSelectedFile();
                    PrintWriter writer = new PrintWriter(new FileWriter(file));
                    
                    // Pega o texto do log e filtra apenas as linhas de resultado
                    String[] linhas = log.split("\n");
                    for (String linha : linhas) {
                        // Salva apenas linhas que contêm o resultado (filtra cabeçalhos)
                        if (linha.contains("->")) {
                            writer.println(linha);
                        }
                    }
                    writer.close();
                    JOptionPane.showMessageDialog(this, "Arquivo salvo com sucesso!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage());
                }
            }
        });

        btnReset.addActionListener(e -> {
            automatoCarregado = null;
            areaLogResultados.setText("");
            areaConteudoArquivos.setText("");
            modeloTabela.setRowCount(0);
            modeloTabela.setColumnCount(0);
        });

        setLocationRelativeTo(null);
    }

    /**
     * Gera a representação tabular da função de transição δ.
     * Colunas = Símbolos do Alfabeto
     * Linhas = Estados
     */
    private void gerarTabelaVisual() {
        modeloTabela.setRowCount(0);
        modeloTabela.setColumnCount(0);

        // Organiza alfabeto e estados para exibição ordenada
        List<String> alfabeto = new ArrayList<>(automatoCarregado.getAlfabeto());
        Collections.sort(alfabeto);
        
        // Garante que o Epsilon seja o primeiro da lista, se existir
        if (alfabeto.contains(Automato.EPSILON)) {
            alfabeto.remove(Automato.EPSILON);
            alfabeto.add(0, Automato.EPSILON);
        }

        List<String> estados = new ArrayList<>(automatoCarregado.getTodosEstados());
        Collections.sort(estados);

        // Cria colunas
        modeloTabela.addColumn("Estado");
        for (String simbolo : alfabeto) modeloTabela.addColumn(simbolo);

        // Preenche linhas
        for (String estado : estados) {
            Vector<String> linha = new Vector<>();
            
            // Marcações visuais: -> (Inicial), * (Final)
            String prefixo = "";
            if (estado.equals(automatoCarregado.getEstadoInicial())) prefixo += "-> ";
            if (automatoCarregado.getEstadosFinais().contains(estado)) prefixo += "* ";
            
            linha.add(prefixo + estado);

            // Preenche as células de transição
            for (String simbolo : alfabeto) {
                String celula = "-"; // Traço para vazio fica mais limpo na tabela larga
                if (automatoCarregado.getTransicoes().containsKey(estado)) {
                    var map = automatoCarregado.getTransicoes().get(estado);
                    if (map.containsKey(simbolo)) {
                        celula = map.get(simbolo).toString().replace("[", "").replace("]", "");
                    }
                }
                linha.add(celula);
            }
            modeloTabela.addRow(linha);
        }
        ajustarVisualTabela();
    }
    
    private void ajustarVisualTabela() {
        // Centraliza o texto das células
        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        
        for (int i = 0; i < tabelaTransicao.getColumnCount(); i++) {
            TableColumn col = tabelaTransicao.getColumnModel().getColumn(i);
            col.setCellRenderer(centerRenderer);
            
            // Define largura mínima para permitir scroll se houver muitas colunas
            if (i == 0) {
                col.setPreferredWidth(100); // Estado
            } else {
                col.setPreferredWidth(60);  // Símbolos
            }
        }
    }

    public void exibir() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}