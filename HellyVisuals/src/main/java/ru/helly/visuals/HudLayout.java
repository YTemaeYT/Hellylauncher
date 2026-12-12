package ru.helly.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/** Independent persistent layout for every HUD widget. */
public final class HudLayout {
    public static final String[] NAMES = {"MAIN HUD","BETTER NEAR","ARMOR HUD","PING HUD","BIOME HUD","KEYSTROKES","WORLD CLOCK","SPEEDOMETER","DAY COUNTER","POTION HUD","HELD ITEM HUD","TARGET HUD","SATURATION","HEALTH HUD","FOOD HUD","XP HUD","TOTEM COUNTER","PEARL COUNTER","GAPPLE COUNTER","DIMENSION HUD","FPS GRAPH"};
    public static final int COUNT = NAMES.length;
    public static final int[] DX = new int[COUNT], DY = new int[COUNT];
    public static final float[] SCALE = new float[COUNT];
    public static final int[] TINT = new int[COUNT];
    public static final int[] ALPHA = new int[COUNT];
    static {
        for (int i=0;i<COUNT;i++){ SCALE[i]=1.0f; TINT[i]=-1; ALPHA[i]=100; }
    }
    private static Path path() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config").resolve("hellyvisuals-layout.properties");
    }
    public static void load() {
        Properties p=new Properties(); Path path=path();
        if (!Files.isRegularFile(path)) return;
        try(InputStream in=Files.newInputStream(path)){ p.load(in);
            for(int i=0;i<COUNT;i++){
                DX[i]=Integer.parseInt(p.getProperty("x"+i,"0"));
                DY[i]=Integer.parseInt(p.getProperty("y"+i,"0"));
                SCALE[i]=Math.max(.5f,Math.min(2.0f,Float.parseFloat(p.getProperty("s"+i,"1"))));
                TINT[i]=Integer.parseInt(p.getProperty("c"+i,"-1"));
                ALPHA[i]=Math.max(10,Math.min(100,Integer.parseInt(p.getProperty("a"+i,"100"))));
            }
        } catch(Exception ignored) {}
    }
    public static void save() {
        Properties p=new Properties();
        for(int i=0;i<COUNT;i++){p.setProperty("x"+i,""+DX[i]);p.setProperty("y"+i,""+DY[i]);p.setProperty("s"+i,""+SCALE[i]);p.setProperty("c"+i,""+TINT[i]);p.setProperty("a"+i,""+ALPHA[i]);}
        try{Files.createDirectories(path().getParent());try(OutputStream out=Files.newOutputStream(path())){p.store(out,"HellyVisuals individual HUD layout");}}catch(IOException ignored){}
    }
    public static int accent(int id,int fallback) { return TINT[id] < 0 ? fallback : TINT[id]; }
    public static int panel(int id,int color) { int a=(color>>>24)&255; a=a*ALPHA[id]/100; return (color&0x00FFFFFF)|(a<<24); }
    public static void draw(DrawContext c,int id,Runnable renderer) {
        c.getMatrices().push();
        c.getMatrices().translate(DX[id],DY[id],0);
        c.getMatrices().scale(SCALE[id],SCALE[id],1);
        renderer.run();
        c.getMatrices().pop();
    }
    private HudLayout(){}
}