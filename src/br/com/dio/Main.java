package br.com.dio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import java.util.Scanner;

import br.com.dio.model.Board;
import br.com.dio.model.Space;
import static br.com.dio.util.BoardTemplate.BOARD_TEMPLATE;

public class Main {

    private static final Scanner SC = new Scanner(System.in);
    private static final int BOARD_LIMIT = 9;

    private static final int[][] DEMO_SOLUTION = {
            {5, 3, 4, 6, 7, 8, 9, 1, 2},
            {6, 7, 2, 1, 9, 5, 3, 4, 8},
            {1, 9, 8, 3, 4, 2, 5, 6, 7},
            {8, 5, 9, 7, 6, 1, 4, 2, 3},
            {4, 2, 6, 8, 5, 3, 7, 9, 1},
            {7, 1, 3, 9, 2, 4, 8, 5, 6},
            {9, 6, 1, 5, 3, 7, 2, 8, 4},
            {2, 8, 7, 4, 1, 9, 6, 3, 5},
            {3, 4, 5, 2, 8, 6, 1, 7, 9}
    };

    private static final boolean[][] DEMO_GIVENS = {
            {true, true, false, false, true,  false, false, false, false},
            {true, false, false, true,  true,  true,  false, false, false},
            {false, true,  true,  false, false, false, false, true,  false},
            {true,  false, false, false, true,  false, false, false, true },
            {true,  false, false, true,  false, true,  false, false, true },
            {true,  false, false, false, true,  false, false, false, true },
            {false, true,  false, false, false, false, true,  true,  false},
            {false, false, true,  true,  true,  true,  true,  false, true },
            {false, false, false, false, true,  false, false, true,  true }
    };

    private static Board board;

    public static void main(String[] args) {
        final Map<String, String> positions = buildPositionsFromArgs(args);
        if (positions.isEmpty()) {
            System.out.println("Nenhum argumento informado. Iniciando com o tabuleiro DEMO.");
        }
        while (true) {
            System.out.println("\nSelecione uma das opções a seguir");
            System.out.println("1 - Iniciar um novo jogo");
            System.out.println("2 - Colocar um novo número");
            System.out.println("3 - Remover um número");
            System.out.println("4 - Visualizar jogo atual");
            System.out.println("5 - Verificar status do jogo");
            System.out.println("6 - Limpar jogo (resetar as alterações)");
            System.out.println("7 - Finalizar jogo");
            System.out.println("8 - Sair");

            int option = readIntInRange("Opção: ", 1, 8);
            switch (option) {
                case 1 -> startGame(positions);
                case 2 -> inputNumber();
                case 3 -> removeNumber();
                case 4 -> showCurrentGame();
                case 5 -> showGameStatus();
                case 6 -> clearGame();
                case 7 -> finishGame();
                case 8 -> System.exit(0);
            }
        }
    }

    private static void startGame(final Map<String, String> cliPositions) {
        if (nonNull(board)) {
            System.out.println("O jogo já foi iniciado.");
            return;
        }
        final Map<String, String> positions = defaultPositionsFromDemo();
        positions.putAll(cliPositions);
        final List<List<Space>> spaces = new ArrayList<>();
        for (int i = 0; i < BOARD_LIMIT; i++) {
            spaces.add(new ArrayList<>());
            for (int j = 0; j < BOARD_LIMIT; j++) {
                final String key = "%s,%s".formatted(i, j);
                final String config = positions.get(key);
                final String safeConfig = (config == null)
                        ? (DEMO_SOLUTION[i][j] + "," + DEMO_GIVENS[i][j])
                        : config;
                final int expected = parseExpected(safeConfig, DEMO_SOLUTION[i][j]);
                final boolean fixed = parseFixed(safeConfig, DEMO_GIVENS[i][j]);
                spaces.get(i).add(new Space(expected, fixed));
            }
        }
        board = new Board(spaces);
        System.out.println("O jogo está pronto para começar!");
    }

    private static void inputNumber() {
        if (requireBoardNotNull()) return;
        int col = readIntInRange("Informe a coluna (0–8): ", 0, 8);
        int row = readIntInRange("Informe a linha (0–8): ", 0, 8);
        int value = readIntInRange("Informe o número (1–9): ", 1, 9);
        if (!board.changeValue(col, row, value)) {
            System.out.printf("A posição [%s,%s] tem um valor fixo.%n", col, row);
        }
    }

    private static void removeNumber() {
        if (requireBoardNotNull()) return;
        int col = readIntInRange("Informe a coluna (0–8): ", 0, 8);
        int row = readIntInRange("Informe a linha (0–8): ", 0, 8);
        if (!board.clearValue(col, row)) {
            System.out.printf("A posição [%s,%s] tem um valor fixo.%n", col, row);
        }
    }

    private static void showCurrentGame() {
        if (requireBoardNotNull()) return;
        final Object[] args = new Object[81];
        int argPos = 0;
        for (int i = 0; i < BOARD_LIMIT; i++) {
            for (List<Space> col : board.getSpaces()) {
                Integer value = col.get(i).getActual();
                args[argPos++] = " " + (isNull(value) ? " " : value);
            }
        }
        System.out.println("Seu jogo se encontra da seguinte forma:");
        System.out.printf(BOARD_TEMPLATE + "%n", args);
    }

    private static void showGameStatus() {
        if (requireBoardNotNull()) return;
        System.out.printf("Status atual: %s%n", board.getStatus().getLabel());
        System.out.println(board.hasErrors() ? "O jogo contém erros." : "O jogo não contém erros.");
    }

    private static void clearGame() {
        if (requireBoardNotNull()) return;
        String confirm = readYesNo("Tem certeza que deseja limpar seu jogo e perder todo seu progresso? (sim/não): ");
        if (confirm.equalsIgnoreCase("sim")) {
            board.reset();
            System.out.println("Jogo limpo!");
        }
    }

    private static void finishGame() {
        if (requireBoardNotNull()) return;
        if (board.gameIsFinished()) {
            System.out.println("Parabéns, você concluiu o jogo!");
            showCurrentGame();
            board = null;
        } else if (board.hasErrors()) {
            System.out.println("Seu jogo contém erros. Verifique o tabuleiro e ajuste-o.");
        } else {
            System.out.println("Você ainda precisa preencher algum espaço.");
        }
    }

    private static Map<String, String> buildPositionsFromArgs(String[] args) {
        if (args == null || args.length == 0) return new HashMap<>();
        Map<String, String> map = new HashMap<>();
        for (String a : args) {
            try {
                String[] parts = a.split(";");
                if (parts.length != 2) throw new IllegalArgumentException();
                String key = parts[0].trim();
                String val = parts[1].trim();
                if (!key.matches("\\d,\\d")) throw new IllegalArgumentException();
                if (!val.matches("\\d+,(?i:true|false)")) throw new IllegalArgumentException();
                map.put(key, val);
            } catch (Exception e) {
                System.out.printf("Argumento ignorado (formato inválido): \"%s\". Use \"i,j;valor,fixed\". Ex.: \"0,0;5,true\"%n", a);
            }
        }
        return map;
    }

    private static Map<String, String> defaultPositionsFromDemo() {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < BOARD_LIMIT; i++) {
            for (int j = 0; j < BOARD_LIMIT; j++) {
                map.put("%s,%s".formatted(i, j),
                        DEMO_SOLUTION[i][j] + "," + DEMO_GIVENS[i][j]);
            }
        }
        return map;
    }

    private static int parseExpected(String cfg, int fallback) {
        try {
            return Integer.parseInt(cfg.split(",")[0]);
        } catch (Exception e) {
            return fallback;
        }
    }

    private static boolean parseFixed(String cfg, boolean fallback) {
        try {
            return Boolean.parseBoolean(cfg.split(",")[1]);
        } catch (Exception e) {
            return fallback;
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = SC.nextLine().trim();
            try {
                int n = Integer.parseInt(line);
                if (n < min || n > max) {
                    System.out.printf("Informe um número entre %d e %d.%n", min, max);
                    continue;
                }
                return n;
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Tente novamente.");
            }
        }
    }

    private static String readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = SC.nextLine().trim();
            if (s.equalsIgnoreCase("sim") || s.equalsIgnoreCase("não") || s.equalsIgnoreCase("nao")) {
                return s.equalsIgnoreCase("nao") ? "não" : s;
            }
            System.out.println("Responda com 'sim' ou 'não'.");
        }
    }

    private static boolean requireBoardNotNull() {
        if (isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado.");
            return true;
        }
        return false;
    }
}
