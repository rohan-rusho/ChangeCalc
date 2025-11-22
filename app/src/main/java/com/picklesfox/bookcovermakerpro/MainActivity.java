package com.picklesfox.bookcovermakerpro;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText inputAmountDue, inputAmountPaid;
    private AppCompatButton btnCalculateChange, btnCopyChange, btnShareChange, btnResetChange;
    private CardView resultCardChangeCalc;
    private TextView textChangeResult;

    private String changeResultString = "";

    // US currency denominations: $100, $50, $20, $10, $5, $1, 25c, 10c, 5c, 1c.
    private static final int[] denominations = {
            10000, 5000, 2000, 1000, 500, 100, 25, 10, 5, 1 };
    private static final String[] denominationNames = {
            "$100 Bill", "$50 Bill", "$20 Bill", "$10 Bill",
            "$5 Bill", "$1 Bill", "25¢ Coin", "10¢ Coin", "5¢ Coin", "1¢ Coin" };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputAmountDue = findViewById(R.id.inputAmountDue);
        inputAmountPaid = findViewById(R.id.inputAmountPaid);
        btnCalculateChange = findViewById(R.id.btnCalculateChange);
        btnCopyChange = findViewById(R.id.btnCopyChange);
        btnShareChange = findViewById(R.id.btnShareChange);
        btnResetChange = findViewById(R.id.btnResetChange);
        resultCardChangeCalc = findViewById(R.id.resultCardChangeCalc);
        textChangeResult = findViewById(R.id.textChangeResult);

        btnCalculateChange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateChange();
            }
        });

        btnCopyChange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyChangeResult();
            }
        });

        btnShareChange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareChangeResult();
            }
        });

        btnResetChange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetChangeResult();
            }
        });
    }

    private void calculateChange() {
        String dueStr = inputAmountDue.getText().toString().trim();
        String paidStr = inputAmountPaid.getText().toString().trim();

        if (TextUtils.isEmpty(dueStr) || TextUtils.isEmpty(paidStr)) {
            Toast.makeText(this, "Please enter both amounts", Toast.LENGTH_SHORT).show();
            return;
        }

        double due, paid;
        try {
            due = Double.parseDouble(dueStr);
            paid = Double.parseDouble(paidStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
            return;
        }

        if (paid < due) {
            Toast.makeText(this, "Amount paid should be at least the amount due!", Toast.LENGTH_SHORT).show();
            return;
        }

        double change = paid - due;

        // Convert to cents for calculation
        int changeCents = (int) Math.round(change * 100);

        // Compose breakdown
        StringBuilder resultBuilder = new StringBuilder();
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.getDefault());
        resultBuilder.append("Change due: ").append(currency.format(change)).append("\n");

        for (int i = 0; i < denominations.length; i++) {
            int count = changeCents / denominations[i];
            if (count > 0) {
                resultBuilder.append(denominationNames[i]).append(": ").append(count).append("\n");
                changeCents = changeCents % denominations[i];
            }
        }
        if(change == 0){
            resultBuilder.append("No change due.");
        }
        changeResultString = resultBuilder.toString().trim();
        textChangeResult.setText(changeResultString);
        resultCardChangeCalc.setVisibility(View.VISIBLE);
    }

    private void copyChangeResult() {
        if (TextUtils.isEmpty(changeResultString)) {
            Toast.makeText(this, "Nothing to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("ChangeCalc Result", changeResultString);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareChangeResult() {
        if (TextUtils.isEmpty(changeResultString)) {
            Toast.makeText(this, "Nothing to share", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, changeResultString);
        startActivity(Intent.createChooser(shareIntent, "Share ChangeCalc Result"));
    }

    private void resetChangeResult() {
        inputAmountDue.setText("");
        inputAmountPaid.setText("");
        changeResultString = "";
        textChangeResult.setText("Change breakdown will appear here!");
        resultCardChangeCalc.setVisibility(View.GONE);
    }
}