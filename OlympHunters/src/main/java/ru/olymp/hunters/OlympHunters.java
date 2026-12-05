package ru.olymp.hunters;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;

import java.io.File;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class OlympHunters extends JavaPlugin implements Listener, CommandExecutor {
    private final Map<UUID, Data> players = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastClick = new ConcurrentHashMap<>();
    private final Map<MobType, Location> mobSpawns = new EnumMap<>(MobType.class);
    private final Map<UUID, UUID> petEntities = new ConcurrentHashMap<>();
    private final Set<UUID> insideShop = ConcurrentHashMap.newKeySet();
    private Connection db;
    private NamespacedKey mobKey;
    private Location shopLocation;
    private long cooldown;

    @Override public void onEnable() {
        saveDefaultConfig();
        mobKey = new NamespacedKey(this, "hunt_mob");
        cooldown = Math.max(100, getConfig().getLong("click.cooldown-ms", 450));
        try { openDb(); } catch (SQLException ex) {
            getLogger().severe("SQLite error: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getServer().getPluginManager().registerEvents(this, this);
        Objects.requireNonNull(getCommand("oh")).setExecutor(this);
        Objects.requireNonNull(getCommand("hunt")).setExecutor(this);
        loadLocations();
        Bukkit.getOnlinePlayers().forEach(p -> { load(p.getUniqueId()); applyUpgrades(p); spawnPet(p); });
        Bukkit.getScheduler().runTaskTimer(this, this::refreshHud, 20L, 10L);
        Bukkit.getScheduler().runTaskTimer(this, this::checkShopAndPets, 10L, 10L);
        for (World w : Bukkit.getWorlds()) for (Entity e : w.getEntities()) {
            if (e.getPersistentDataContainer().has(mobKey, PersistentDataType.STRING)) e.remove();
        }
        for (Map.Entry<MobType, Location> entry : mobSpawns.entrySet()) spawnMob(entry.getKey(), entry.getValue());
        getLogger().info("OlympHunters enabled: mobs, shop, upgrades and pets loaded.");
    }

    @Override public void onDisable() {
        for (UUID id : new ArrayList<>(players.keySet())) save(id);
        for (UUID id : petEntities.values()) { Entity e = Bukkit.getEntity(id); if (e != null) e.remove(); }
        for (World w : Bukkit.getWorlds()) for (Entity e : w.getEntities()) {
            if (e.getPersistentDataContainer().has(mobKey, PersistentDataType.STRING)) e.remove();
        }
        try { if (db != null) db.close(); } catch (SQLException ignored) {}
    }

    private void openDb() throws SQLException {
        getDataFolder().mkdirs();
        db = DriverManager.getConnection("jdbc:sqlite:" +
                new File(getDataFolder(), getConfig().getString("storage.sqlite-file", "players.db")).getAbsolutePath());
        try (Statement s = db.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS hunters (uuid TEXT PRIMARY KEY, strength REAL NOT NULL DEFAULT 0, level INTEGER NOT NULL DEFAULT 1, rebirths INTEGER NOT NULL DEFAULT 0, coins INTEGER NOT NULL DEFAULT 0, speed_level INTEGER NOT NULL DEFAULT 0, power_level INTEGER NOT NULL DEFAULT 0, pets TEXT NOT NULL DEFAULT '', active_pet TEXT NOT NULL DEFAULT '')");
        }
        ensureColumn("coins", "INTEGER NOT NULL DEFAULT 0");
        ensureColumn("speed_level", "INTEGER NOT NULL DEFAULT 0");
        ensureColumn("power_level", "INTEGER NOT NULL DEFAULT 0");
        ensureColumn("pets", "TEXT NOT NULL DEFAULT ''");
        ensureColumn("active_pet", "TEXT NOT NULL DEFAULT ''");
    }

    private void ensureColumn(String name, String definition) throws SQLException {
        try (Statement s = db.createStatement()) { s.executeUpdate("ALTER TABLE hunters ADD COLUMN " + name + " " + definition); }
        catch (SQLException ignored) { }
    }

    private synchronized Data load(UUID id) {
        Data cached = players.get(id);
        if (cached != null) return cached;
        try (PreparedStatement ps = db.prepareStatement("SELECT strength,level,rebirths,coins,speed_level,power_level,pets,active_pet FROM hunters WHERE uuid=?")) {
            ps.setString(1, id.toString());
            try (ResultSet rs = ps.executeQuery()) {
                Data d = new Data();
                if (rs.next()) {
                    d.strength=rs.getDouble(1); d.level=rs.getInt(2); d.rebirths=rs.getInt(3);
                    d.coins=rs.getInt(4); d.speedLevel=rs.getInt(5); d.powerLevel=rs.getInt(6);
                    String pets=rs.getString(7); if (pets != null && !pets.isBlank()) d.pets.addAll(Arrays.asList(pets.split(",")));
                    d.activePet=rs.getString(8);
                }
                players.put(id,d);
                return d;
            }
        } catch (SQLException ex) {
            getLogger().warning("Load failed: " + ex.getMessage());
            Data d=new Data(); players.put(id,d); return d;
        }
    }

    private synchronized void save(UUID id) {
        Data d=players.get(id); if (d==null || db==null) return;
        try (PreparedStatement ps=db.prepareStatement(
                "INSERT INTO hunters(uuid,strength,level,rebirths,coins,speed_level,power_level,pets,active_pet) VALUES(?,?,?,?,?,?,?,?,?) " +
                "ON CONFLICT(uuid) DO UPDATE SET strength=excluded.strength,level=excluded.level,rebirths=excluded.rebirths,coins=excluded.coins,speed_level=excluded.speed_level,power_level=excluded.power_level,pets=excluded.pets,active_pet=excluded.active_pet")) {
            ps.setString(1,id.toString()); ps.setDouble(2,d.strength); ps.setInt(3,d.level); ps.setInt(4,d.rebirths);
            ps.setInt(5,d.coins); ps.setInt(6,d.speedLevel); ps.setInt(7,d.powerLevel);
            ps.setString(8,String.join(",",d.pets)); ps.setString(9,d.activePet); ps.executeUpdate();
        } catch(SQLException ex) { getLogger().warning("Save failed: "+ex.getMessage()); }
    }

    @EventHandler public void join(PlayerJoinEvent e) {
        Data d=load(e.getPlayer().getUniqueId());
        e.getPlayer().sendMessage(Component.text("✦ OlympHunters: ЛКМ = сила. Охоться на монстров и собирай монеты!",NamedTextColor.AQUA));
        applyUpgrades(e.getPlayer()); spawnPet(e.getPlayer()); hud(e.getPlayer(),d);
    }
    @EventHandler public void quit(PlayerQuitEvent e) {
        UUID id=e.getPlayer().getUniqueId(); save(id); players.remove(id); lastClick.remove(id); insideShop.remove(id);
        UUID pet=petEntities.remove(id); if(pet!=null){Entity ent=Bukkit.getEntity(pet);if(ent!=null)ent.remove();}
    }

    @EventHandler public void swing(PlayerAnimationEvent e) { click(e.getPlayer()); }
    @EventHandler public void interact(PlayerInteractEvent e) {
        if(e.getHand()!=EquipmentSlot.HAND)return;
        Action a=e.getAction();
        if(a==Action.LEFT_CLICK_AIR||a==Action.LEFT_CLICK_BLOCK)click(e.getPlayer());
    }
    private void click(Player p) {
        long now=System.currentTimeMillis(); UUID id=p.getUniqueId();
        if(now-lastClick.getOrDefault(id,0L)<cooldown)return;
        lastClick.put(id,now);
        Data d=load(id); d.strength+=1+d.powerLevel; recalcLevel(d);
        p.sendActionBar(Component.text("+"+(1+d.powerLevel)+" СИЛА",NamedTextColor.AQUA));
        hud(p,d); if(((long)d.strength)%100==0)save(id);
    }

    private void recalcLevel(Data d) {
        double base=getConfig().getDouble("progression.level-base",100);
        double exp=getConfig().getDouble("progression.level-exponent",1.65);
        int level=1; while(level<1000&&d.strength>=base*Math.pow(level,exp))level++; d.level=level;
    }
    private double rebirthCost(int next) {
        return getConfig().getDouble("rebirth.base-requirement",100000)*Math.pow(getConfig().getDouble("rebirth.growth",8.0),next-1);
    }
    private String rank(Data d) {
        String[] ranks={"Новичок","Охотник","Ветеран","Элита","Мастер","Легенда","Титан","Олимпиец"};
        int index=Math.min(ranks.length-1,d.rebirths);
        return ranks[index];
    }
    private String fmt(double n) {
        if(n>=1e9)return String.format(Locale.US,"%.2fB",n/1e9);
        if(n>=1e6)return String.format(Locale.US,"%.2fM",n/1e6);
        if(n>=1e3)return String.format(Locale.US,"%.1fK",n/1e3);
        return String.format(Locale.US,"%.0f",n);
    }
    private void refreshHud() {
        if(!getConfig().getBoolean("hud.enabled",true))return;
        for(Player p:Bukkit.getOnlinePlayers())hud(p,load(p.getUniqueId()));
    }
    private void hud(Player p,Data d) {
        if(!getConfig().getBoolean("hud.enabled",true))return;
        p.sendActionBar(Component.text("✦ "+fmt(d.strength)+" силы  │  "+rank(d)+"  │  R"+d.rebirths+"  │  "+d.coins+" монет",NamedTextColor.AQUA));
    }

    private void loadLocations() {
        ConfigurationSection section=getConfig().getConfigurationSection("mobs.spawns");
        if(section!=null)for(String key:section.getKeys(false)) {
            MobType type=MobType.from(key); if(type!=null) {
                String base="mobs.spawns."+key;
                World w=Bukkit.getWorld(getConfig().getString(base+".world","world"));
                if(w!=null)mobSpawns.put(type,new Location(w,getConfig().getDouble(base+".x"),getConfig().getDouble(base+".y"),getConfig().getDouble(base+".z"),(float)getConfig().getDouble(base+".yaw"),0));
            }
        }
        String world=getConfig().getString("shop.world","");
        if(!world.isBlank()&&Bukkit.getWorld(world)!=null)shopLocation=new Location(Bukkit.getWorld(world),getConfig().getDouble("shop.x"),getConfig().getDouble("shop.y"),getConfig().getDouble("shop.z"));
    }

    private void spawnMob(MobType type,Location loc) {
        if(loc==null||loc.getWorld()==null)return;
        Slime hitbox=loc.getWorld().spawn(loc,Slime.class,slime->{
            slime.setSize(type.size); slime.setInvisible(true); slime.setSilent(true); slime.setAI(true);
            slime.setRemoveWhenFarAway(false); slime.setPersistent(true);
            slime.getPersistentDataContainer().set(mobKey,PersistentDataType.STRING,type.key);
            slime.setCustomNameVisible(true); slime.setCustomName("§a"+type.display+" §c"+(int)type.hp+"❤");
            if(slime.getAttribute(Attribute.MAX_HEALTH)!=null)slime.getAttribute(Attribute.MAX_HEALTH).setBaseValue(type.hp);
            slime.setHealth(type.hp);
        });
        ItemStack model=new ItemStack(Material.PAPER);
        ItemMeta meta=model.getItemMeta(); meta.setCustomModelData(type.model); meta.setDisplayName(type.display); model.setItemMeta(meta);
        ItemDisplay display=loc.getWorld().spawn(loc,ItemDisplay.class,d->{
            d.setItemStack(model); d.setSilent(true); d.setPersistent(true);
            d.setBillboard(Display.Billboard.CENTER);
            d.setTransformation(new org.bukkit.util.Transformation(new org.joml.Vector3f(-0.5f,0f,-0.5f),new org.joml.Quaternionf(),new org.joml.Vector3f(2.0f),new org.joml.Quaternionf()));
        });
        hitbox.addPassenger(display);
    }

    @EventHandler public void mobHit(EntityDamageEvent e) {
        if(!(e.getEntity() instanceof Slime slime)||!slime.getPersistentDataContainer().has(mobKey,PersistentDataType.STRING))return;
        slime.getWorld().playSound(slime.getLocation(),Sound.ENTITY_ZOMBIE_HURT,0.65f,1.15f);
        Bukkit.getScheduler().runTask(this,()->{
            if(!slime.isValid())return;
            MobType type=MobType.from(slime.getPersistentDataContainer().get(mobKey,PersistentDataType.STRING));
            if(type!=null)slime.setCustomName("§a"+type.display+" §c"+Math.max(0,(int)slime.getHealth())+"❤");
        });
    }

    @EventHandler public void mobDeath(EntityDeathEvent e) {
        if(!(e.getEntity() instanceof Slime slime))return;
        String key=slime.getPersistentDataContainer().get(mobKey,PersistentDataType.STRING);
        MobType type=MobType.from(key); if(type==null)return;
        e.getDrops().clear(); e.setDroppedExp(0);
        Player killer=slime.getKiller();
        if(killer!=null) {
            int coins=ThreadLocalRandom.current().nextInt(type.coinMin,type.coinMax+1);
            Data d=load(killer.getUniqueId()); d.coins+=coins; save(killer.getUniqueId());
            killer.sendMessage(Component.text("+"+coins+" монет за "+type.display,NamedTextColor.GOLD));
        }
        Location respawn=mobSpawns.getOrDefault(type,slime.getLocation()).clone();
        Bukkit.getScheduler().runTask(this,()->spawnMob(type,respawn));
    }

    private void saveMobSpawn(Player p,MobType type) {
        Location l=p.getLocation().getBlock().getLocation().add(0.5,0,0.5);
        mobSpawns.put(type,l);
        String b="mobs.spawns."+type.key;
        getConfig().set(b+".world",l.getWorld().getName()); getConfig().set(b+".x",l.getX());
        getConfig().set(b+".y",l.getY()); getConfig().set(b+".z",l.getZ()); getConfig().set(b+".yaw",l.getYaw());
        saveConfig(); spawnMob(type,l);
        p.sendMessage(Component.text(type.display+" создан! После убийства он появится здесь снова.",NamedTextColor.GREEN));
    }

    private void saveShop(Player p) {
        shopLocation=p.getLocation().getBlock().getLocation().add(0.5,0,0.5);
        getConfig().set("shop.world",shopLocation.getWorld().getName()); getConfig().set("shop.x",shopLocation.getX());
        getConfig().set("shop.y",shopLocation.getY()); getConfig().set("shop.z",shopLocation.getZ()); saveConfig();
        p.sendMessage(Component.text("Зона магазина установлена. Подойди к этой точке, чтобы открыть меню.",NamedTextColor.GREEN));
    }

    private void checkShopAndPets() {
        if(shopLocation!=null)for(Player p:Bukkit.getOnlinePlayers()) {
            boolean near=p.getWorld().equals(shopLocation.getWorld())&&p.getLocation().distanceSquared(shopLocation)<=6.25;
            if(near&&!insideShop.contains(p.getUniqueId())) { insideShop.add(p.getUniqueId()); openShop(p); }
            else if(!near)insideShop.remove(p.getUniqueId());
        }
        for(Player p:Bukkit.getOnlinePlayers()) {
            UUID id=p.getUniqueId(),petId=petEntities.get(id); if(petId==null)continue;
            Entity pet=Bukkit.getEntity(petId);
            if(pet==null||!pet.isValid()){petEntities.remove(id);spawnPet(p);continue;}
            if(pet.getWorld().equals(p.getWorld())&&pet.getLocation().distanceSquared(p.getLocation())>25) {
                Location behind=p.getLocation().clone().add(-Math.sin(Math.toRadians(p.getLocation().getYaw()))*1.3,0,Math.cos(Math.toRadians(p.getLocation().getYaw()))*1.3);
                behind.setYaw(p.getLocation().getYaw()); pet.teleport(behind);
            }
        }
    }

    private void openShop(Player p) {
        ShopHolder holder=new ShopHolder();
        Inventory inv=Bukkit.createInventory(holder,27,Component.text("✦ МАГАЗИН ОХОТНИКА ✦",NamedTextColor.GOLD)); holder.inventory=inv;
        for(int i=0;i<27;i++)inv.setItem(i,item(Material.GRAY_STAINED_GLASS_PANE," ", ""));
        Data d=load(p.getUniqueId());
        inv.setItem(11,item(Material.SUGAR,"§bУскорение","§7Уровень: §f"+d.speedLevel+"§7/10","§7Быстрее ходьба","§eЦена: "+speedCost(d.speedLevel)+" монет"));
        inv.setItem(13,item(Material.BLAZE_POWDER,"§cСила клика","§7Уровень: §f"+d.powerLevel+"§7/20","§7Больше силы за клик","§eЦена: "+powerCost(d.powerLevel)+" монет"));
        inv.setItem(15,item(Material.CHEST,"§dКейс питомцев","§7Случайный питомец","§eЦена: 500 монет"));
        inv.setItem(22,item(Material.GOLD_INGOT,"§6Твой баланс","§f"+d.coins+" монет"));
        p.openInventory(inv);
    }
    private int speedCost(int level){return 150*(level+1)*(level+1);}
    private int powerCost(int level){return 250*(level+1)*(level+1);}
    private ItemStack item(Material material,String name,String... lore) {
        ItemStack it=new ItemStack(material); ItemMeta m=it.getItemMeta(); m.setDisplayName(name);
        m.setLore(Arrays.asList(lore)); it.setItemMeta(m); return it;
    }

    @EventHandler public void inventoryClick(InventoryClickEvent e) {
        if(!(e.getView().getTopInventory().getHolder() instanceof ShopHolder))return;
        e.setCancelled(true); if(!(e.getWhoClicked() instanceof Player p))return;
        int slot=e.getRawSlot(); Data d=load(p.getUniqueId());
        if(slot==11) {
            if(d.speedLevel>=10){p.sendMessage("§cСкорость уже максимальная.");return;}
            int cost=speedCost(d.speedLevel); if(!spend(p,d,cost))return;
            d.speedLevel++; applyUpgrades(p); p.sendMessage("§bСкорость улучшена до "+d.speedLevel+" уровня.");
        } else if(slot==13) {
            if(d.powerLevel>=20){p.sendMessage("§cСила клика уже максимальная.");return;}
            int cost=powerCost(d.powerLevel); if(!spend(p,d,cost))return;
            d.powerLevel++; p.sendMessage("§cСила клика улучшена до "+d.powerLevel+" уровня.");
        } else if(slot==15) openPetCase(p,d);
        save(p.getUniqueId()); if(p.getOpenInventory().getTopInventory().getHolder() instanceof ShopHolder)openShop(p);
    }

    private boolean spend(Player p,Data d,int amount) {
        if(d.coins<amount){p.sendMessage(Component.text("Не хватает монет! Нужно "+amount+".",NamedTextColor.RED));return false;}
        d.coins-=amount; return true;
    }
    private void applyUpgrades(Player p) {
        Data d=load(p.getUniqueId());
        p.removePotionEffect(PotionEffectType.SPEED);
        if(d.speedLevel>0)p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,20*60*60,d.speedLevel-1,true,false,false));
    }

    private void openPetCase(Player p,Data d) {
        if(!spend(p,d,500))return;
        String[] pets={"wolf","fox","cat","allay"};
        String pet=pets[ThreadLocalRandom.current().nextInt(pets.length)];
        if(!d.pets.add(pet)){d.coins+=200;p.sendMessage(Component.text("Повторный питомец! Компенсация: 200 монет.",NamedTextColor.GOLD));}
        else {d.activePet=pet;p.sendMessage(Component.text("Из кейса выпал питомец: "+petName(pet)+"!",NamedTextColor.LIGHT_PURPLE));spawnPet(p);}
        save(p.getUniqueId());
    }
    private String petName(String id){return switch(id){case "wolf"->"Волк";case "fox"->"Лиса";case "cat"->"Кот";default->"Аллай";};}
    private void spawnPet(Player p) {
        Data d=load(p.getUniqueId()); if(d.activePet==null||d.activePet.isBlank())return;
        UUID old=petEntities.remove(p.getUniqueId()); if(old!=null){Entity e=Bukkit.getEntity(old);if(e!=null)e.remove();}
        Location at=p.getLocation().clone().add(1,0,1); Entity pet;
        switch(d.activePet) {
            case "wolf" -> { Wolf w=at.getWorld().spawn(at,Wolf.class); w.setTamed(true); w.setOwner(p); pet=w; }
            case "fox" -> pet=at.getWorld().spawn(at,Fox.class);
            case "cat" -> { Cat c=at.getWorld().spawn(at,Cat.class); c.setTamed(true); c.setOwner(p); pet=c; }
            default -> pet=at.getWorld().spawn(at,Allay.class);
        }
        pet.setSilent(true); pet.setInvulnerable(true); pet.setPersistent(true); pet.setCustomName("§d"+petName(d.activePet)); pet.setCustomNameVisible(false);
        petEntities.put(p.getUniqueId(),pet.getUniqueId());
    }

    @Override public boolean onCommand(CommandSender sender,Command cmd,String label,String[] args) {
        if(args.length==0||args[0].equalsIgnoreCase("stats")) {
            if(sender instanceof Player p)stats(p); else sender.sendMessage("Player only."); return true;
        }
        String sub=args[0].toLowerCase(Locale.ROOT);
        if(sub.equals("spawn")) {
            if(!sender.hasPermission("olymp.hunters.admin")){sender.sendMessage("§cНет прав.");return true;}
            if(!(sender instanceof Player p)){sender.sendMessage("Only players.");return true;}
            if(args.length<2){p.sendMessage("§cИспользуй: /hunt spawn goblin|orc|golem|demon");return true;}
            MobType type=MobType.from(args[1]); if(type==null){p.sendMessage("§cНеизвестный монстр.");return true;}
            saveMobSpawn(p,type); return true;
        }
        if(sub.equals("shop")) {
            if(!sender.hasPermission("olymp.hunters.admin")){if(sender instanceof Player p)openShop(p);return true;}
            if(sender instanceof Player p)saveShop(p); else sender.sendMessage("Only players."); return true;
        }
        if(sub.equals("rebirth")) {
            if(!(sender instanceof Player p))return true;
            Data d=load(p.getUniqueId()); double need=rebirthCost(d.rebirths+1);
            if(d.strength<need){p.sendMessage(Component.text("Нужно силы: "+fmt(need),NamedTextColor.RED));return true;}
            d.strength=0; d.level=1; d.rebirths++; save(p.getUniqueId());
            p.sendMessage(Component.text("ПЕРЕРОЖДЕНИЕ! Новый ранг: "+rank(d),NamedTextColor.LIGHT_PURPLE)); hud(p,d); return true;
        }
        if(sub.equals("pets")) {
            if(sender instanceof Player p){Data d=load(p.getUniqueId());p.sendMessage("§dПитомцы: "+(d.pets.isEmpty()?"нет":d.pets.stream().map(this::petName).toList()));p.sendMessage("§7Активный: "+(d.activePet.isBlank()?"нет":petName(d.activePet)));}
            return true;
        }
        if(sub.equals("menu")) { if(sender instanceof Player p)openShop(p); return true; }
        if(sub.equals("reload")&&sender.hasPermission("olymp.hunters.admin")) {
            reloadConfig(); cooldown=Math.max(100,getConfig().getLong("click.cooldown-ms",450)); sender.sendMessage("§aOlympHunters config reloaded.");return true;
        }
        sender.sendMessage("§e/hunt stats | spawn <mob> | shop | rebirth | pets");
        return true;
    }

    private void stats(Player p) {
        Data d=load(p.getUniqueId());
        p.sendMessage(Component.text("✦ OLYMP HUNTERS ✦",NamedTextColor.AQUA));
        p.sendMessage("Сила: "+fmt(d.strength)+" | Уровень: "+d.level);
        p.sendMessage("Ранг: "+rank(d)+" | Перерождения: "+d.rebirths);
        p.sendMessage("Монеты: "+d.coins+" | Усиления: скорость "+d.speedLevel+", сила "+d.powerLevel);
        p.sendMessage("Следующее перерождение: "+fmt(rebirthCost(d.rebirths+1)));
    }

    private static final class ShopHolder implements InventoryHolder {
        Inventory inventory;
        @Override public Inventory getInventory(){return inventory;}
    }
    private static final class Data {
        double strength; int level=1,rebirths,coins,speedLevel,powerLevel;
        Set<String> pets=new LinkedHashSet<>(); String activePet="";
    }
    private enum MobType {
        GOBLIN("goblin","Гоблин",300,20,40,2,9001,1),
        ORC("orc","Орк",650,45,75,3,9002,2),
        GOLEM("golem","Голем",1500,90,140,4,9003,3),
        DEMON("demon","Демон",3500,180,260,5,9004,4);
        final String key,display; final double hp; final int coinMin,coinMax,size,model;
        MobType(String key,String display,double hp,int min,int max,int size,int model,int unused){this.key=key;this.display=display;this.hp=hp;coinMin=min;coinMax=max;this.size=size;this.model=model;}
        static MobType from(String s){if(s==null)return null;for(MobType t:values())if(t.key.equalsIgnoreCase(s))return t;return null;}
    }
}
