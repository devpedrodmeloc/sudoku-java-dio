# Sudoku – Desafio DIO

Projeto de Sudoku em **Java** para o desafio prático da **Digital Innovation One (DIO)**.

---

## 🚀 Funcionalidades
- Iniciar novo jogo
- Inserir número
- Remover número
- Visualizar tabuleiro
- Verificar status (erros / correto / finalizado)
- Limpar jogo
- Finalizar jogo

---

## 📂 Estrutura do Projeto
sudoku-java-dio/
│── src/
│ └── br/com/dio/
│ ├── Main.java
│ ├── model/
│ │ ├── Board.java
│ │ └── Space.java
│ └── util/
│ └── BoardTemplate.java
│── .gitignore
│── args.txt # opcional
│── run.ps1 / run.sh # opcional
└── README.md

yaml
Copiar
Editar

---

## ▶️ Como Executar

### Pré-requisitos
- Java 17 ou superior
- Git instalado

### Windows (PowerShell)
```powershell
Remove-Item -Recurse -Force out -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Path out | Out-Null
javac -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out br.com.dio.Main
macOS / Linux (bash)
bash
Copiar
Editar
rm -rf out && mkdir out
javac -d out $(find src -name "*.java")
java -cp out br.com.dio.Main
Sem argumentos, o programa usa um tabuleiro padrão embutido apenas para facilitar os testes.

Rodando com o tabuleiro do enunciado (opcional)
Crie um arquivo args.txt com cada posição em uma linha, no formato:

css
Copiar
Editar
i,j;valor,fixo
Exemplo:

arduino
Copiar
Editar
0,0;5,true
0,1;0,false
Execute:

PowerShell:

powershell
Copiar
Editar
java -cp out br.com.dio.Main (Get-Content args.txt)
Bash:

bash
Copiar
Editar
java -cp out br.com.dio.Main $(cat args.txt)
Scripts de atalho (opcional)
Windows: .\run.ps1

Linux/macOS: ./run.sh

🛠 Tecnologias Utilizadas
Java 17+

Streams API

Programação Orientada a Objetos (POO)

📖 Aprendizados
Manipulação de matrizes

Design orientado a objetos

Validações de regras do Sudoku

Construção de interface simples via console

👨‍💻 Autor
Dev Pedro de Melo
Projeto desenvolvido para o desafio prático da Digital Innovation One.