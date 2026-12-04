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
    ('import android.view.View;\n', '''import android.view.View;
import android.app.Activity;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.widget.ScrollView;
import android.content.SharedPreferences;
import net.kdt.pojavlaunch.multirt.MultiRTUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
'''),
    ('import androidx.appcompat.app.AlertDialog;\n', 'import androidx.appcompat.app.AlertDialog;\nimport androidx.constraintlayout.widget.ConstraintLayout;\nimport androidx.constraintlayout.widget.ConstraintSet;\n'),
    ('import java.io.File;\n', 'import java.io.File;\nimport java.util.ArrayList;\nimport java.util.Arrays;\nimport java.util.Collections;\nimport java.util.List;\n'),
    ('        mCustomControlButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), CustomControlsActivity.class)));',
     '''        mCustomControlButton.setText("Редактор сенсорного управления");
        mCustomControlButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), CustomControlsActivity.class)));'''),
    ('    private void showHellyInstallDialog() {
        String[] options = {"Скачать Fabric Installer", "Выбрать JAR-файл", "Ввести Java-аргументы"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Установка Fabric и модов")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) downloadFabricInstaller();
                    else if (which == 1) runInstallerWithConfirmation(false);
                    else runInstallerWithConfirmation(true);
                }).show();
    }

    private void downloadFabricInstaller() {
        Activity activity = requireActivity();
        if (MultiRTUtils.getExactJreName(8) == null) {
            Toast.makeText(activity, "Сначала установи Java 8 в разделе Runtime.", Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(activity, "Загружаю Fabric Installer...", Toast.LENGTH_LONG).show();
        net.kdt.pojavlaunch.PojavApplication.sExecutorService.execute(() -> {
            try {
                URL apiUrl = new URL("https://meta.fabricmc.net/v2/versions/installer");
                HttpURLConnection api = (HttpURLConnection) apiUrl.openConnection();
                api.setConnectTimeout(20000);
                api.setReadTimeout(20000);
                String installerVersion;
                try (java.io.InputStream input = api.getInputStream()) {
                    JSONArray versions = new JSONArray(new String(input.readAllBytes(), StandardCharsets.UTF_8));
                    installerVersion = versions.optJSONObject(0).optString("version");
                    for (int i = 0; i < versions.length(); i++) {
                        JSONObject candidate = versions.optJSONObject(i);
                        if (candidate != null && candidate.optBoolean("stable")) {
                            installerVersion = candidate.optString("version");
                            break;
                        }
                    }
                } finally {
                    api.disconnect();
                }
                if (installerVersion == null || installerVersion.isBlank()) throw new IOException("Fabric Installer version not found");
                File cache = new File(Tools.DIR_GAME_HOME, ".helly-cache");
                if (!cache.exists() && !cache.mkdirs()) throw new IOException("Cannot create launcher cache");
                File installerFile = new File(cache, "fabric-installer-" + installerVersion + ".jar");
                URL jarUrl = new URL("https://maven.fabricmc.net/net/fabricmc/fabric-installer/" + installerVersion + "/fabric-installer-" + installerVersion + ".jar");
                HttpURLConnection download = (HttpURLConnection) jarUrl.openConnection();
                download.setConnectTimeout(20000);
                download.setReadTimeout(120000);
                try (java.io.InputStream input = download.getInputStream();
                     FileOutputStream output = new FileOutputStream(installerFile)) {
                    byte[] buffer = new byte[32768];
                    int count;
                    while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                } finally {
                    download.disconnect();
                }
                Uri installerUri = DocumentsContract.buildDocumentUri(
                        activity.getString(R.string.storageProviderAuthorities), installerFile.getAbsolutePath());
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing()) Tools.launchModInstaller(activity, installerUri);
                });
            } catch (Exception error) {
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing()) Tools.showError(activity, error);
                });
            }
        });
    }

    private File getCurrentProfileDirectory() {',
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


# HellyLauncher-owned home screen: custom navigation, profile header and launch panel.
(ROOT / "app_pojavlauncher/src/main/res/layout/fragment_launcher.xml").write_text(r"""<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android" xmlns:app="http://schemas.android.com/apk/res-auto" android:id="@+id/fragment_menu_main" android:layout_width="match_parent" android:layout_height="match_parent" android:background="#100B1C">
    <LinearLayout android:id="@+id/helly_sidebar" android:layout_width="64dp" android:layout_height="0dp" android:orientation="vertical" android:gravity="top|center_horizontal" android:paddingTop="16dp" android:background="#17112A" app:layout_constraintStart_toStartOf="parent" app:layout_constraintTop_toTopOf="parent" app:layout_constraintBottom_toBottomOf="parent">
        <TextView android:layout_width="44dp" android:layout_height="44dp" android:gravity="center" android:text="H" android:textStyle="bold" android:textSize="25sp" android:textColor="#FFFFFF" android:background="#8B5CF6"/>
        <Button android:id="@+id/home_nav_button" android:layout_width="50dp" android:layout_height="50dp" android:layout_marginTop="24dp" android:text="⌂" android:textSize="24sp" android:textColor="#FFFFFF" android:backgroundTint="#39245B" android:contentDescription="Главная"/>
        <Button android:id="@+id/settings_nav_button" android:layout_width="50dp" android:layout_height="50dp" android:layout_marginTop="12dp" android:text="⚙" android:textSize="22sp" android:textColor="#C9B8E8" android:backgroundTint="#241A38" android:contentDescription="Настройки"/>
    </LinearLayout>
    <androidx.constraintlayout.widget.ConstraintLayout android:id="@+id/menu_scroll_view" android:layout_width="0dp" android:layout_height="0dp" android:layout_margin="10dp" android:padding="14dp" android:background="#171D31" app:layout_constraintStart_toEndOf="@id/helly_sidebar" app:layout_constraintEnd_toEndOf="parent" app:layout_constraintTop_toTopOf="parent" app:layout_constraintBottom_toBottomOf="parent">
        <LinearLayout android:id="@+id/helly_profile" android:layout_width="wrap_content" android:layout_height="wrap_content" android:gravity="center_vertical" android:orientation="horizontal" android:padding="8dp" android:background="#202840" app:layout_constraintStart_toStartOf="parent" app:layout_constraintTop_toTopOf="parent">
            <TextView android:layout_width="40dp" android:layout_height="40dp" android:gravity="center" android:text="H" android:textStyle="bold" android:textSize="20sp" android:textColor="#FFFFFF" android:background="#7651B8"/>
            <LinearLayout android:layout_width="wrap_content" android:layout_height="wrap_content" android:orientation="vertical" android:layout_marginStart="10dp">
                <TextView android:id="@+id/profile_name" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Игрок" android:textStyle="bold" android:textSize="16sp" android:textColor="#FFFFFF"/>
                <TextView android:id="@+id/profile_status" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="HellyLauncher" android:textSize="13sp" android:textColor="#A99BBB"/>
            </LinearLayout>
        </LinearLayout>
        <TextView android:id="@+id/hero_title" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="HELLO, PLAYER" android:textStyle="bold" android:textSize="22sp" android:textColor="#F4EEFF" app:layout_constraintTop_toBottomOf="@id/helly_profile" app:layout_constraintBottom_toTopOf="@id/skin_preview" app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent" app:layout_constraintVertical_bias="0.35"/>
        <TextView android:id="@+id/skin_preview" android:layout_width="230dp" android:layout_height="112dp" android:gravity="center" android:text="JAVA EDITION&#10;VANILLA  •  FABRIC" android:textStyle="bold" android:textSize="18sp" android:textColor="#E9DDFF" android:background="#302044" app:layout_constraintTop_toBottomOf="@id/hero_title" app:layout_constraintBottom_toTopOf="@id/version_label" app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent"/>
        <TextView android:id="@+id/version_label" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="ВЫБРАННАЯ ВЕРСИЯ" android:textStyle="bold" android:textSize="11sp" android:textColor="#A99BBB" app:layout_constraintBottom_toTopOf="@id/mc_version_spinner" app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent"/>
        <com.kdt.mcgui.mcVersionSpinner android:id="@+id/mc_version_spinner" android:layout_width="wrap_content" android:layout_height="52dp" android:minWidth="190dp" android:gravity="center" android:textColor="#FFFFFF" android:textSize="20sp" android:background="#24233A" app:drawableEndSize="16dp" app:drawableStartIntegerScaling="true" app:drawableStartSize="28dp" app:drawableEndPadding="4dp" app:layout_constraintBottom_toTopOf="@id/play_button" app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent"/>
        <ImageButton android:id="@+id/edit_profile_button" android:layout_width="40dp" android:layout_height="40dp" android:visibility="gone" android:src="@drawable/ic_edit_profile" app:layout_constraintEnd_toEndOf="@id/mc_version_spinner" app:layout_constraintTop_toTopOf="@id/mc_version_spinner"/>
        <com.kdt.mcgui.MineButton android:id="@+id/play_button" android:layout_width="0dp" android:layout_height="62dp" android:layout_marginHorizontal="8dp" android:layout_marginBottom="4dp" android:text="▶   ЗАПУСТИТЬ HELLY" android:textAllCaps="false" android:textStyle="bold" android:textSize="18sp" android:textColor="#211632" app:layout_constraintStart_toStartOf="parent" app:layout_constraintEnd_toEndOf="parent" app:layout_constraintBottom_toBottomOf="parent"/>
        <com.kdt.mcgui.LauncherMenuButton android:id="@+id/news_button" android:visibility="gone" android:layout_width="1dp" android:layout_height="1dp"/>
        <com.kdt.mcgui.LauncherMenuButton android:id="@+id/discord_button" android:visibility="gone" android:layout_width="1dp" android:layout_height="1dp"/>
        <com.kdt.mcgui.LauncherMenuButton android:id="@+id/custom_control_button" android:visibility="gone" android:layout_width="1dp" android:layout_height="1dp"/>
        <com.kdt.mcgui.LauncherMenuButton android:id="@+id/install_jar_button" android:visibility="gone" android:layout_width="1dp" android:layout_height="1dp"/>
        <com.kdt.mcgui.LauncherMenuButton android:id="@+id/share_logs_button" android:visibility="gone" android:layout_width="1dp" android:layout_height="1dp"/>
        <com.kdt.mcgui.LauncherMenuButton android:id="@+id/open_files_button" android:visibility="gone" android:layout_width="1dp" android:layout_height="1dp"/>
    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.constraintlayout.widget.ConstraintLayout>
""", encoding="utf-8")

patch("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/fragments/MainMenuFragment.java", [
    ('        mVersionSpinner = view.findViewById(R.id.mc_version_spinner);',
     """        mVersionSpinner = view.findViewById(R.id.mc_version_spinner);
        view.findViewById(R.id.settings_nav_button).setOnClickListener(v -> {
            String[] options = {"Раскладка управления", "Скачать Fabric", "Установить JAR-мод", "Открыть .minecraft", "Профиль"};
            new AlertDialog.Builder(requireContext()).setTitle("Настройки HellyLauncher").setItems(options, (dialog, which) -> {
                if (which == 0) mCustomControlButton.performClick();
                else if (which == 1) downloadFabricInstaller();
                else if (which == 2) mInstallJarButton.performClick();
                else if (which == 3) mOpenDirectoryButton.performClick();
                else mEditProfileButton.performClick();
            }).show();
        });
        view.findViewById(R.id.profile_name).setOnClickListener(v -> mEditProfileButton.performClick());
        view.findViewById(R.id.skin_preview).setOnClickListener(v -> mEditProfileButton.performClick());"""),
])


# Allow local/offline profiles without requiring a previously authenticated Microsoft account.
patch("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/fragments/SelectAuthFragment.java", [
    ('mLocalButton.setOnClickListener(v -> hasNoOnlineProfileDialog(requireActivity(), () -> Tools.swapFragment(requireActivity(), LocalLoginFragment.class, LocalLoginFragment.TAG, null)));',
     'mLocalButton.setOnClickListener(v -> Tools.swapFragment(requireActivity(), LocalLoginFragment.class, LocalLoginFragment.TAG, null));'),
])
patch("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/fragments/LocalLoginFragment.java", [
    ('        if (!hasOnlineProfile()){\n            Tools.swapFragment(requireActivity(), MainMenuFragment.class, MainMenuFragment.TAG, null);\n        }\n', ''),
])


# Local profiles may download a missing version when internet is available.
patch("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/tasks/MinecraftDownloader.java", [
    ("""                if(isLocalProfile || !isOnline) {
                    String versionMessage = realVersion; // Use provided version unless we find its a modded instance

                    // See if provided version is a modded version and if that version depends on another jar, check for presence of both jar's .json.
                    try {
                        // This reads the .json associated with the provided version. If it fails, we can assume it's not installed.
                        File providedJsonFile = new File(Tools.DIR_HOME_VERSION + "/" + realVersion + "/" + realVersion + ".json");
                        JMinecraftVersionList.Version providedJson = Tools.GLOBAL_GSON.fromJson(Tools.read(providedJsonFile.getAbsolutePath()), JMinecraftVersionList.Version.class);

                        // This checks if running modded version that depends on other jars, so we use that for the error message.
                        File vanillaJsonFile = new File(Tools.DIR_HOME_VERSION + "/" + providedJson.inheritsFrom + "/" + providedJson.inheritsFrom + ".json");
                        versionMessage = providedJson.inheritsFrom != null ? providedJson.inheritsFrom : versionMessage;

                        // Ensure they're both not some 0 byte corrupted json
                        if (providedJsonFile.length() == 0 || vanillaJsonFile.exists() && vanillaJsonFile.length() == 0){
                            throw new RuntimeException("Minecraft "+versionMessage+ " is needed by " +realVersion); }

                        listener.onDownloadDone();
                    } catch (Exception e) {
                        String tryagain = !isOnline ? "Please ensure you have an internet connection" : "Please try again on your Microsoft Account";
                        Tools.showErrorRemote(versionMessage + " is not currently installed. "+ tryagain, e);
                    }
                }else {
                downloadGame(activity, version, realVersion);
                listener.onDownloadDone();
                }""",
     """                if (isLocalProfile || !isOnline) {
                    File providedJsonFile = new File(Tools.DIR_HOME_VERSION + "/" + realVersion + "/" + realVersion + ".json");
                    if (providedJsonFile.isFile() && providedJsonFile.canRead() && providedJsonFile.length() > 0) {
                        listener.onDownloadDone();
                    } else if (isOnline && activity != null) {
                        // A local/offline profile still needs the normal Mojang files on first launch.
                        downloadGame(activity, version, realVersion);
                        listener.onDownloadDone();
                    } else {
                        throw new IOException("Minecraft " + realVersion + " is not installed. Connect to the internet to download it.");
                    }
                } else {
                    downloadGame(activity, version, realVersion);
                    listener.onDownloadDone();
                }""")
])


# Let local/offline profiles open their actual game directory too.
patch("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/fragments/MainMenuFragment.java", [
    ("""        mOpenDirectoryButton.setOnClickListener((v)-> {
            if (Tools.isDemoProfile(v.getContext())){ // Say a different message when on demo profile since they might see the hidden demo folder
                hasNoOnlineProfileDialog(getActivity(), getString(R.string.demo_unsupported), getString(R.string.change_account));
            } else if (!hasOnlineProfile()) { // Otherwise display the generic pop-up to log in
                hasNoOnlineProfileDialog(requireActivity());
            } else openPath(v.getContext(), getCurrentProfileDirectory(), false);

        });""",
     """        mOpenDirectoryButton.setOnClickListener(v -> {
            File gameDirectory = getCurrentProfileDirectory();
            if (!gameDirectory.exists() && !gameDirectory.mkdirs()) {
                Toast.makeText(requireContext(), "Не удалось открыть папку Minecraft", Toast.LENGTH_LONG).show();
                return;
            }
            openPath(v.getContext(), gameDirectory, false);
        });"""),
])


# Fabric installer is downloaded directly; arbitrary JARs remain available from the picker.
patch("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/fragments/MainMenuFragment.java", [
    ("""        if (hasOnlineProfile()) {
            mInstallJarButton.setOnClickListener(v -> runInstallerWithConfirmation(false));
            mInstallJarButton.setOnLongClickListener(v -> {
                runInstallerWithConfirmation(true);
                return true;
            });
        } else mInstallJarButton.setOnClickListener(v -> hasNoOnlineProfileDialog(requireActivity()));""",
     """        mInstallJarButton.setText("Fabric / JAR");
        mInstallJarButton.setOnClickListener(v -> showHellyInstallDialog());
        mInstallJarButton.setOnLongClickListener(v -> {
            runInstallerWithConfirmation(true);
            return true;
        });"""),
])


# Never crash by trimming an empty library classpath; report missing/incomplete installation clearly.
patch("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/Tools.java", [
    ("""        // Remove the ':' at the end
        libClasspath.setLength(libClasspath.length() - 1);
        return libClasspath.toString();""",
     """        // A missing library set indicates an incomplete installation. Avoid setLength(-1).
        if (libClasspath.length() == 0) {
            throw new IllegalStateException("Minecraft libraries are missing. Connect to the internet and reinstall this version.");
        }
        // Remove the ':' at the end
        libClasspath.setLength(libClasspath.length() - 1);
        return libClasspath.toString();""")
])
