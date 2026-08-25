package com.example;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class AppDetailActivity extends AppCompatActivity {

    public static final String EXTRA_APP_ID = "extra_app_id";

    private AppItem appItem;
    private AppManager appManager;
    private boolean isInstalled = false;
    private boolean isInstalling = false;

    private ImageView ivIcon;
    private TextView tvTitle, tvDeveloper, tvRating, tvReviewCount, tvDownloads, tvContentRating, tvSize;
    private TextView tvFullDesc, tvVersion, tvUpdated, tvInfoDeveloper;
    private LinearLayout llFeatureTags, llInstallProgress;
    private TextView tvProgressText;
    private ProgressBar pbInstall;
    private Button btnPrimaryAction, btnUninstall;
    private RecyclerView rvScreenshots;

    private final Handler installHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_detail);

        appManager = AppManager.getInstance(this);

        String appId = getIntent().getStringExtra(EXTRA_APP_ID);
        if (appId != null) {
            appItem = appManager.getAppById(appId);
        }

        if (appItem == null) {
            Toast.makeText(this, "App not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        populateData();
    }

    private void initViews() {
        ImageView btnBack = findViewById(R.id.btnBackDetail);
        btnBack.setOnClickListener(v -> finish());

        ImageView btnShare = findViewById(R.id.btnShareApp);
        btnShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, appItem.getName());
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out " + appItem.getName() + " on Mini App Store! Offline and lightweight.");
            startActivity(Intent.createChooser(shareIntent, "Share " + appItem.getName()));
        });

        ivIcon = findViewById(R.id.ivDetailIcon);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvDeveloper = findViewById(R.id.tvDetailDeveloper);
        tvRating = findViewById(R.id.tvDetailRating);
        tvReviewCount = findViewById(R.id.tvDetailReviewCount);
        tvDownloads = findViewById(R.id.tvDetailDownloads);
        tvContentRating = findViewById(R.id.tvDetailContentRating);
        tvSize = findViewById(R.id.tvDetailSize);
        tvFullDesc = findViewById(R.id.tvDetailFullDesc);
        tvVersion = findViewById(R.id.tvInfoVersion);
        tvUpdated = findViewById(R.id.tvInfoUpdated);
        tvInfoDeveloper = findViewById(R.id.tvInfoDeveloper);

        llFeatureTags = findViewById(R.id.llFeatureTags);
        llInstallProgress = findViewById(R.id.llInstallProgress);
        tvProgressText = findViewById(R.id.tvInstallProgressText);
        pbInstall = findViewById(R.id.pbInstall);

        btnPrimaryAction = findViewById(R.id.btnPrimaryAction);
        btnUninstall = findViewById(R.id.btnUninstallDetail);

        rvScreenshots = findViewById(R.id.rvScreenshots);
        rvScreenshots.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        btnPrimaryAction.setOnClickListener(v -> {
            if (isInstalling) return;

            if (isInstalled) {
                // Launch the real mini-app!
                if (appItem.getTargetActivityClass() != null) {
                    Intent intent = new Intent(this, appItem.getTargetActivityClass());
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Opening " + appItem.getName(), Toast.LENGTH_SHORT).show();
                }
            } else {
                // Simulate install progress
                startSimulatedInstall();
            }
        });

        btnUninstall.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Uninstall " + appItem.getName() + "?")
                .setMessage("Do you want to uninstall this application?")
                .setPositiveButton("Uninstall", (dialog, which) -> {
                    appManager.uninstallApp(appItem.getId());
                    updateInstalledState();
                    Toast.makeText(this, appItem.getName() + " uninstalled", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
        });
    }

    private void populateData() {
        ivIcon.setImageResource(appItem.getIconResId());
        tvTitle.setText(appItem.getName());
        tvDeveloper.setText(appItem.getDeveloper());
        tvRating.setText(String.format("%.1f", appItem.getRating()));
        tvReviewCount.setText(appItem.getReviewCount());
        tvDownloads.setText(appItem.getDownloads());
        tvContentRating.setText(appItem.getContentRating());
        tvSize.setText(appItem.getSize());
        tvFullDesc.setText(appItem.getFullDescription());
        tvVersion.setText(appItem.getVersion());
        tvUpdated.setText(appItem.getUpdatedDate());
        tvInfoDeveloper.setText(appItem.getDeveloper());

        // Highlight tags
        llFeatureTags.removeAllViews();
        for (String feature : appItem.getFeatures()) {
            TextView tagView = new TextView(this);
            tagView.setText("✓  " + feature);
            tagView.setTextColor(Color.parseColor("#15803D"));
            tagView.setTextSize(13);
            tagView.setPadding(0, 4, 0, 4);
            llFeatureTags.addView(tagView);
        }

        // Screenshots
        rvScreenshots.setAdapter(new ScreenshotsAdapter(appItem));

        updateInstalledState();
    }

    private void updateInstalledState() {
        isInstalled = appManager.isInstalled(appItem.getId());
        if (isInstalled) {
            btnPrimaryAction.setText("Open");
            btnPrimaryAction.setBackgroundResource(R.drawable.bg_btn_green);
            btnUninstall.setVisibility(View.VISIBLE);
            llInstallProgress.setVisibility(View.GONE);
        } else {
            btnPrimaryAction.setText("Install");
            btnPrimaryAction.setBackgroundResource(R.drawable.bg_btn_green);
            btnUninstall.setVisibility(View.GONE);
            llInstallProgress.setVisibility(View.GONE);
        }
    }

    private void startSimulatedInstall() {
        isInstalling = true;
        btnPrimaryAction.setEnabled(false);
        btnPrimaryAction.setText("Installing...");
        llInstallProgress.setVisibility(View.VISIBLE);
        pbInstall.setProgress(15);
        tvProgressText.setText("Downloading... 15%");

        installHandler.postDelayed(() -> {
            pbInstall.setProgress(55);
            tvProgressText.setText("Downloading... 55%");
        }, 500);

        installHandler.postDelayed(() -> {
            pbInstall.setProgress(90);
            tvProgressText.setText("Installing " + appItem.getName() + "...");
        }, 1100);

        installHandler.postDelayed(() -> {
            pbInstall.setProgress(100);
            isInstalling = false;
            btnPrimaryAction.setEnabled(true);
            appManager.installApp(appItem.getId());
            updateInstalledState();
            Toast.makeText(this, "🎉 " + appItem.getName() + " installed successfully!", Toast.LENGTH_LONG).show();
        }, 1600);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (appItem != null) {
            updateInstalledState();
        }
    }

    private static class ScreenshotsAdapter extends RecyclerView.Adapter<ScreenshotsAdapter.ScreenshotViewHolder> {
        private final AppItem app;

        ScreenshotsAdapter(AppItem app) {
            this.app = app;
        }

        @NonNull
        @Override
        public ScreenshotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_screenshot, parent, false);
            return new ScreenshotViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ScreenshotViewHolder holder, int position) {
            holder.ivIcon.setImageResource(app.getIconResId());
            if (position == 0) {
                holder.tvTitle.setText(app.getName());
                holder.tvSubtitle.setText("Clean & Responsive UI");
                holder.tvMockContent.setText("★ " + app.getRating() + " • " + app.getDownloads());
            } else if (position == 1) {
                holder.tvTitle.setText("Fast Performance");
                holder.tvSubtitle.setText("100% Offline & Private");
                holder.tvMockContent.setText("⚡ " + app.getSize() + "\nNo internet needed");
            } else {
                holder.tvTitle.setText("Material 3 Style");
                holder.tvSubtitle.setText("Full Screen Support");
                holder.tvMockContent.setText("✓ " + (app.getFeatures().size() > 0 ? app.getFeatures().get(0) : "Verified"));
            }
        }

        @Override
        public int getItemCount() {
            return 3;
        }

        static class ScreenshotViewHolder extends RecyclerView.ViewHolder {
            ImageView ivIcon;
            TextView tvTitle, tvSubtitle, tvMockContent;

            ScreenshotViewHolder(View v) {
                super(v);
                ivIcon = v.findViewById(R.id.ivScreenshotIcon);
                tvTitle = v.findViewById(R.id.tvScreenshotTitle);
                tvSubtitle = v.findViewById(R.id.tvScreenshotSubtitle);
                tvMockContent = v.findViewById(R.id.tvMockContent);
            }
        }
    }
}
