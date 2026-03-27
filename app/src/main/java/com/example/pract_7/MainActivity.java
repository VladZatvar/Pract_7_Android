package com.example.pract_7;

import android.content.Context;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;

public class MainActivity extends AppCompatActivity {

    private static final String INTERNAL_FILE_NAME = "internal_text.txt";
    private static final String EXTERNAL_FILE_NAME = "external_text.txt";

    EditText etInput;
    TextView tvResult;

    Button btnSaveInternal;
    Button btnReadInternal;
    Button btnSaveExternal;
    Button btnReadExternal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etInput = findViewById(R.id.etInput);
        tvResult = findViewById(R.id.tvResult);

        btnSaveInternal = findViewById(R.id.btnSaveInternal);
        btnReadInternal = findViewById(R.id.btnReadInternal);
        btnSaveExternal = findViewById(R.id.btnSaveExternal);
        btnReadExternal = findViewById(R.id.btnReadExternal);

        btnSaveInternal.setOnClickListener(v -> saveToInternalStorage());
        btnReadInternal.setOnClickListener(v -> readFromInternalStorage());
        btnSaveExternal.setOnClickListener(v -> saveToExternalStorage());
        btnReadExternal.setOnClickListener(v -> readFromExternalStorage());
    }

    private void saveToInternalStorage() {
        String text = etInput.getText().toString().trim();

        if (text.isEmpty()) {
            Toast.makeText(this, "Введіть текст для збереження", Toast.LENGTH_SHORT).show();
            return;
        }

        try (FileOutputStream fos = openFileOutput(INTERNAL_FILE_NAME, Context.MODE_PRIVATE)) {
            fos.write(text.getBytes());
            Toast.makeText(this, "Файл збережено у внутрішню пам'ять", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Помилка збереження: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void readFromInternalStorage() {
        StringBuilder stringBuilder = new StringBuilder();

        try (FileInputStream fis = openFileInput(INTERNAL_FILE_NAME);
             InputStreamReader isr = new InputStreamReader(fis);
             BufferedReader br = new BufferedReader(isr)) {

            String line;
            while ((line = br.readLine()) != null) {
                stringBuilder.append(line).append("\n");
            }

            tvResult.setText(stringBuilder.toString().trim());
            Toast.makeText(this, "Файл прочитано з внутрішньої пам'яті", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            tvResult.setText("");
            Toast.makeText(this, "Помилка читання: файл не знайдено або недоступний", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void saveToExternalStorage() {
        String text = etInput.getText().toString().trim();

        if (text.isEmpty()) {
            Toast.makeText(this, "Введіть текст для збереження", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())) {
            Toast.makeText(this, "Зовнішня пам'ять недоступна для запису", Toast.LENGTH_LONG).show();
            return;
        }

        File externalDir = getExternalFilesDir(null);

        if (externalDir == null) {
            Toast.makeText(this, "Не вдалося отримати доступ до зовнішньої пам'яті", Toast.LENGTH_LONG).show();
            return;
        }

        File file = new File(externalDir, EXTERNAL_FILE_NAME);

        try (FileWriter writer = new FileWriter(file, false)) {
            writer.write(text);
            Toast.makeText(this, "Файл збережено у зовнішню пам'ять", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Помилка збереження у зовнішню пам'ять: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void readFromExternalStorage() {
        if (!Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())
                && !Environment.MEDIA_MOUNTED_READ_ONLY.equals(Environment.getExternalStorageState())) {
            Toast.makeText(this, "Зовнішня пам'ять недоступна для читання", Toast.LENGTH_LONG).show();
            return;
        }

        File externalDir = getExternalFilesDir(null);

        if (externalDir == null) {
            Toast.makeText(this, "Не вдалося отримати доступ до зовнішньої пам'яті", Toast.LENGTH_LONG).show();
            return;
        }

        File file = new File(externalDir, EXTERNAL_FILE_NAME);
        StringBuilder stringBuilder = new StringBuilder();

        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader isr = new InputStreamReader(fis);
             BufferedReader br = new BufferedReader(isr)) {

            String line;
            while ((line = br.readLine()) != null) {
                stringBuilder.append(line).append("\n");
            }

            tvResult.setText(stringBuilder.toString().trim());
            Toast.makeText(this, "Файл прочитано із зовнішньої пам'яті", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            tvResult.setText("");
            Toast.makeText(this, "Помилка читання із зовнішньої пам'яті", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}