package com.example.logbookexercise1;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private EditText displayEditText;
    private double operand1 = 0;
    private String currentOperator = "";
    private boolean waitingForSecondOperand = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        displayEditText = findViewById(R.id.displayEditText);

        // Set up click listeners for all number and control buttons
        setNumberButtonClickListeners();
        setOperatorButtonClickListeners();
        setControlButtonClickListeners();
    }

    // --- Button Click Listener Setup ---

    private void setNumberButtonClickListeners() {
        int[] numberButtonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        View.OnClickListener numberListener = v -> onNumberClicked(((Button) v).getText().toString());

        for (int id : numberButtonIds) {
            findViewById(id).setOnClickListener(numberListener);
        }
    }

    private void setOperatorButtonClickListeners() {
        int[] operatorButtonIds = {R.id.btnPlus, R.id.btnSubtract, R.id.btnMultiply, R.id.btnDivide};

        View.OnClickListener operatorListener = v -> onOperatorClicked(((Button) v).getText().toString());

        for (int id : operatorButtonIds) {
            findViewById(id).setOnClickListener(operatorListener);
        }
    }

    private void setControlButtonClickListeners() {
        findViewById(R.id.btnClear).setOnClickListener(v -> onClearClicked());
        findViewById(R.id.btnEquals).setOnClickListener(v -> onEqualsClicked());
    }

    // --- Core Logic Methods ---

    /**
     * Handles clicks on number buttons (0-9).
     * @param number The number string from the button.
     */
    private void onNumberClicked(String number) {
        String currentText = displayEditText.getText().toString();

        if (waitingForSecondOperand) {
            // Clear the display for the second operand
            displayEditText.setText(number);
            waitingForSecondOperand = false;
        } else {
            // Append the number to the current text
            if (currentText.equals("0") || currentText.equals("Error")) {
                displayEditText.setText(number);
            } else {
                displayEditText.append(number);
            }
        }
    }

    /**
     * Handles clicks on operator buttons (+, -, x, /).
     * @param operator The operator symbol.
     */
    private void onOperatorClicked(String operator) {
        // Check for valid input before storing the first operand
        if (displayEditText.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter a number first", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            operand1 = Double.parseDouble(displayEditText.getText().toString());
            currentOperator = operator;
            waitingForSecondOperand = true; // Prepare for the second operand input
        } catch (NumberFormatException e) {
            displayEditText.setText("Error");
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Handles the 'C' (Clear) button click.
     */
    private void onClearClicked() {
        displayEditText.setText("");
        operand1 = 0;
        currentOperator = "";
        waitingForSecondOperand = false;
    }

    /**
     * Handles the '=' (Equals) button click and performs the calculation.
     */
    private void onEqualsClicked() {
        if (currentOperator.isEmpty() || waitingForSecondOperand) {
            // No operation set or only one number entered
            return;
        }

        String secondOperandString = displayEditText.getText().toString();
        if (secondOperandString.isEmpty()) {
            displayEditText.setText("Error");
            return;
        }

        try {
            double operand2 = Double.parseDouble(secondOperandString);
            double result = 0;

            // Perform the calculation based on the stored operator
            switch (currentOperator) {
                case "+":
                    result = operand1 + operand2;
                    break;
                case "-":
                    result = operand1 - operand2;
                    break;
                case "x": // Multiplication
                    result = operand1 * operand2;
                    break;
                case "/": // Division
                    // Input validation check: Division by zero
                    if (operand2 == 0) {
                        displayEditText.setText("Error");
                        Toast.makeText(this, "Cannot divide by zero", Toast.LENGTH_LONG).show();
                        return;
                    }
                    result = operand1 / operand2;
                    break;
            }

            // Display the result, handling double/integer presentation
            displayResult(result);

            // Reset for the next calculation, making the result the new operand1
            operand1 = result;
            currentOperator = "";
            waitingForSecondOperand = false;

        } catch (NumberFormatException e) {
            displayEditText.setText("Error");
            Toast.makeText(this, "Invalid input for calculation", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Displays the result, ensuring a clean display for whole numbers.
     * @param result The calculated result.
     */
    private void displayResult(double result) {
        if (result == (long) result) {
            // If the result is a whole number, display it as an integer (e.g., 5.0 -> 5)
            displayEditText.setText(String.valueOf((long) result));
        } else {
            // Otherwise, display it with decimal precision
            displayEditText.setText(String.valueOf(result));
        }
    }
}