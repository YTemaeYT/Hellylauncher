package ru.helly.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Visual editor: drag any widget independently; right-click opens its settings. */
public final class HudDesignerScreen extends Screen {
    private final net.minecraft.client.gui.screen.Screen parent;
    private int selected = 0;
    private boolean dragging = false;
    private int grabX, grabY;
    private boolean settingsOpen = false;
    private static final int CARD_W=118, CARD_H=20;

    public HudDesignerScreen(net.minecraft.client.gui.screen.Screen parent){ this(parent,0,false); }
    public HudDesignerScreen(net.minecraft.client.gui.screen.Screen parent,int selected,boolean openSettings){ super(Text.literal("HellyVisuals HUD Editor")); this.parent=parent; this.selected=Math.max(0,Math.min(HudLayout.COUNT-1,selected)); this.settingsOpen=openSettings; }

    private int baseX(int id){
        int sw=width, sh=height;
        return switch(id){
            case 1 -> Math.max(4,sw-184);
            case 2,3,4,9,10,12 -> 10;
            case 5 -> 10;
            case 6,7,8 -> HellyVisualsClient.hudX;
            case 11 -> (sw-166)/2;
            case 19 -> Math.max(4,sw-184);
            case 20 -> Math.max(4,sw-124);
            default -> 10;
        };
    }
    private int baseY(int id){
        int sh=height;
        return switch(id){
            case 1,9,11 -> 12;
            case 2 -> sh-35;
            case 3 -> sh-62;
            case 4 -> sh-77;
            case 5 -> 66;
            case 6 -> HellyVisualsClient.hudY+52;
            case 7 -> HellyVisualsClient.hudY+70;
            case 8 -> HellyVisualsClient.hudY+88;
            case 10 -> sh-98;
            case 12 -> sh-48;
            case 13 -> sh-118;
            case 14 -> sh-99;
            case 15 -> sh-80;
            case 16 -> sh-61;
            case 17 -> sh-42;
            case 18 -> sh-23;
            case 19 -> sh-38;
            case 20 -> 12;
            default -> HellyVisualsClient.hudY;
        };
    }
    private int px(int id){return baseX(id)+HudLayout.DX[id];}
    private int py(int id){return baseY(id)+HudLayout.DY[id];}
    private int cardW(int id){return switch(id){case 0->155;case 1,4->180;case 2->136;case 3->92;case 5->63;case 6->76;case 7->104;case 8->86;case 9->150;case 10->162;case 11->166;case 12->126;case 13,14,15,16,17,18->130;case 19->174;case 20->116;default->118;};}
    private int cardH(int id){return switch(id){case 0->47;case 1->180;case 2->53;case 3,4,6,7,8->16;case 5->63;case 9->120;case 10,11->39;case 12->20;case 13,14,15->21;case 16,17,18,19->18;case 20->44;default->20;};}

    @Override public void render(DrawContext c,int mx,int my,float delta){
        renderBackground(c,mx,my,delta);
        int accent=HellyVisualsClient.THEMES[Math.floorMod(HellyVisualsClient.theme,HellyVisualsClient.THEMES.length)];
        c.fill(0,0,width,height,0x22060A12);
        c.fill(10,10,width-10,46,0xF20F1520); c.fill(10,10,width-10,12,accent);
        c.drawTextWithShadow(textRenderer,"HUD EDITOR  /  HELLYVISUALS",20,22,0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer,"LEFT-DRAG: MOVE     RIGHT-CLICK: SETTINGS",20,34,0xFF9AA7BC);
        for(int i=0;i<HudLayout.COUNT;i++){
            int x=px(i), y=py(i);
            boolean active=i==selected;
            int color=active?0xEE28384D:0xCC111A28;
            int cw=cardW(i), ch=cardH(i);
            c.fill(x,y,x+cw,y+ch,active?0x5528384D:0x33111A28);
            c.fill(x,y,x+cw,y+2,active?HudLayout.accent(i,accent):0xAA3B4658);
            c.drawTextWithShadow(textRenderer,HudLayout.NAMES[i],x+4,y+4,active?0xFFFFFFFF:0xFFD8DFEA);
        }
        c.fill(10,height-38,width-10,height-10,0xF20F1520);
        c.drawTextWithShadow(textRenderer,"SELECTED: "+HudLayout.NAMES[selected]+"   SCALE "+Math.round(HudLayout.SCALE[selected]*100)+"%   OPACITY "+HudLayout.ALPHA[selected]+"%",18,height-28,HudLayout.accent(selected,accent));
        c.fill(width-90,height-38,width-10,height-10,accent);
        c.drawTextWithShadow(textRenderer,"DONE",width-65,height-28,0xFF10131A);
        if(settingsOpen){
            int x=Math.max(12,width/2-92), y=Math.max(54,height/2-53);
            c.fill(x,y,x+184,y+106,0xF20B0E16); c.fill(x,y,x+184,y+2,HudLayout.accent(selected,accent));
            c.drawTextWithShadow(textRenderer,"WIDGET SETTINGS",x+8,y+9,HudLayout.accent(selected,accent));
            c.drawTextWithShadow(textRenderer,"SCALE  -     +",x+8,y+27,0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer,"OPACITY  -     +",x+8,y+44,0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer,"COLOR  ◀ CYCLE  /  RESET ▶",x+8,y+63,0xFFB7C0D0);
            c.drawTextWithShadow(textRenderer,"RESET POSITION",x+8,y+84,0xFFB7C0D0);
        }
        super.render(c,mx,my,delta);
    }

    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button==1){
            for(int i=HudLayout.COUNT-1;i>=0;i--){
                if(mx>=px(i)&&mx<=px(i)+cardW(i)&&my>=py(i)&&my<=py(i)+cardH(i)){
                    selected=i; settingsOpen=true; return true;
                }
            }
            return true;
        }
        if(button!=0)return super.mouseClicked(mx,my,button);
        if(settingsOpen){
            int x=Math.max(12,width/2-92), y=Math.max(54,height/2-53);
            if(mx>=x&&mx<=x+184&&my>=y+20&&my<=y+39){
                if(mx<x+96)HudLayout.SCALE[selected]=Math.max(.5f,HudLayout.SCALE[selected]-.05f);
                else HudLayout.SCALE[selected]=Math.min(2f,HudLayout.SCALE[selected]+.05f);
                HudLayout.save(); return true;
            }
            if(mx>=x&&mx<=x+184&&my>=y+39&&my<=y+58){
                if(mx<x+96)HudLayout.ALPHA[selected]=Math.max(10,HudLayout.ALPHA[selected]-10);
                else HudLayout.ALPHA[selected]=Math.min(100,HudLayout.ALPHA[selected]+10);
                HudLayout.save(); return true;
            }
            if(mx>=x&&mx<=x+184&&my>=y+58&&my<=y+78){
                if(mx<x+96){ int current=HudLayout.TINT[selected]; HudLayout.TINT[selected]=current<0?0:(current+1)%HellyVisualsClient.THEMES.length; }
                else HudLayout.TINT[selected]=-1;
                HudLayout.save();return true;
            }
            if(mx>=x&&mx<=x+184&&my>=y+79&&my<=y+104){
                HudLayout.DX[selected]=0;HudLayout.DY[selected]=0;HudLayout.SCALE[selected]=1f;HudLayout.ALPHA[selected]=100;HudLayout.TINT[selected]=-1;
                HudLayout.save();settingsOpen=false;return true;
            }
            settingsOpen=false;return true;
        }
        if(my>=height-38&&mx>=width-90){client.setScreen(parent);return true;}
        for(int i=HudLayout.COUNT-1;i>=0;i--){
            if(mx>=px(i)&&mx<=px(i)+cardW(i)&&my>=py(i)&&my<=py(i)+cardH(i)){
                selected=i;dragging=true;grabX=(int)mx-px(i);grabY=(int)my-py(i);return true;
            }
        }
        return true;
    }
    @Override public boolean mouseDragged(double mx,double my,int button,double dx,double dy){
        if(dragging&&button==0){
            HudLayout.DX[selected]=Math.max(-width,Math.min(width,(int)mx-grabX-baseX(selected)));
            HudLayout.DY[selected]=Math.max(-height,Math.min(height,(int)my-grabY-baseY(selected)));
            return true;
        }
        return super.mouseDragged(mx,my,button,dx,dy);
    }
    @Override public boolean mouseReleased(double mx,double my,int button){
        if(button==0&&dragging){dragging=false;HudLayout.save();return true;}
        return super.mouseReleased(mx,my,button);
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(key==GLFW.GLFW_KEY_ESCAPE){if(settingsOpen){settingsOpen=false;return true;}client.setScreen(parent);return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean shouldPause(){return false;}
}