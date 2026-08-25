package com.example;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class AppManager {

    private static AppManager instance;
    private final SharedPreferences prefs;
    private final List<AppItem> allApps = new ArrayList<>();
    private static final String PREF_NAME = "mini_app_store_prefs";
    private static final String KEY_INSTALLED_APPS = "installed_apps_set";

    public static synchronized AppManager getInstance(Context context) {
        if (instance == null) {
            instance = new AppManager(context.getApplicationContext());
        }
        return instance;
    }

    private AppManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        initCatalog();
    }

    private void initCatalog() {
        allApps.clear();

        // 1. Calculator Pro (Tools)
        allApps.add(new AppItem(
            "app_calculator",
            "Calculator Pro",
            "Studio Logic Labs",
            "Tools",
            R.drawable.ic_app_calculator,
            4.8f,
            "142K reviews",
            "5M+ downloads",
            "2.4 MB",
            "Simple, fast & elegant scientific calculator for all your daily calculations.",
            "Calculator Pro is a clean, lightweight, and modern calculator designed with precision and simplicity. Perfect for school, office, budgeting, and rapid daily arithmetic.\n\n" +
            "Key Features:\n" +
            "• Clean Material UI with clear high-contrast display\n" +
            "• Standard arithmetic (+, -, ×, ÷) with parentheses and percentages\n" +
            "• Instant calculation with dynamic preview\n" +
            "• Full expression history and backspace editing\n" +
            "• 100% offline — zero ads, zero tracking, under 3MB",
            Arrays.asList("High Precision Engine", "Parentheses Support", "Dynamic Preview", "Instant Reset"),
            CalculatorActivity.class,
            true,
            "v3.2.0",
            "Aug 20, 2026",
            "Rated for 3+"
        ));

        // 2. Notes App (Apps)
        allApps.add(new AppItem(
            "app_notes",
            "Notes App",
            "MindCraft Software",
            "Apps",
            R.drawable.ic_app_notes,
            4.7f,
            "98K reviews",
            "1M+ downloads",
            "3.1 MB",
            "Fast, beautiful, and distraction-free quick notepad for thoughts & ideas.",
            "Notes App gives you a quick and simple notepad editing experience when you write notes, memos, e-mails, shopping lists, and to-do checklists.\n\n" +
            "Key Features:\n" +
            "• Organize notes with custom color-coded categories\n" +
            "• Real-time search by title, tag, or note content\n" +
            "• Auto-timestamp tracking for last modification\n" +
            "• Lightweight JSON storage with complete offline privacy\n" +
            "• Clean cards layout with smooth entry animations",
            Arrays.asList("Category Tags", "Fast Search", "Offline Storage", "Instant Autosave"),
            NotesActivity.class,
            false,
            "v2.1.4",
            "Aug 15, 2026",
            "Rated for 3+"
        ));

        // 3. Tic Tac Toe (Games)
        allApps.add(new AppItem(
            "app_tictactoe",
            "Tic Tac Toe",
            "RetroArcade Studio",
            "Games",
            R.drawable.ic_app_tictactoe,
            4.9f,
            "280K reviews",
            "10M+ downloads",
            "1.8 MB",
            "Classic multiplayer & smart AI Tic-Tac-Toe puzzle game with neon graphics.",
            "Play Tic Tac Toe on your Android phone! No need to waste paper to play puzzle games now. Enjoy modern neon glowing visual effects and challenging AI opponent modes.\n\n" +
            "Key Features:\n" +
            "• 2 Game Modes: Single Player vs Smart AI, or 2 Players on same device\n" +
            "• Smart AI with strategic block & win heuristics\n" +
            "• Live Scoreboard tracking X Wins, O Wins, and Draws\n" +
            "• Glowing neon colors and smooth grid touch feedback\n" +
            "• Lightweight & instant launch",
            Arrays.asList("Smart AI Opponent", "2-Player Local Mode", "Score Tracking", "Neon Graphics"),
            TicTacToeActivity.class,
            true,
            "v4.0.1",
            "Aug 18, 2026",
            "Rated for Everyone"
        ));

        // 4. Flashlight (Utilities)
        allApps.add(new AppItem(
            "app_flashlight",
            "Flashlight",
            "Nova Utilities",
            "Utilities",
            R.drawable.ic_app_flashlight,
            4.6f,
            "64K reviews",
            "500K+ downloads",
            "1.2 MB",
            "Super bright torch with screen light presets, SOS strobe & camera LED support.",
            "Transform your device into a powerful ultra-bright flashlight instantly! Includes screen torch with customizable ambient color temperatures and an emergency SOS strobe beacon.\n\n" +
            "Key Features:\n" +
            "• One-tap high-power flashlight toggle with glowing indicator\n" +
            "• Screen light presets: Pure White, Warm Candle, Neon Blue, Emergency Red\n" +
            "• Emergency SOS beacon mode with flashing strobe timer\n" +
            "• Camera LED torch integration\n" +
            "• Ultra lightweight — under 2MB size",
            Arrays.asList("Camera LED Torch", "Screen Light Presets", "SOS Strobe Beacon", "Max Brightness Boost"),
            FlashlightActivity.class,
            false,
            "v1.8.0",
            "Aug 10, 2026",
            "Rated for 3+"
        ));

        // 5. 2048 (Games)
        allApps.add(new AppItem(
            "app_2048",
            "2048",
            "Gabriele Studio",
            "Games",
            R.drawable.ic_app_2048,
            4.9f,
            "510K reviews",
            "25M+ downloads",
            "2.2 MB",
            "Addictive number merge puzzle game. Swipe tiles and reach the 2048 tile!",
            "Join the numbers and get to the 2048 tile! The classic addictive mathematical sliding block puzzle that challenges your mind and logic.\n\n" +
            "Key Features:\n" +
            "• 4x4 Grid with smooth tile merging animations\n" +
            "• Swipe gesture controls + on-screen directional buttons for easy play\n" +
            "• Best High Score automatic saving\n" +
            "• Distinctive warm Material color levels for each number tile\n" +
            "• New Game restart and win celebration banner",
            Arrays.asList("Swipe & Button Controls", "High Score Persistence", "Offline Playable", "Material Tile Palette"),
            Game2048Activity.class,
            true,
            "v5.3.2",
            "Aug 22, 2026",
            "Rated for Everyone"
        ));
    }

    public List<AppItem> getAllApps() {
        return allApps;
    }

    public List<AppItem> getFeaturedApps() {
        List<AppItem> featured = new ArrayList<>();
        for (AppItem app : allApps) {
            if (app.isFeatured()) {
                featured.add(app);
            }
        }
        return featured;
    }

    public AppItem getAppById(String id) {
        for (AppItem app : allApps) {
            if (app.getId().equals(id)) return app;
        }
        return null;
    }

    public boolean isInstalled(String id) {
        Set<String> installed = prefs.getStringSet(KEY_INSTALLED_APPS, null);
        return installed != null && installed.contains(id);
    }

    public void installApp(String id) {
        Set<String> current = prefs.getStringSet(KEY_INSTALLED_APPS, new HashSet<>());
        Set<String> updated = new HashSet<>(current);
        updated.add(id);
        prefs.edit().putStringSet(KEY_INSTALLED_APPS, updated).apply();
    }

    public void uninstallApp(String id) {
        Set<String> current = prefs.getStringSet(KEY_INSTALLED_APPS, new HashSet<>());
        Set<String> updated = new HashSet<>(current);
        updated.remove(id);
        prefs.edit().putStringSet(KEY_INSTALLED_APPS, updated).apply();
    }

    public List<AppItem> getInstalledApps() {
        List<AppItem> installedList = new ArrayList<>();
        Set<String> installed = prefs.getStringSet(KEY_INSTALLED_APPS, null);
        if (installed != null) {
            for (AppItem app : allApps) {
                if (installed.contains(app.getId())) {
                    installedList.add(app);
                }
            }
        }
        return installedList;
    }

    public List<AppItem> searchAndFilter(String query, String category) {
        List<AppItem> result = new ArrayList<>();
        String q = query != null ? query.toLowerCase(Locale.getDefault()).trim() : "";
        boolean isAllCategory = category == null || category.equalsIgnoreCase("All");

        for (AppItem app : allApps) {
            boolean matchesCategory = isAllCategory || app.getCategory().equalsIgnoreCase(category);
            boolean matchesQuery = q.isEmpty() ||
                app.getName().toLowerCase(Locale.getDefault()).contains(q) ||
                app.getDeveloper().toLowerCase(Locale.getDefault()).contains(q) ||
                app.getCategory().toLowerCase(Locale.getDefault()).contains(q) ||
                app.getShortDescription().toLowerCase(Locale.getDefault()).contains(q);

            if (matchesCategory && matchesQuery) {
                result.add(app);
            }
        }
        return result;
    }
}
