package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

class GuessNumberGUI extends JFrame {

    private static final int MIN = 1;
    private static final int MAX = 100;

    private final JLabel statusLabel = new JLabel("Компьютер загадал число от 1 до 100.");
    private final JTextField inputField = new JTextField(10);
    private final JButton guessButton = new JButton("Проверить");
    private final JButton newGameButton = new JButton("Новая игра");
    private final JButton exitButton = new JButton("Выход");

    private int secret;
    private int attempts;

    public GuessNumberGUI() {
        super("Угадай число");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 180);
        setLocationRelativeTo(null);
        initLayout();
        initActions();
        startNewGame();
    }

    private void initLayout() {
        JPanel top = new JPanel(new BorderLayout());
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        top.add(statusLabel, BorderLayout.CENTER);
        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        center.add(new JLabel("Ваше число:"));
        center.add(inputField);
        center.add(guessButton);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottom.add(newGameButton);
        bottom.add(exitButton);
        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void initActions() {
        inputField.addActionListener(this::onGuess);
        guessButton.addActionListener(this::onGuess);
        newGameButton.addActionListener(e -> startNewGame());
        exitButton.addActionListener(e -> System.exit(0));
    }

    private void startNewGame() {
        secret = new Random().nextInt(MAX - MIN + 1) + MIN;
        attempts = 0;
        statusLabel.setText("Новая игра! Я загадал число от " + MIN + " до " + MAX + ".");
        inputField.setText("");
        inputField.setEnabled(true);
        guessButton.setEnabled(true);
        inputField.requestFocus();
        safeWrite("=== Новая игра. Загадано число в диапазоне " + MIN + "-" + MAX + " ===");
    }

    private void onGuess(ActionEvent e) {
        String text = inputField.getText();
        if (text == null) text = "";
        text = text.trim();
        if (text.isEmpty()) {
            showMessage("Введите число от " + MIN + " до " + MAX + ".");
            return;
        }

        Integer guess = parseIntOrNull(text);
        if (guess == null) {
            showMessage("Некорректный ввод. Нужен формат целого числа.");
            inputField.selectAll();
            inputField.requestFocus();
            return;
        }

        if (guess < MIN || guess > MAX) {
            showMessage("Число вне диапазона. Введите от " + MIN + " до " + MAX + ".");
            inputField.selectAll();
            inputField.requestFocus();
            return;
        }

        attempts++;
        safeWrite("Попытка " + attempts + ": " + guess);
        if (guess < secret) {
            statusLabel.setText("Больше. Попытка: " + attempts);
        } else if (guess > secret) {
            statusLabel.setText("Меньше. Попытка: " + attempts);
        } else {
            statusLabel.setText("Верно! Угадано за " + attempts + " попыток.");
            safeWrite("Угадано за [" + attempts + "] попыток");
            JOptionPane.showMessageDialog(
                    this,
                    "Поздравляю! Вы угадали число за " + attempts + " попыток.",
                    "Победа",
                    JOptionPane.INFORMATION_MESSAGE
            );
            inputField.setEnabled(false);
            guessButton.setEnabled(false);
        }
        inputField.selectAll();
        inputField.requestFocus();
    }

    private void showMessage(String msg) {
        statusLabel.setText(msg);
        Toolkit.getDefaultToolkit().beep();
    }

    private Integer parseIntOrNull(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void safeWrite(String line) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("log.txt", true))) {
            writer.write(line);
            writer.newLine();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ошибка записи в log.txt:\n" + ex.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GuessNumberGUI app = new GuessNumberGUI();
            app.setVisible(true);
        });
    }
}
