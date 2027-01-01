package com.Nanbin.client.Screen;

import com.Nanbin.Registry.RegBlock.*;
import com.Nanbin.client.JavaScriptSupport.CRTJsSignLoader;
import io.netty.buffer.Unpooled;
import mtr.RegistryClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.Nanbin.Init;
import com.Nanbin.Registry.RegBlock.BlockCRTRailwaySign;
import com.Nanbin.InterfaceClass.CRTSignElement;
import com.Nanbin.InterfaceClass.CRTSignElementType;
import com.Nanbin.InterfaceClass.CRTSignHistory;
import com.Nanbin.InterfaceClass.CRTSignLayout;
import com.Nanbin.packet.LayoutPacket;
import com.Nanbin.client.CRTRailwaySignEditor.render.LayoutTexture;

/** Row-based CRT layout authoring. All operations edit a local copy until explicitly saved. */
public final class CRTSignEditorScreen extends Screen {
    private final BlockPos pos;
    private final int cells;
    private final CRTSignHistory history = new CRTSignHistory();
    private CRTSignLayout layout;
    private int row, index;
    private EditBox content, color;
    private String status = "";
    private int x, y;

    public static boolean supports(BlockPos pos) {
        var level = Minecraft.getInstance().level;
        return level != null && level.getBlockEntity(pos) instanceof BlockCRTRailwaySign.Entity;
    }

    public CRTSignEditorScreen(BlockPos pos) {
        super(Component.literal("CRT · Layout"));
        this.pos = pos;
        var entity = (BlockCRTRailwaySign.Entity) Minecraft.getInstance().level.getBlockEntity(pos);
        cells = entity.getSignIds().length;
        layout = CRTSignLayout.fromJson(entity.layout());
        if (layout == null || layout.rows.isEmpty()) layout = CRTSignLayout.createBlank(cells);
    }

    private List<CRTSignElement> line() { return layout.rows.get(row).elements; }
    private CRTSignElement selected() { return line().isEmpty() ? null : line().get(index); }

    private void refresh() {
        row = Math.clamp(row, 0, layout.rows.size()-1);
        index = Math.clamp(index, 0, Math.max(0,line().size()-1));
        layout.normalizeGeometry(cells);
        layout.applyPaddingAuto();
        CRTSignElement e = selected();
        content.setValue(e == null ? "" : switch(e.type) {
            case ICON -> e.icon;
            case ARROW -> e.arrowDirection.id;
            case NUMBER_LINE, ROUTE_INFO -> String.join(",",e.lines.stream().map(i->i.number).toList());
            case EXIT, ENTRANCE, EXIT_INFO -> e.code;
            case SPACE -> Float.toString(e.widthRatio);
            case BIG_NUMBER -> e.text;
            case BILINGUAL_GRID -> String.join(";",e.bilingualItems.stream().map(i -> i.zh+"|"+i.en).toList());
            default -> (e.textZh.isBlank()?e.text:e.textZh)+"|"+e.textEn;
        });
        color.setValue(CRTSignElement.toHex(e == null ? layout.backgroundColor : e.color));
        status = "";
    }

    private void change(Runnable action) {
        history.push(layout,"edit");
        action.run();
        refresh();
    }

    private void apply() {
        var e = selected();
        String text = content.getValue();
        int ink = CRTSignElement.parseColor(color.getValue(), e == null ? layout.backgroundColor : e.color);
        if (e == null) { layout.backgroundColor = ink; return; }
        e.color = ink;
        switch (e.type) {
            case ICON -> e.setIcon(text);
            case ARROW -> e.arrowDirection = CRTSignElement.ArrowDirection.fromId(text);
            case NUMBER_LINE, ROUTE_INFO -> {
                String[] labels=text.split(",", 12);
                for (int i=0;i<labels.length;i++) {
                    if (i>=e.lines.size()) e.lines.add(new CRTSignElement.LineItem(labels[i],ink));
                    else e.lines.get(i).number = labels[i];
                }
                e.lines.subList(labels.length,e.lines.size()).clear();
            }
            case EXIT, ENTRANCE, EXIT_INFO -> e.code = text;
            case SPACE -> { try { float ratio = Float.parseFloat(text); if (Float.isFinite(ratio)) e.widthRatio = Math.clamp(ratio,.05f,10f); } catch (NumberFormatException ignored) {} }
            case BIG_NUMBER -> e.text = text;
            case BILINGUAL_GRID -> {
                e.bilingualItems.clear();
                for (String label : text.split(";",16)) {
                    String[] pair=label.split("[|]",2);
                    e.bilingualItems.add(new CRTSignElement.BilingualItem(pair[0],pair.length==2?pair[1]:""));
                }
            }
            default -> {
                String[] pair = text.split("[|]",2);
                e.text = e.textZh = pair[0];
                e.textEn = pair.length==2?pair[1]:"";
            }
        }
    }

    private void button(int col,int line,String caption,Runnable press) {
        addRenderableWidget(Button.builder(Component.literal(caption), ignored->press.run()).bounds(x+col*50,y+line*21,49,19).build());
    }

    @Override protected void init() {
        x = width/2-150;
        y = height-114;
        content = addRenderableWidget(new EditBox(font,x,y+42,173,18,title));
        color = addRenderableWidget(new EditBox(font,x+177,y+42,69,18,title));
        content.setMaxLength(256);
        color.setMaxLength(9);
        button(0,0,"Row <",()->{row--;refresh();});
        button(1,0,"Row >",()->{row++;refresh();});
        button(2,0,"+ Row",()->{if(layout.rows.size()<8) change(()->layout.addRow(++row));});
        button(3,0,"- Row",()->{if(layout.rows.size()>1) change(()->layout.rows.remove(row));});
        button(4,0,"Up",()->{if(row>0) change(()->Collections.swap(layout.rows,row,row-- -1));});
        button(5,0,"Down",()->{if(row+1<layout.rows.size()) change(()->Collections.swap(layout.rows,row,row++ +1));});
        button(0,1,"Prev",()->{index--;refresh();});
        button(1,1,"Next",()->{index++;refresh();});
        button(2,1,"Add",()->change(()->{line().add(new CRTSignElement(CRTSignElementType.BILINGUAL_TEXT));index=line().size()-1;}));
        button(3,1,"Delete",()->{if(selected()!=null) change(()->line().remove(index));});
        button(4,1,"Left",()->{if(index>0) change(()->Collections.swap(line(),index,index-- -1));});
        button(5,1,"Right",()->{if(index+1<line().size()) change(()->Collections.swap(line(),index,index++ +1));});
        button(5,2,"Apply",()->change(this::apply));
        button(0,3,"Type",()->change(()->{
            if (selected()==null) line().add(new CRTSignElement(CRTSignElementType.ARROW));
            else {var types=CRTSignElementType.values(); selected().applyDefaults(types[(selected().type.ordinal()+1)%types.length]);}
        }));
        button(1,3,"Bold",()->{if(selected()!=null) change(()->selected().bold=!selected().bold);});
        button(2,3,"BG",()->change(()->layout.backgroundColor=CRTSignElement.parseColor(color.getValue(), layout.backgroundColor)));
        button(3,3,"JS",()->change(()->{
            List<String> ids = new ArrayList<>(CRTJsSignLoader.ids());
            Collections.sort(ids); ids.add(null);
            layout.jsStyleId=ids.get((ids.indexOf(layout.jsStyleId)+1)%ids.size());
        }));
        button(4,3,"Undo",()->{if(history.canUndo()){layout=history.undo(layout);refresh();}});
        button(5,3,"Redo",()->{if(history.canRedo()){layout=history.redo(layout);refresh();}});
        button(0,4,"Copy",()->minecraft.keyboardHandler.setClipboard(layout.toJson()));
        button(1,4,"Paste",()->{
            String json=minecraft.keyboardHandler.getClipboard();
            var value = LayoutPacket.valid(json) ? CRTSignLayout.fromJson(json) : null;
            if (value!=null && !value.rows.isEmpty()) change(()->layout=value); else status="Invalid layout";
        });
        button(2,4,"Reset",()->change(()->layout=CRTSignLayout.createBlank(cells)));
        button(3,4,"MTR",()->send(""));
        button(4,4,"Cancel",this::onClose);
        button(5,4,"Save",()->send(layout.toJson()));
        refresh();
    }

    private void send(String json) {
        if (!LayoutPacket.valid(json)) {status="Limit: 8 rows / 96 elements / 16 KiB";return;}
        FriendlyByteBuf packet = new FriendlyByteBuf(Unpooled.buffer());
        packet.writeBlockPos(pos); packet.writeUtf(json,LayoutPacket.MAX);
        RegistryClient.sendToServer(LayoutPacket.UPDATE,packet);
        onClose();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        super.extractRenderState(g,mx,my,delta);
        int h=Math.min(y-42,(width-24)/cells), w=h*cells;
        var texture=LayoutTexture.preview(pos,layout.toJson(),cells);
        if (texture!=null && h>0) g.blit(RenderPipelines.GUI_TEXTURED,texture,(width-w)/2,8,0,0,w,h,w,h);
        String element=selected()==null?"+ Add":selected().type.id;
        g.centeredText(font,Component.literal("CRT   "+(row+1)+"/"+layout.rows.size()+"   "+(index+1)+"   "+element+"   "+(layout.hasJsStyle()?layout.jsStyleId:"")),width/2,y-29,0xFFFFFFFF);
        g.centeredText(font,Component.literal(status.isEmpty()?"中文 | English   ·   #RRGGBB   ·   Apply → Save":status),width/2,y-15,0xFF80DEEA);
    }
}
