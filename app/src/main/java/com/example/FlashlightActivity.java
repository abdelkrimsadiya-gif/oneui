package com.example;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.hardware.camera2.CameraManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class FlashlightActivity extends AppCompatActivity {

    private boolean isTorchOn = false;
    private boolean isStrobeMode = false;
    private int selectedLightColor = Color.parseColor("#FFFFFF");

    private LinearLayout llRoot;
    private View viewGlow;
    private FloatingActionButton fabToggle;
    private TextView tvStatus;
    private Button btnStrobe;

    private CameraManager cameraManager;
    private String cameraId;
    private final Handler strobeHandler = new Handler();
    private boolean strobeState = false;

    private final Runnable strobeRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isStrobeMode) return;
            strobeState = !strobeState;
            applyScreenTorch(strobeState);
            strobeHandler.postDelayed(this, 200);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flashlight);

        llRoot = findViewById(R.id.llFlashlightRoot);
        viewGlow = findViewById(R.id.viewTorchGlow);
        fabToggle = findViewById(R.id.fabTorchToggle);
        tvStatus = findViewById(R.id.tvTorchStatus);
        btnStrobe = findViewById(R.id.btnStrobe);

        ImageView btnBack = findViewById(R.id.btnBackFlashlight);
        btnBack.setOnClickListener(v -> finish());

        initCameraTorch();

        fabToggle.setOnClickListener(v -> toggleTorch());

        findViewById(R.id.btnColorWhite).setOnClickListener(v -> {
            selectedLightColor = Color.parseColor("#FFFFFF");
            if (isTorchOn) applyScreenTorch(true);
            Toast.makeText(this, "White light selected", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnColorWarm).setOnClickListener(v -> {
            selectedLightColor = Color.parseColor("#FDE047");
            if (isTorchOn) applyScreenTorch(true);
            Toast.makeText(this, "Warm light selected", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnColorBlue).setOnClickListener(v -> {
            selectedLightColor = Color.parseColor("#38BDF8");
            if (isTorchOn) applyScreenTorch(true);
            Toast.makeText(this, "Neon Blue light selected", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnColorRed).setOnClickListener(v -> {
            selectedLightColor = Color.parseColor("#EF4444");
            if (isTorchOn) applyScreenTorch(true);
            Toast.makeText(this, "SOS Red light selected", Toast.LENGTH_SHORT).show();
        });

        btnStrobe.setOnClickListener(v -> toggleStrobe());
    }

    private void initCameraTorch() {
        try {
            cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            if (cameraManager != null) {
                String[] cameraIds = cameraManager.getCameraIdList();
                if (cameraIds.length > 0) {
                    cameraId = cameraIds[0];
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void toggleTorch() {
        isTorchOn = !isTorchOn;
        if (isStrobeMode && !isTorchOn) {
            isStrobeMode = false;
            strobeHandler.removeCallbacks(strobeRunnable);
            btnStrobe.setText("⚡ Strobe / Beacon Mode: OFF");
        }
        applyScreenTorch(isTorchOn);
        setCameraTorch(isTorchOn);
    }

    private void toggleStrobe() {
        isStrobeMode = !isStrobeMode;
        if (isStrobeMode) {
            isTorchOn = true;
            btnStrobe.setText("⚡ Strobe / Beacon Mode: ON");
            strobeHandler.post(strobeRunnable);
        } else {
            strobeHandler.removeCallbacks(strobeRunnable);
            btnStrobe.setText("⚡ Strobe / Beacon Mode: OFF");
            applyScreenTorch(isTorchOn);
        }
    }

    private void applyScreenTorch(boolean on) {
        if (on) {
            llRoot.setBackgroundColor(selectedLightColor);
            viewGlow.setBackgroundColor(selectedLightColor);
            viewGlow.setAlpha(0.8f);
            fabToggle.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#10B981")));
            fabToggle.setImageTintList(ColorStateList.valueOf(Color.WHITE));
            tvStatus.setText("LIGHT IS ON");
            tvStatus.setTextColor(Color.BLACK);

            WindowManager.LayoutParams layout = getWindow().getAttributes();
            layout.screenBrightness = 1f;
            getWindow().setAttributes(layout);
        } else {
            llRoot.setBackgroundColor(Color.parseColor("#0A0F1D"));
            viewGlow.setBackgroundColor(Color.parseColor("#1E293B"));
            viewGlow.setAlpha(0.2f);
            fabToggle.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#334155")));
            fabToggle.setImageTintList(ColorStateList.valueOf(Color.parseColor("#94A3B8")));
            tvStatus.setText("LIGHT IS OFF");
            tvStatus.setTextColor(Color.parseColor("#94A3B8"));

            WindowManager.LayoutParams layout = getWindow().getAttributes();
            layout.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            getWindow().setAttributes(layout);
        }
    }

    private void setCameraTorch(boolean on) {
        if (cameraManager != null && cameraId != null) {
            try {
                cameraManager.setTorchMode(cameraId, on);
            } catch (Throwable t) {
                // Ignore if device lacks camera LED or permission
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isTorchOn) {
            isTorchOn = false;
            isStrobeMode = false;
            strobeHandler.removeCallbacks(strobeRunnable);
            applyScreenTorch(false);
            setCameraTorch(false);
        }
    }
}
