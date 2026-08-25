package com.example;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;

public class CalculatorActivity extends AppCompatActivity {

    private TextView tvExpression;
    private TextView tvResult;
    private StringBuilder currentExpression = new StringBuilder();
    private boolean isResultShown = false;
    private int openBracketsCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        TextView btnHistory = findViewById(R.id.btnHistory);
        btnHistory.setOnClickListener(v -> {
            currentExpression.setLength(0);
            tvExpression.setText("");
            tvResult.setText("0");
            isResultShown = false;
            Toast.makeText(this, "Display reset", Toast.LENGTH_SHORT).show();
        });

        setupKeypad();
    }

    private void setupKeypad() {
        int[] numberIds = {
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        for (int id : numberIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> {
                String digit = ((Button) v).getText().toString();
                if (isResultShown) {
                    currentExpression.setLength(0);
                    isResultShown = false;
                }
                currentExpression.append(digit);
                updateDisplay();
            });
        }

        findViewById(R.id.btnDot).setOnClickListener(v -> {
            if (isResultShown) {
                currentExpression.setLength(0);
                currentExpression.append("0");
                isResultShown = false;
            }
            if (currentExpression.length() == 0) {
                currentExpression.append("0.");
            } else {
                currentExpression.append(".");
            }
            updateDisplay();
        });

        findViewById(R.id.btnPlus).setOnClickListener(v -> appendOperator("+"));
        findViewById(R.id.btnMinus).setOnClickListener(v -> appendOperator("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> appendOperator("×"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> appendOperator("÷"));
        findViewById(R.id.btnPercent).setOnClickListener(v -> appendOperator("%"));

        findViewById(R.id.btnBracket).setOnClickListener(v -> {
            if (isResultShown) isResultShown = false;
            if (openBracketsCount == 0 || endsWithOperator()) {
                currentExpression.append("(");
                openBracketsCount++;
            } else {
                currentExpression.append(")");
                openBracketsCount--;
            }
            updateDisplay();
        });

        findViewById(R.id.btnC).setOnClickListener(v -> {
            currentExpression.setLength(0);
            openBracketsCount = 0;
            isResultShown = false;
            tvExpression.setText("");
            tvResult.setText("0");
        });

        findViewById(R.id.btnDelete).setOnClickListener(v -> {
            if (isResultShown) {
                currentExpression.setLength(0);
                tvExpression.setText("");
                tvResult.setText("0");
                isResultShown = false;
                return;
            }
            if (currentExpression.length() > 0) {
                char last = currentExpression.charAt(currentExpression.length() - 1);
                if (last == '(') openBracketsCount--;
                if (last == ')') openBracketsCount++;
                currentExpression.deleteCharAt(currentExpression.length() - 1);
                updateDisplay();
            }
        });

        findViewById(R.id.btnEquals).setOnClickListener(v -> calculateResult());
    }

    private void appendOperator(String op) {
        if (isResultShown) {
            isResultShown = false;
        }
        if (currentExpression.length() == 0 && !op.equals("-")) {
            currentExpression.append("0");
        }
        if (endsWithOperator()) {
            currentExpression.deleteCharAt(currentExpression.length() - 1);
        }
        currentExpression.append(op);
        updateDisplay();
    }

    private boolean endsWithOperator() {
        if (currentExpression.length() == 0) return false;
        char c = currentExpression.charAt(currentExpression.length() - 1);
        return c == '+' || c == '-' || c == '×' || c == '÷' || c == '%';
    }

    private void updateDisplay() {
        tvExpression.setText(currentExpression.toString());
        if (currentExpression.length() > 0 && !endsWithOperator()) {
            try {
                double res = evaluateExpression(currentExpression.toString());
                DecimalFormat df = new DecimalFormat("#.########");
                tvResult.setText(df.format(res));
            } catch (Exception e) {
                // keep current text
            }
        }
    }

    private void calculateResult() {
        if (currentExpression.length() == 0) return;
        try {
            while (openBracketsCount > 0) {
                currentExpression.append(")");
                openBracketsCount--;
            }
            double res = evaluateExpression(currentExpression.toString());
            DecimalFormat df = new DecimalFormat("#.########");
            String resultStr = df.format(res);
            tvExpression.setText(currentExpression.toString() + " =");
            tvResult.setText(resultStr);
            currentExpression.setLength(0);
            currentExpression.append(resultStr);
            isResultShown = true;
        } catch (Exception e) {
            tvResult.setText("Error");
            isResultShown = true;
        }
    }

    private double evaluateExpression(String expression) {
        String sanitized = expression.replace("×", "*").replace("÷", "/");
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < sanitized.length()) ? sanitized.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < sanitized.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) {
                        double divisor = parseFactor();
                        if (divisor == 0) throw new RuntimeException("Division by zero");
                        x /= divisor;
                    } else if (eat('%')) x = x * (parseFactor() / 100.0);
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(sanitized.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected character: " + (char) ch);
                }
                return x;
            }
        }.parse();
    }
}
