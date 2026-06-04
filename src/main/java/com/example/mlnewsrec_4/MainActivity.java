package com.example.mlnewsrec_4;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;

import java.io.IOException;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ImageView imageView;
    private TextView resultText;
    private Bitmap selectedBitmap;

    private static final int PICK_IMAGE_REQUEST = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imageView = findViewById(R.id.imageView);
        resultText = findViewById(R.id.resultText);
        Button btnSelectImage = findViewById(R.id.btnSelectImage);

        btnSelectImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE_REQUEST);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                selectedBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                imageView.setImageBitmap(selectedBitmap);
                analyzeImage(selectedBitmap);
            } catch (IOException e) {
                resultText.setText("Ошибка загрузки фото");
            }
        }
    }

    private void analyzeImage(Bitmap bitmap) {
        resultText.setText("🔍 Анализ фото...");

        InputImage image = InputImage.fromBitmap(bitmap, 0);
        ImageLabeler labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS);

        labeler.process(image)
                .addOnSuccessListener(labels -> {
                    String recommendation = getRecommendation(labels);
                    resultText.setText(recommendation);
                })
                .addOnFailureListener(e -> {
                    resultText.setText("Ошибка: " + e.getMessage());
                });
    }

    private String getRecommendation(List<ImageLabel> labels) {
        if (labels.isEmpty()) {
            return "Не удалось распознать объекты";
        }

        // Получаем первый (самый вероятный) объект
        String topLabel = labels.get(0).getText().toLowerCase();

        String category;

        if (topLabel.contains("sport") || topLabel.contains("ball") || topLabel.contains("football") ||
                topLabel.contains("basketball") || topLabel.contains("tennis")) {
            category = "🏃‍♂️ СПОРТ";
        }
        else if (topLabel.contains("phone") || topLabel.contains("computer") || topLabel.contains("laptop") ||
                topLabel.contains("robot") || topLabel.contains("screen") || topLabel.contains("tv")) {
            category = "💻 ТЕХНОЛОГИИ";
        }
        else if (topLabel.contains("person") || topLabel.contains("people") || topLabel.contains("face")) {
            category = "👥 ЛЮДИ / ПОЛИТИКА";
        }
        else if (topLabel.contains("car") || topLabel.contains("vehicle") || topLabel.contains("bike")) {
            category = "🚗 АВТО";
        }
        else if (topLabel.contains("food") || topLabel.contains("fruit") || topLabel.contains("meal")) {
            category = "🍕 ЕДА";
        }
        else if (topLabel.contains("cat") || topLabel.contains("dog") || topLabel.contains("animal")) {
            category = "🐕 ЖИВОТНЫЕ";
        }
        else {
            category = "📰 ДРУГОЕ";
        }

        // Формируем результат
        StringBuilder result = new StringBuilder();
        result.append("📊 РЕКОМЕНДАЦИЯ НОВОСТЕЙ:\n\n");
        result.append("🏷️ Категория: ").append(category).append("\n\n");
        result.append("📸 Распознано:\n");

        for (int i = 0; i < Math.min(3, labels.size()); i++) {
            ImageLabel label = labels.get(i);
            result.append("• ").append(label.getText())
                    .append(" (").append(Math.round(label.getConfidence() * 100)).append("%)\n");
        }

        return result.toString();
    }
}