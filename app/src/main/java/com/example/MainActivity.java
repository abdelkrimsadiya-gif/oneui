package com.example;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private AppManager appManager;
    private String selectedCategory = "All";
    private String searchQuery = "";
    private int currentNavTab = 1; // 0=Games, 1=Apps (Home), 2=My Apps, 3=Code

    private EditText etSearch;
    private ImageView btnClearSearch;
    private ScrollView viewStoreHome;
    private ScrollView viewMyApps;
    private LinearLayout llEmptyCatalog;
    private LinearLayout llEmptyInstalled;
    private TextView tvSectionTitle, tvAppCountBadge, tvInstalledSummary;

    private Button chipAll, chipGames, chipApps, chipTools, chipUtilities;
    private Button[] categoryChips;

    private LinearLayout navGames, navApps, navMyApps, navCode;
    private ImageView ivNavGames, ivNavApps, ivNavMyApps, ivNavCode;
    private TextView tvNavGames, tvNavApps, tvNavMyApps, tvNavCode;

    private RecyclerView rvCatalog;
    private CatalogAdapter catalogAdapter;
    private final List<AppItem> displayedCatalog = new ArrayList<>();

    private RecyclerView rvInstalled;
    private InstalledAdapter installedAdapter;
    private final List<AppItem> displayedInstalled = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        appManager = AppManager.getInstance(this);

        initViews();
        setupSearchAndCategories();
        setupBottomNav();
        setupFeaturedBanner();
        setupInstalledBatchActions();

        refreshCatalog();
        refreshInstalled();
    }

    private void initViews() {
        etSearch = findViewById(R.id.etMainSearch);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        viewStoreHome = findViewById(R.id.viewStoreHome);
        viewMyApps = findViewById(R.id.viewMyApps);
        llEmptyCatalog = findViewById(R.id.llEmptyCatalog);
        llEmptyInstalled = findViewById(R.id.llEmptyInstalled);
        tvSectionTitle = findViewById(R.id.tvCatalogSectionTitle);
        tvAppCountBadge = findViewById(R.id.tvAppCountBadge);
        tvInstalledSummary = findViewById(R.id.tvInstalledSummary);

        ImageView btnCodeTop = findViewById(R.id.btnViewSourceCode);
        btnCodeTop.setOnClickListener(v -> startActivity(new Intent(this, SourceCodeViewerActivity.class)));

        chipAll = findViewById(R.id.chipCategoryAll);
        chipGames = findViewById(R.id.chipCategoryGames);
        chipApps = findViewById(R.id.chipCategoryApps);
        chipTools = findViewById(R.id.chipCategoryTools);
        chipUtilities = findViewById(R.id.chipCategoryUtilities);
        categoryChips = new Button[]{chipAll, chipGames, chipApps, chipTools, chipUtilities};

        navGames = findViewById(R.id.navTabGames);
        navApps = findViewById(R.id.navTabApps);
        navMyApps = findViewById(R.id.navTabMyApps);
        navCode = findViewById(R.id.navTabCode);

        ivNavGames = findViewById(R.id.ivNavGames);
        ivNavApps = findViewById(R.id.ivNavApps);
        ivNavMyApps = findViewById(R.id.ivNavMyApps);
        ivNavCode = findViewById(R.id.ivNavCode);

        tvNavGames = findViewById(R.id.tvNavGames);
        tvNavApps = findViewById(R.id.tvNavApps);
        tvNavMyApps = findViewById(R.id.tvNavMyApps);
        tvNavCode = findViewById(R.id.tvNavCode);

        // Catalog RecyclerView
        rvCatalog = findViewById(R.id.rvAppsCatalog);
        rvCatalog.setLayoutManager(new LinearLayoutManager(this));
        catalogAdapter = new CatalogAdapter();
        rvCatalog.setAdapter(catalogAdapter);

        // Installed RecyclerView
        rvInstalled = findViewById(R.id.rvInstalledApps);
        rvInstalled.setLayoutManager(new LinearLayoutManager(this));
        installedAdapter = new InstalledAdapter();
        rvInstalled.setAdapter(installedAdapter);

        findViewById(R.id.btnGoToStore).setOnClickListener(v -> selectNavTab(1));
    }

    private void setupSearchAndCategories() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString();
                btnClearSearch.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                if (currentNavTab != 0 && currentNavTab != 1) {
                    selectNavTab(1);
                }
                refreshCatalog();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnClearSearch.setOnClickListener(v -> etSearch.setText(""));

        chipAll.setOnClickListener(v -> setCategory("All", chipAll));
        chipGames.setOnClickListener(v -> setCategory("Games", chipGames));
        chipApps.setOnClickListener(v -> setCategory("Apps", chipApps));
        chipTools.setOnClickListener(v -> setCategory("Tools", chipTools));
        chipUtilities.setOnClickListener(v -> setCategory("Utilities", chipUtilities));
    }

    private void setCategory(String category, Button selectedChip) {
        this.selectedCategory = category;
        for (Button chip : categoryChips) {
            if (chip == selectedChip) {
                chip.setBackgroundResource(R.drawable.bg_chip_selected);
                chip.setTextColor(Color.parseColor("#01875F"));
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_unselected);
                chip.setTextColor(Color.parseColor("#5F6368"));
            }
        }
        if (currentNavTab == 2) {
            selectNavTab(1);
        }
        refreshCatalog();
    }

    private void setupBottomNav() {
        navGames.setOnClickListener(v -> {
            setCategory("Games", chipGames);
            selectNavTab(0);
        });

        navApps.setOnClickListener(v -> {
            setCategory("All", chipAll);
            selectNavTab(1);
        });

        navMyApps.setOnClickListener(v -> selectNavTab(2));

        navCode.setOnClickListener(v -> startActivity(new Intent(this, SourceCodeViewerActivity.class)));
    }

    private void selectNavTab(int index) {
        currentNavTab = index;

        // Reset bottom bar colors
        int inactiveColor = Color.parseColor("#5F6368");
        int activeColor = Color.parseColor("#01875F");

        ivNavGames.setColorFilter(index == 0 ? activeColor : inactiveColor);
        tvNavGames.setTextColor(index == 0 ? activeColor : inactiveColor);

        ivNavApps.setColorFilter(index == 1 ? activeColor : inactiveColor);
        tvNavApps.setTextColor(index == 1 ? activeColor : inactiveColor);

        ivNavMyApps.setColorFilter(index == 2 ? activeColor : inactiveColor);
        tvNavMyApps.setTextColor(index == 2 ? activeColor : inactiveColor);

        ivNavCode.setColorFilter(index == 3 ? activeColor : inactiveColor);
        tvNavCode.setTextColor(index == 3 ? activeColor : inactiveColor);

        if (index == 2) {
            // My Apps View
            viewStoreHome.setVisibility(View.GONE);
            viewMyApps.setVisibility(View.VISIBLE);
            refreshInstalled();
        } else {
            // Home Store View
            viewStoreHome.setVisibility(View.VISIBLE);
            viewMyApps.setVisibility(View.GONE);
            refreshCatalog();
        }
    }

    private void setupFeaturedBanner() {
        View banner = findViewById(R.id.includedFeaturedBanner);
        if (banner != null) {
            AppItem featuredApp = appManager.getAppById("app_2048");
            if (featuredApp != null) {
                ImageView iv = banner.findViewById(R.id.ivFeaturedIcon);
                TextView tvTitle = banner.findViewById(R.id.tvFeaturedName);
                TextView tvDesc = banner.findViewById(R.id.tvFeaturedDesc);
                Button btnAction = banner.findViewById(R.id.btnFeaturedAction);

                iv.setImageResource(featuredApp.getIconResId());
                tvTitle.setText(featuredApp.getName());
                tvDesc.setText(featuredApp.getShortDescription());

                boolean isInstalled = appManager.isInstalled(featuredApp.getId());
                btnAction.setText(isInstalled ? "Play" : "Install");

                btnAction.setOnClickListener(v -> {
                    if (appManager.isInstalled(featuredApp.getId())) {
                        startActivity(new Intent(this, featuredApp.getTargetActivityClass()));
                    } else {
                        appManager.installApp(featuredApp.getId());
                        btnAction.setText("Play");
                        refreshCatalog();
                        refreshInstalled();
                        Toast.makeText(this, "🎉 Installed " + featuredApp.getName() + "!", Toast.LENGTH_SHORT).show();
                    }
                });

                banner.setOnClickListener(v -> openAppDetail(featuredApp.getId()));
            }
        }
    }

    private void setupInstalledBatchActions() {
        findViewById(R.id.btnInstallAllDemo).setOnClickListener(v -> {
            for (AppItem app : appManager.getAllApps()) {
                appManager.installApp(app.getId());
            }
            refreshCatalog();
            refreshInstalled();
            Toast.makeText(this, "🎉 All 5 sample apps installed!", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnClearAllInstalled).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Uninstall All Apps?")
                .setMessage("Do you want to reset all installed demo applications?")
                .setPositiveButton("Uninstall All", (d, w) -> {
                    for (AppItem app : appManager.getAllApps()) {
                        appManager.uninstallApp(app.getId());
                    }
                    refreshCatalog();
                    refreshInstalled();
                    Toast.makeText(this, "All apps uninstalled", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
        });
    }

    private void refreshCatalog() {
        displayedCatalog.clear();
        List<AppItem> results = appManager.searchAndFilter(searchQuery, selectedCategory);
        displayedCatalog.addAll(results);
        catalogAdapter.notifyDataSetChanged();

        tvAppCountBadge.setText(displayedCatalog.size() + " item" + (displayedCatalog.size() == 1 ? "" : "s"));
        llEmptyCatalog.setVisibility(displayedCatalog.isEmpty() ? View.VISIBLE : View.GONE);
        rvCatalog.setVisibility(displayedCatalog.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void refreshInstalled() {
        displayedInstalled.clear();
        List<AppItem> installed = appManager.getInstalledApps();
        displayedInstalled.addAll(installed);
        installedAdapter.notifyDataSetChanged();

        double totalSizeMb = 0;
        for (AppItem app : installed) {
            try {
                String s = app.getSize().replace("MB", "").trim();
                totalSizeMb += Double.parseDouble(s);
            } catch (Exception ignored) {}
        }

        tvInstalledSummary.setText(installed.size() + " Apps Installed • " + String.format("%.1f", totalSizeMb) + " MB Total");
        llEmptyInstalled.setVisibility(installed.isEmpty() ? View.VISIBLE : View.GONE);
        rvInstalled.setVisibility(installed.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void openAppDetail(String appId) {
        Intent intent = new Intent(this, AppDetailActivity.class);
        intent.putExtra(AppDetailActivity.EXTRA_APP_ID, appId);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCatalog();
        refreshInstalled();
        setupFeaturedBanner();
    }

    // Catalog Adapter
    private class CatalogAdapter extends RecyclerView.Adapter<CatalogAdapter.CatalogViewHolder> {
        @NonNull
        @Override
        public CatalogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app_row, parent, false);
            return new CatalogViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull CatalogViewHolder holder, int position) {
            AppItem item = displayedCatalog.get(position);
            holder.ivIcon.setImageResource(item.getIconResId());
            holder.tvName.setText(item.getName());
            holder.tvDev.setText(item.getDeveloper());
            holder.tvRating.setText(String.format("%.1f", item.getRating()));
            holder.tvCategorySize.setText(" • " + item.getCategory() + " • " + item.getSize());

            boolean isInstalled = appManager.isInstalled(item.getId());
            if (isInstalled) {
                holder.btnAction.setText("Open");
                holder.btnAction.setBackgroundResource(R.drawable.bg_btn_green);
            } else {
                holder.btnAction.setText("Install");
                holder.btnAction.setBackgroundResource(R.drawable.bg_btn_green);
            }

            holder.itemView.setOnClickListener(v -> openAppDetail(item.getId()));

            holder.btnAction.setOnClickListener(v -> {
                if (appManager.isInstalled(item.getId())) {
                    if (item.getTargetActivityClass() != null) {
                        startActivity(new Intent(MainActivity.this, item.getTargetActivityClass()));
                    } else {
                        Toast.makeText(MainActivity.this, "Opening " + item.getName(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    appManager.installApp(item.getId());
                    holder.btnAction.setText("Open");
                    refreshInstalled();
                    Toast.makeText(MainActivity.this, "🎉 Installed " + item.getName() + "!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @Override
        public int getItemCount() {
            return displayedCatalog.size();
        }

        class CatalogViewHolder extends RecyclerView.ViewHolder {
            ImageView ivIcon;
            TextView tvName, tvDev, tvRating, tvCategorySize;
            Button btnAction;

            CatalogViewHolder(View v) {
                super(v);
                ivIcon = v.findViewById(R.id.ivRowAppIcon);
                tvName = v.findViewById(R.id.tvRowAppName);
                tvDev = v.findViewById(R.id.tvRowAppDeveloper);
                tvRating = v.findViewById(R.id.tvRowRating);
                tvCategorySize = v.findViewById(R.id.tvRowCategorySize);
                btnAction = v.findViewById(R.id.btnRowAction);
            }
        }
    }

    // Installed Adapter
    private class InstalledAdapter extends RecyclerView.Adapter<InstalledAdapter.InstalledViewHolder> {
        @NonNull
        @Override
        public InstalledViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_installed_app, parent, false);
            return new InstalledViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull InstalledViewHolder holder, int position) {
            AppItem item = displayedInstalled.get(position);
            holder.ivIcon.setImageResource(item.getIconResId());
            holder.tvName.setText(item.getName());
            holder.tvInfo.setText(item.getSize() + " • " + item.getCategory() + " • Offline Ready");

            holder.itemView.setOnClickListener(v -> openAppDetail(item.getId()));

            holder.btnOpen.setOnClickListener(v -> {
                if (item.getTargetActivityClass() != null) {
                    startActivity(new Intent(MainActivity.this, item.getTargetActivityClass()));
                } else {
                    Toast.makeText(MainActivity.this, "Opening " + item.getName(), Toast.LENGTH_SHORT).show();
                }
            });

            holder.btnUninstall.setOnClickListener(v -> {
                new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Uninstall " + item.getName() + "?")
                    .setMessage("Are you sure you want to uninstall this application?")
                    .setPositiveButton("Uninstall", (d, w) -> {
                        appManager.uninstallApp(item.getId());
                        refreshCatalog();
                        refreshInstalled();
                        Toast.makeText(MainActivity.this, item.getName() + " uninstalled", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            });
        }

        @Override
        public int getItemCount() {
            return displayedInstalled.size();
        }

        class InstalledViewHolder extends RecyclerView.ViewHolder {
            ImageView ivIcon;
            TextView tvName, tvInfo;
            Button btnUninstall, btnOpen;

            InstalledViewHolder(View v) {
                super(v);
                ivIcon = v.findViewById(R.id.ivInstalledIcon);
                tvName = v.findViewById(R.id.tvInstalledName);
                tvInfo = v.findViewById(R.id.tvInstalledInfo);
                btnUninstall = v.findViewById(R.id.btnUninstallInstalledApp);
                btnOpen = v.findViewById(R.id.btnOpenInstalledApp);
            }
        }
    }
}
