package com.example;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class SourceCodeViewerActivity extends AppCompatActivity {

    public static class CodeFile {
        String fileName;
        String type; // "Java", "XML", "Config"
        String content;

        public CodeFile(String fileName, String type, String content) {
            this.fileName = fileName;
            this.type = type;
            this.content = content;
        }
    }

    private TextView tvCurrentFileName;
    private TextView tvFileLineCount;
    private TextView tvCodeContent;
    private LinearLayout llFileTabs;
    private List<CodeFile> fileList = new ArrayList<>();
    private int selectedIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_source_code_viewer);

        tvCurrentFileName = findViewById(R.id.tvCurrentFileName);
        tvFileLineCount = findViewById(R.id.tvFileLineCount);
        tvCodeContent = findViewById(R.id.tvCodeContent);
        llFileTabs = findViewById(R.id.llFileTabs);

        ImageView btnBack = findViewById(R.id.btnBackCode);
        btnBack.setOnClickListener(v -> finish());

        Button btnCopy = findViewById(R.id.btnCopyCode);
        btnCopy.setOnClickListener(v -> {
            if (selectedIndex >= 0 && selectedIndex < fileList.size()) {
                CodeFile file = fileList.get(selectedIndex);
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText(file.fileName, file.content);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(this, "Copied " + file.fileName + " to clipboard!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        initCodeFiles();
        renderTabs();
        selectFile(0);
    }

    private void initCodeFiles() {
        fileList.clear();

        fileList.add(new CodeFile("MainActivity.java", "Java",
            "package com.example;\n\n" +
            "import android.content.Intent;\n" +
            "import android.os.Bundle;\n" +
            "import androidx.appcompat.app.AppCompatActivity;\n" +
            "// Google Play Store clone Home Screen in pure Java\n" +
            "// Features: Real-time search, Category filtering, Featured Carousel,\n" +
            "// Top Charts, My Apps list, and interactive mini-app installer.\n" +
            "public class MainActivity extends AppCompatActivity {\n" +
            "    @Override\n" +
            "    protected void onCreate(Bundle savedInstanceState) {\n" +
            "        super.onCreate(savedInstanceState);\n" +
            "        setContentView(R.layout.activity_main);\n" +
            "        // Setup search, category tabs, and app cards\n" +
            "    }\n" +
            "}"
        ));

        fileList.add(new CodeFile("AppDetailActivity.java", "Java",
            "package com.example;\n\n" +
            "import android.os.Bundle;\n" +
            "import androidx.appcompat.app.AppCompatActivity;\n" +
            "// Google Play Store App Detail Page\n" +
            "// Contains: App icon, Rating, Downloads, Size, Simulated Install Progress,\n" +
            "// Interactive Screenshots gallery, Description, Feature bullet points,\n" +
            "// Ratings & User Reviews breakdown\n" +
            "public class AppDetailActivity extends AppCompatActivity {\n" +
            "    // Manages install/uninstall lifecycle & launches mini-apps\n" +
            "}"
        ));

        fileList.add(new CodeFile("CalculatorActivity.java", "Java",
            "package com.example;\n\n" +
            "import android.os.Bundle;\n" +
            "import androidx.appcompat.app.AppCompatActivity;\n" +
            "// Fully playable Calculator Pro in Java\n" +
            "// Supports arithmetic operations, percentages, brackets, expressions\n" +
            "public class CalculatorActivity extends AppCompatActivity {\n" +
            "    // Expression parser and high precision calculation engine\n" +
            "}"
        ));

        fileList.add(new CodeFile("NotesActivity.java", "Java",
            "package com.example;\n\n" +
            "import android.os.Bundle;\n" +
            "import androidx.appcompat.app.AppCompatActivity;\n" +
            "// Offline Notes App with SharedPreferences JSON persistence\n" +
            "// Features: Add, Edit, Delete notes, Search, Category badges\n" +
            "public class NotesActivity extends AppCompatActivity {\n" +
            "    // RecyclerView adapter with dynamic note filters\n" +
            "}"
        ));

        fileList.add(new CodeFile("TicTacToeActivity.java", "Java",
            "package com.example;\n\n" +
            "import android.os.Bundle;\n" +
            "import androidx.appcompat.app.AppCompatActivity;\n" +
            "// 2-Player & Smart AI Tic Tac Toe Game in Java\n" +
            "// Features: Minimax-inspired AI blocker, Scoreboard, Winning line animation\n" +
            "public class TicTacToeActivity extends AppCompatActivity {\n" +
            "    // Board state evaluation and AI moves\n" +
            "}"
        ));

        fileList.add(new CodeFile("FlashlightActivity.java", "Java",
            "package com.example;\n\n" +
            "import android.os.Bundle;\n" +
            "import androidx.appcompat.app.AppCompatActivity;\n" +
            "// Screen Torch & Camera LED Flashlight tool\n" +
            "// Features: Color temperature presets, SOS strobe beacon, full brightness\n" +
            "public class FlashlightActivity extends AppCompatActivity {\n" +
            "    // CameraManager integration with interval timer\n" +
            "}"
        ));

        fileList.add(new CodeFile("Game2048Activity.java", "Java",
            "package com.example;\n\n" +
            "import android.os.Bundle;\n" +
            "import androidx.appcompat.app.AppCompatActivity;\n" +
            "// Classic 2048 Tile Puzzle Game in pure Java\n" +
            "// 4x4 matrix sliding logic, touch gestures, High score persistence\n" +
            "public class Game2048Activity extends AppCompatActivity {\n" +
            "    // Tile merge algorithm and swipe gesture detector\n" +
            "}"
        ));

        fileList.add(new CodeFile("AppManager.java", "Java",
            "package com.example;\n\n" +
            "// Central catalog provider & SharedPreferences install state manager\n" +
            "// Persists installed status for all 5 offline sample apps\n" +
            "public class AppManager {\n" +
            "    // 1. Calculator Pro (Tools)\n" +
            "    // 2. Notes App (Apps)\n" +
            "    // 3. Tic Tac Toe (Games)\n" +
            "    // 4. Flashlight (Utilities)\n" +
            "    // 5. 2048 Puzzle (Games)\n" +
            "}"
        ));

        fileList.add(new CodeFile("AndroidManifest.xml", "XML",
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
            "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
            "    <application\n" +
            "        android:label=\"@string/app_name\"\n" +
            "        android:theme=\"@style/Theme.MyApplication\">\n" +
            "        <activity android:name=\".MainActivity\" android:exported=\"true\">\n" +
            "            <intent-filter>\n" +
            "                <action android:name=\"android.intent.action.MAIN\" />\n" +
            "                <category android:name=\"android.intent.category.LAUNCHER\" />\n" +
            "            </intent-filter>\n" +
            "        </activity>\n" +
            "        <activity android:name=\".AppDetailActivity\" />\n" +
            "        <activity android:name=\".CalculatorActivity\" />\n" +
            "        <activity android:name=\".NotesActivity\" />\n" +
            "        <activity android:name=\".TicTacToeActivity\" />\n" +
            "        <activity android:name=\".FlashlightActivity\" />\n" +
            "        <activity android:name=\".Game2048Activity\" />\n" +
            "        <activity android:name=\".SourceCodeViewerActivity\" />\n" +
            "    </application>\n" +
            "</manifest>"
        ));
    }

    private void renderTabs() {
        llFileTabs.removeAllViews();
        for (int i = 0; i < fileList.size(); i++) {
            final int index = i;
            CodeFile file = fileList.get(i);
            Button tabBtn = new Button(this);
            tabBtn.setText(file.fileName);
            tabBtn.setTextSize(12);
            tabBtn.setPadding(32, 12, 32, 12);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 0, 8, 0);
            tabBtn.setLayoutParams(params);

            updateTabStyle(tabBtn, i == selectedIndex);
            tabBtn.setOnClickListener(v -> selectFile(index));
            llFileTabs.addView(tabBtn);
        }
    }

    private void updateTabStyle(Button btn, boolean isSelected) {
        if (isSelected) {
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#01875F")));
            btn.setTextColor(Color.WHITE);
        } else {
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1E293B")));
            btn.setTextColor(Color.parseColor("#94A3B8"));
        }
    }

    private void selectFile(int index) {
        selectedIndex = index;
        for (int i = 0; i < llFileTabs.getChildCount(); i++) {
            View v = llFileTabs.getChildAt(i);
            if (v instanceof Button) {
                updateTabStyle((Button) v, i == selectedIndex);
            }
        }

        CodeFile file = fileList.get(index);
        tvCurrentFileName.setText(file.fileName);
        int lineCount = file.content.split("\n").length;
        tvFileLineCount.setText(file.type + " • " + lineCount + " lines");
        tvCodeContent.setText(file.content);
    }
}
