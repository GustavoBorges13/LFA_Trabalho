APP_NAME = lfa_simulador.jar
MAIN_CLASS = main.Main
LIB = lib/flatlaf-3.7.jar
SRC = $(shell find src -name "*.java")
BUILD_DIR = build_tmp

all: clean compile package

compile:
	@echo "Compilando..."
	@mkdir -p bin
	@javac -d bin -cp $(LIB) $(SRC)

package:
	@echo "Empacotando Fat JAR..."
	@mkdir -p $(BUILD_DIR)
	@# Extrai a lib (unzip) e remove META-INF
	@unzip -q $(LIB) -d $(BUILD_DIR)
	@rm -rf $(BUILD_DIR)/META-INF
	@# Copia as classes compiladas do projeto
	@cp -r bin/* $(BUILD_DIR)
	@# Cria o jar final
	@echo "Main-Class: $(MAIN_CLASS)" > manifest.tmp
	@jar cmf manifest.tmp $(APP_NAME) -C $(BUILD_DIR) .
	@rm -rf $(BUILD_DIR) manifest.tmp
	@echo "Build concluído: $(APP_NAME)"

clean:
	@echo "Limpando..."
	@rm -rf bin $(BUILD_DIR) $(APP_NAME) manifest.tmp

run: all
	java -jar $(APP_NAME)
