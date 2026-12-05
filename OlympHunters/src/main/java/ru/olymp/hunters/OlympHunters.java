package ru.olymp.hunters;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class OlympHunters extends JavaPlugin implements Listener {
    private final Map<UUID, Data> players = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastClick = new ConcurrentHashMap<>();
    private Connection db;
    private long cooldown;

    @Override public void onEnable() {
        saveDefaultConfig();
        cooldown = Math.max(150, getConfig().getLong("click.cooldown-ms", 450));
        try { openDb(); } catch (SQLException ex) {
            getLogger().severe("SQLite error: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getServer().getPluginManager().registerEvents(this, this);
        Bukkit.getOnlinePlayers().forEach(p -> load(p.getUniqueId()));
        Bukkit.getScheduler().runTaskTimer(this, this::refreshHud, 20L,
                Math.max(5, getConfig().getLong("hud.refresh-ticks", 10)));
        getLogger().info("OlympHunters enabled.");
    }

    @Override public void onDisable() {
        for (UUID id : new ArrayList<>(players.keySet())) save(id);
        try { if (db != null) db.close(); } catch (SQLException ignored) {}
    }

    private void openDb() throws SQLException {
        getDataFolder().mkdirs();
        db = DriverManager.getConnection("jdbc:sqlite:" +
                new File(getDataFolder(), getConfig().getString("storage.sqlite-file", "players.db")).getAbsolutePath());
        try (Statement s = db.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS hunters (uuid TEXT PRIMARY KEY, strength REAL NOT NULL DEFAULT 0, level INTEGER NOT NULL DEFAULT 1, rebirths INTEGER NOT NULL DEFAULT 0)");
        }
    }

    private synchronized Data load(UUID id) {
        Data cached = players.get(id);
        if (cached != null) return cached;
        try (PreparedStatement ps = db.prepareStatement("SELECT strength,level,rebirths FROM hunters WHERE uuid=?")) {
            ps.setString(1, id.toString());
            try (ResultSet rs = ps.executeQuery()) {
                Data d = rs.next() ? new Data(rs.getDouble(1), rs.getInt(2), rs.getInt(3)) : new Data();
                players.put(id, d);
                if (d.strength == 0 && d.level == 1 && d.rebirths == 0) save(id);
                return d;
            }
        } catch (SQLException ex) {
            getLogger().warning("Load failed: " + ex.getMessage());
            Data d = new Data(); players.put(id, d); return d;
        }
    }

    private synchronized void save(UUID id) {
        Data d = players.get(id);
        if (d == null || db == null) return;
        try (PreparedStatement ps = db.prepareStatement(
                "INSERT INTO hunters(uuid,strength,level,rebirths) VALUES(?,?,?,?) " +
                "ON CONFLICT(uuid) DO UPDATE SET strength=excluded.strength,level=excluded.level,rebirths=excluded.rebirths")) {
            ps.setString(1, id.toString()); ps.setDouble(2, d.strength);
            ps.setInt(3, d.level); ps.setInt(4, d.rebirths); ps.executeUpdate();
        } catch (SQLException ex) { getLogger().warning("Save failed: " + ex.getMessage()); }
    }

    @EventHandler public void join(PlayerJoinEvent e) {
        Data d = load(e.getPlayer().getUniqueId());
        e.getPlayer().sendMessage(Component.text("Система охотника активирована. ЛКМ = +1 сила.", NamedTextColor.AQUA));
        hud(e.getPlayer(), d);
    }

    @EventHandler public void quit(PlayerQuitEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        save(id); players.remove(id); lastClick.remove(id);
    }

    // Paper approximation of global left-click input; the shared cooldown avoids double counting.
    @EventHandler public void swing(PlayerAnimationEvent e) { click(e.getPlayer()); }

    @EventHandler public void interact(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        Action a = e.getAction();
        if (a == Action.LEFT_CLICK_AIR || a == Action.LEFT_CLICK_BLOCK) click(e.getPlayer());
    }

    private void click(Player p) {
        long now = System.currentTimeMillis();
        UUID id = p.getUniqueId();
        if (now - lastClick.getOrDefault(id, 0L) < cooldown) return;
        lastClick.put(id, now);
        Data d = load(id);
        d.strength += 1.0;
        recalcLevel(d);
        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.22f, 1.7f);
        p.sendActionBar(Component.text("+1 СИЛА", NamedTextColor.AQUA));
        hud(p, d);
        if (((long) d.strength) % 100 == 0) save(id);
    }

    private void recalcLevel(Data d) {
        double base = getConfig().getDouble("progression.level-base", 100);
        double exp = getConfig().getDouble("progression.level-exponent", 1.65);
        int level = 1;
        while (level < 1000 && d.strength >= base * Math.pow(level, exp)) level++;
        d.level = level;
    }

    private double rebirthCost(int next) {
        return getConfig().getDouble("rebirth.base-requirement", 100000) *
                Math.pow(getConfig().getDouble("rebirth.growth", 8.0), next - 1);
    }

    private void refreshHud() {
        if (!getConfig().getBoolean("hud.enabled", true)) return;
        for (Player p : Bukkit.getOnlinePlayers()) hud(p, load(p.getUniqueId()));
    }

    private void hud(Player p, Data d) {
        if (!getConfig().getBoolean("hud.enabled", true)) return;
        Component c = Component.text("✦ СИЛА ", NamedTextColor.AQUA)
                .append(Component.text(fmt(d.strength), NamedTextColor.WHITE))
                .append(Component.text("  │  УР. " + d.level, NamedTextColor.GREEN))
                .append(Component.text("  │  " + rank(d.level), NamedTextColor.GOLD))
                .append(Component.text("  │  R" + d.rebirths, NamedTextColor.LIGHT_PURPLE));
        p.sendActionBar(c);
    }

    private String rank(int l) {
        if (l >= 90) return "SSS";
        if (l >= 75) return "SS";
        if (l >= 60) return "S";
        if (l >= 45) return "A";
        if (l >= 30) return "B";
        if (l >= 20) return "C";
        if (l >= 10) return "D";
        return "E";
    }

    private String fmt(double n) {
        if (n >= 1e9) return String.format(Locale.US, "%.2fB", n / 1e9);
        if (n >= 1e6) return String.format(Locale.US, "%.2fM", n / 1e6);
        if (n >= 1e3) return String.format(Locale.US, "%.1fK", n / 1e3);
        return String.format(Locale.US, "%.0f", n);
    }

    @Override public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("stats")) {
            if (sender instanceof Player p) stats(p); else sender.sendMessage("Player only.");
            return true;
        }
        if (args[0].equalsIgnoreCase("menu")) {
            if (sender instanceof Player p) menu(p);
            return true;
        }
        if (args[0].equalsIgnoreCase("rebirth")) {
            if (!(sender instanceof Player p)) return true;
            Data d = load(p.getUniqueId());
            double need = rebirthCost(d.rebirths + 1);
            if (d.strength < need) {
                p.sendMessage(Component.text("Нужно силы: " + fmt(need), NamedTextColor.RED));
                return true;
            }
            d.strength = 0; d.level = 1; d.rebirths++;
            save(p.getUniqueId());
            p.sendMessage(Component.text("ПЕРЕРОЖДЕНИЕ #" + d.rebirths + "!", NamedTextColor.LIGHT_PURPLE));
            hud(p, d);
            return true;
        }
        if (args[0].equalsIgnoreCase("reload") && sender.hasPermission("olymp.hunters.admin")) {
            reloadConfig();
            cooldown = Math.max(150, getConfig().getLong("click.cooldown-ms", 450));
            sender.sendMessage("OlympHunters config reloaded.");
            return true;
        }
        sender.sendMessage("/oh stats | /oh menu | /oh rebirth | /oh reload");
        return true;
    }

    private void stats(Player p) {
        Data d = load(p.getUniqueId());
        p.sendMessage(Component.text("✦ OLYMP HUNTERS ✦", NamedTextColor.AQUA));
        p.sendMessage(Component.text("Сила: " + fmt(d.strength), NamedTextColor.WHITE));
        p.sendMessage(Component.text("Уровень: " + d.level + " | Ранг: " + rank(d.level), NamedTextColor.GREEN));
        p.sendMessage(Component.text("Перерождения: " + d.rebirths, NamedTextColor.LIGHT_PURPLE));
        p.sendMessage(Component.text("Следующее перерождение: " + fmt(rebirthCost(d.rebirths + 1)), NamedTextColor.GRAY));
    }

    private void menu(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, Component.text("✦ СИСТЕМА ОХОТНИКА ✦", NamedTextColor.AQUA));
        for (int i = 0; i < 27; i++) inv.setItem(i, new ItemStack(Material.BLUE_STAINED_GLASS_PANE));
        inv.setItem(10, make(Material.PLAYER_HEAD, "§bПрофиль охотника", "§7/oh stats"));
        inv.setItem(13, make(Material.NETHER_STAR, "§dПерерождение", "§7/oh rebirth"));
        inv.setItem(16, make(Material.ENDER_EYE, "§5Порталы", "§7Скоро"));
        p.openInventory(inv);
    }

    private ItemStack make(Material material, String name, String lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Collections.singletonList(lore));
        item.setItemMeta(meta);
        return item;
    }

    private static final class Data {
        double strength;
        int level = 1;
        int rebirths;
        Data() {}
        Data(double strength, int level, int rebirths) {
            this.strength = strength; this.level = level; this.rebirths = rebirths;
        }
    }
}
