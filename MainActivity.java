package com.chessvision;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.widget.*;
import android.view.View;
import android.graphics.Bitmap;\nimport android.net.Uri;\nimport android.provider.MediaStore;\nimport android.graphics.ImageDecoder;

public class MainActivity extends Activity {
    private static final int CAPTURE_REQUEST = 41;\n    private static final int IMAGE_REQUEST = 42;
    private TextView status, fenView;
    private StockfishUci engine;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(22,28,22,22);
        layout.setBackgroundColor(0xff17212b);

        TextView title = new TextView(this);
        title.setText("ChessVision"); title.setTextSize(28); title.setTextColor(0xffffffff);
        layout.addView(title);

        status = new TextView(this);
        status.setText("Готово. Для захвата экрана нажми кнопку ниже.");
        status.setTextColor(0xffd5e4ef); status.setPadding(0,18,0,18);
        layout.addView(status);

        Button importImage = new Button(this);\n        importImage.setText("Распознать скриншот из галереи");\n        importImage.setOnClickListener(v -> { Intent pick = new Intent(Intent.ACTION_GET_CONTENT); pick.setType("image/*"); startActivityForResult(pick, IMAGE_REQUEST); });\n        layout.addView(importImage);\n\n        Button capture = new Button(this);
        capture.setText("Захватить экран");
        capture.setOnClickListener(v -> {
            MediaProjectionManager m = (MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
            startActivityForResult(m.createScreenCaptureIntent(), CAPTURE_REQUEST);
        });
        layout.addView(capture);

        Button startEngine = new Button(this);
        startEngine.setText("Запустить Stockfish (UCI)");
        startEngine.setOnClickListener(v -> {
            try {
                engine = new StockfishUci();
                engine.start();
                status.setText("Stockfish запущен. Нужен файл движка в app/src/main/assets/stockfish.");
            } catch(Exception e) { status.setText("Ошибка запуска движка: " + e.getMessage()); }
        });
        layout.addView(startEngine);

        Button analyze = new Button(this);
        analyze.setText("Анализ начальной позиции");
        analyze.setOnClickListener(v -> {
            if(engine==null) { status.setText("Сначала запусти Stockfish."); return; }
            engine.analyze("startpos", 12, result -> runOnUiThread(() -> status.setText(result)));
        });
        layout.addView(analyze);

        fenView = new TextView(this);
        fenView.setTextColor(0xffffffff);
        fenView.setText("FEN: rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        fenView.setPadding(0,20,0,0);
        layout.addView(fenView);
        setContentView(layout);
    }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==IMAGE_REQUEST && resultCode==RESULT_OK && data!=null) {\n            try {\n                Bitmap bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(), data.getData()));\n                BoardVision.Result r = BoardVision.scan(bitmap);\n                status.setText(r.message);\n                fenView.setText("Найдено занятых клеток: "+r.occupied+"\\nРаспознано: "+r.fen);\n            } catch(Exception e) { status.setText("Не удалось открыть изображение: "+e.getMessage()); }\n        } else if(requestCode==CAPTURE_REQUEST && resultCode==RESULT_OK && data!=null) {
            ScreenCapture.start(this, resultCode, data);
            status.setText("Разрешение получено. Захват экрана запускается; распознавание фигур ещё требует классификатора.");
        } else if(requestCode==CAPTURE_REQUEST) status.setText("Захват экрана отменён.");
    }
    @Override protected void onDestroy() { if(engine!=null) engine.stop(); super.onDestroy(); }
}
