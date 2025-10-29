package com.hendidev.rockpathpuzzle;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;

import java.util.*;

public class MainActivity extends AppCompatActivity {

    private EditText inputNumbersMeanCalc;
    private CardView resultCard;
    private TextView textMeanResult, textMedianResult, textModeResult;
    private Button btnCalculate, btnCopy, btnShare, btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputNumbersMeanCalc = findViewById(R.id.inputNumbersMeanCalc);
        resultCard = findViewById(R.id.resultCardMeanCalc);
        textMeanResult = findViewById(R.id.textMeanResult);
        textMedianResult = findViewById(R.id.textMedianResult);
        textModeResult = findViewById(R.id.textModeResult);
        btnCalculate = findViewById(R.id.btnCalculateMeanCalc);
        btnCopy = findViewById(R.id.btnCopyMeanCalc);
        btnShare = findViewById(R.id.btnShareMeanCalc);
        btnReset = findViewById(R.id.btnResetMeanCalc);

        btnCalculate.setOnClickListener(view -> {
            String inputStr = inputNumbersMeanCalc.getText().toString().trim();
            if (TextUtils.isEmpty(inputStr)) {
                inputNumbersMeanCalc.setError("Please enter a list of numbers!");
                return;
            }
            double[] numbers = parseNumbers(inputStr);
            if (numbers == null || numbers.length == 0) {
                inputNumbersMeanCalc.setError("Invalid input! Use commas or spaces between numbers.");
                return;
            }

            double mean = calculateMean(numbers);
            double median = calculateMedian(numbers);
            String mode = calculateMode(numbers);

            textMeanResult.setText("Mean: " + mean);
            textMedianResult.setText("Median: " + median);
            textModeResult.setText("Mode: " + mode);

            resultCard.setVisibility(View.VISIBLE);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        });

        btnReset.setOnClickListener(view -> {
            inputNumbersMeanCalc.setText("");
            resultCard.setVisibility(View.GONE);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        });

        btnCopy.setOnClickListener(view -> {
            String result = textMeanResult.getText().toString() + "\n"
                    + textMedianResult.getText().toString() + "\n"
                    + textModeResult.getText().toString();
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("MeanCalc Result", result);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(MainActivity.this, "Copied!", Toast.LENGTH_SHORT).show();
        });

        btnShare.setOnClickListener(view -> {
            String result = textMeanResult.getText().toString() + "\n"
                    + textMedianResult.getText().toString() + "\n"
                    + textModeResult.getText().toString();
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, result);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });
    }

    private double[] parseNumbers(String input) {
        input = input.replace(",", " ");
        String[] tokens = input.split("\\s+");
        List<Double> nums = new ArrayList<>();
        for (String t : tokens) {
            try {
                nums.add(Double.parseDouble(t));
            } catch (Exception e) {
                // skip invalid
            }
        }
        double[] array = new double[nums.size()];
        for (int i = 0; i < nums.size(); i++) array[i] = nums.get(i);
        return array;
    }

    private double calculateMean(double[] numbers) {
        double sum = 0;
        for (double n : numbers) sum += n;
        return numbers.length > 0 ? round(sum / numbers.length) : 0;
    }

    private double calculateMedian(double[] numbers) {
        double[] arr = numbers.clone();
        Arrays.sort(arr);
        int n = arr.length;
        if (n == 0) return 0;
        if (n % 2 == 1) return round(arr[n/2]);
        else return round((arr[n/2 - 1] + arr[n/2]) / 2.0);
    }

    private String calculateMode(double[] numbers) {
        Map<Double, Integer> freq = new HashMap<>();
        for (double n : numbers) freq.put(n, freq.getOrDefault(n, 0) + 1);
        int maxFreq = 0;
        for (int count : freq.values()) maxFreq = Math.max(maxFreq, count);
        List<Double> modes = new ArrayList<>();
        for (Map.Entry<Double, Integer> e : freq.entrySet()) {
            if (e.getValue() == maxFreq && maxFreq > 1) modes.add(e.getKey());
        }
        if (modes.isEmpty()) return "No mode";
        Collections.sort(modes);
        StringBuilder sb = new StringBuilder();
        for (double m : modes) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(round(m));
        }
        return sb.toString();
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}