#!/usr/bin/env python3
from pathlib import Path

ROOT = Path("amethyst")

def patch(path, replacements):
    file = ROOT / path
    data = file.read_text(encoding="utf-8")
    for old, new in replacements:
        if old not in data:
            raise SystemExit(f"Patch target not found in {path}: {old[:100]!r}")
        data = data.replace(old, new, 1)
    file.write_text(data, encoding="utf-8")

# Helly branding and purple palette. Match package names independent of quote style.
patch("app_pojavlauncher/build.gradle", [
    ('applicationId "org.angelauramc.amethyst"', 'applicationId "com.hellylauncher.app"'),
    ('org.angelauramc.amethyst.debug', 'com.hellylauncher.app.debug'),
    ('org.angelauramc.amethyst.scoped.gamefolder.debug', 'com.hellylauncher.app.scoped.gamefolder.debug'),
    ('org.angelauramc.amethyst.scoped.controlfolder.debug', 'com.hellylauncher.app.scoped.controlfolder.debug'),
    ('org.angelauramc.amethyst.scoped.gamefolder', 'com.hellylauncher.app.scoped.gamefolder'),
    ('org.angelauramc.amethyst.scoped.controlfolder', 'com.hellylauncher.app.scoped.controlfolder'),
    ('org.angelauramc.amethyst', 'com.hellylauncher.app'),
    ('"Amethyst (Debug)"', '"HellyLauncher (Debug)"'),
    ('"Amethyst"', '"HellyLauncher"'),
])
patch("app_pojavlauncher/src/main/res/values/colors.xml", [
    ('#9649b8', '#9B5CFF'),
    ('#181818', '#100B1C'),
    ('#464646', '#3A2852'),
    ('#242424', '#100B1C'),
    ('#232323', '#211632'),
])
patch("app_pojavlauncher/src/main/res/values/strings.xml", [
    ('<string name="app_name" translatable="false">Amethyst</string>', '<string name="app_name" translatable="false">HellyLauncher</string>'),
    ('Amethyst has unexpectedly crashed', 'HellyLauncher has unexpectedly crashed'),
])

# Keep the release-only list even when the cached Mojang manifest contains snapshots.
patch("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/tasks/AsyncVersionList.java", [
    ('import java.io.IOException;\n', 'import java.io.IOException;\nimport java.util.Arrays;\n'),
    ('            if(listener != null)\n                listener.onVersionDone(versionList);',
     '''            if (versionList != null && versionList.versions != null) {
                versionList.versions = Arrays.stream(versionList.versions)
                        .filter(version -> "release".equals(version.type))
                        .toArray(JMinecraftVersionList.Version[]::new);
                if (versionList.latest != null && versionList.latest.containsKey("release")) {
                    versionList.latest.put("snapshot", versionList.latest.get("release"));
                }
            }

            if(listener != null)
                listener.onVersionDone(versionList);'''),
])

# Add a Helly home-menu layout editor: long-press the layout editor button to reorder menu blocks.
patch("app_pojavlauncher/src/main/res/layout/fragment_launcher.xml", [
    ('<ScrollView\n\t\tandroid:layout_width=', '<ScrollView\n\t\tandroid:id="@+id/menu_scroll_view"\n\t\tandroid:layout_width='),
])
patch("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/fragments/MainMenuFragment.java", [
    ('import android.view.View;\n', 'import android.view.View;\nimport android.widget.ScrollView;\nimport android.content.SharedPreferences;\n'),
    ('import androidx.appcompat.app.AlertDialog;\n', 'import androidx.appcompat.app.AlertDialog;\nimport androidx.constraintlayout.widget.ConstraintLayout;\nimport androidx.constraintlayout.widget.ConstraintSet;\n'),
    ('import java.io.File;\n', 'import java.io.File;\nimport java.util.ArrayList;\nimport java.util.Arrays;\nimport java.util.Collections;\nimport java.util.List;\n'),
    ('        mCustomControlButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), CustomControlsActivity.class)));',
     '''        mCustomControlButton.setText("Редактор раскладки");
        mCustomControlButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), CustomControlsActivity.class)));
        mCustomControlButton.setOnLongClickListener(v -> {
            showHellyLayoutEditor(view, 0);
            return true;
        });
        applyHellyLayout(view, readHellyLayout());'''),
    ('    private File getCurrentProfileDirectory() {',
     '''    private List<String> readHellyLayout() {
        SharedPreferences prefs = requireContext().getSharedPreferences("helly_layout", 0);
        String saved = prefs.getString("menu_order", "custom,install,logs,files");
        List<String> valid = Arrays.asList("custom", "install", "logs", "files");
        List<String> order = new ArrayList<>();
        for (String item : saved.split(",")) {
            if (valid.contains(item) && !order.contains(item)) order.add(item);
        }
        for (String item : valid) if (!order.contains(item)) order.add(item);
        return order;
    }

    private int layoutViewId(String key) {
        switch (key) {
            case "custom": return R.id.custom_control_button;
            case "install": return R.id.install_jar_button;
            case "logs": return R.id.share_logs_button;
            default: return R.id.open_files_button;
        }
    }

    private String layoutLabel(String key) {
        switch (key) {
            case "custom": return "Редактор раскладки";
            case "install": return getString(R.string.main_install_jar_file);
            case "logs": return getString(R.string.main_share_logs);
            default: return getString(R.string.mcl_button_open_directory);
        }
    }

    private void applyHellyLayout(View fragmentView, List<String> order) {
        View scroll = fragmentView.findViewById(R.id.menu_scroll_view);
        if (!(scroll instanceof ScrollView)) return;
        View content = ((ScrollView) scroll).getChildAt(0);
        if (!(content instanceof ConstraintLayout)) return;

        ConstraintLayout layout = (ConstraintLayout) content;
        ConstraintSet constraints = new ConstraintSet();
        constraints.clone(layout);
        int previous = R.id.news_button;
        for (String key : order) {
            int id = layoutViewId(key);
            constraints.clear(id, ConstraintSet.TOP);
            constraints.connect(id, ConstraintSet.TOP, previous, ConstraintSet.BOTTOM);
            previous = id;
        }
        constraints.applyTo(layout);
    }

    private void showHellyLayoutEditor(View fragmentView, int initialSelection) {
        List<String> order = readHellyLayout();
        String[] labels = new String[order.size()];
        for (int i = 0; i < order.size(); i++) labels[i] = layoutLabel(order.get(i));
        final int[] selected = { Math.max(0, Math.min(initialSelection, order.size() - 1)) };

        new AlertDialog.Builder(requireContext())
                .setTitle("Настройка раскладки Helly")
                .setMessage("Выбери блок и перемести его вверх или вниз. Изменения сохраняются автоматически.")
                .setSingleChoiceItems(labels, selected[0], (dialog, which) -> selected[0] = which)
                .setPositiveButton("↑ Вверх", (dialog, which) -> {
                    int index = selected[0];
                    if (index > 0) {
                        Collections.swap(order, index, index - 1);
                        saveHellyLayout(order);
                        applyHellyLayout(fragmentView, order);
                        showHellyLayoutEditor(fragmentView, index - 1);
                    }
                })
                .setNegativeButton("↓ Вниз", (dialog, which) -> {
                    int index = selected[0];
                    if (index < order.size() - 1) {
                        Collections.swap(order, index, index + 1);
                        saveHellyLayout(order);
                        applyHellyLayout(fragmentView, order);
                        showHellyLayoutEditor(fragmentView, index + 1);
                    }
                })
                .setNeutralButton("Готово", null)
                .show();
    }

    private void saveHellyLayout(List<String> order) {
        requireContext().getSharedPreferences("helly_layout", 0).edit()
                .putString("menu_order", android.text.TextUtils.join(",", order))
                .apply();
    }

    private File getCurrentProfileDirectory() {'''),
])
print("Amethyst Helly patches applied.")
