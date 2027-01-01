package com.Nanbin.client.CRTRailwaySignEditor.render;

import com.Nanbin.Init;
import com.Nanbin.Registry.RegBlock.*;
import com.Nanbin.client.JavaScriptSupport.CRTJsSignLoader;
import com.mojang.blaze3d.platform.NativeImage;
import mtr.client.ClientData;
import mtr.client.CustomResources;
import mtr.data.RailwayData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import com.Nanbin.InterfaceClass.CRTSignElement;
import com.Nanbin.InterfaceClass.CRTSignElementType;
import com.Nanbin.InterfaceClass.CRTSignLayout;
import com.Nanbin.packet.LayoutPacket;

/** Keep GPU operations on the client thread. The worker only sees snapshots of sign and station data. */
public final class LayoutTexture {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(Thread.ofPlatform().daemon().name("Nanbin sign painter").factory());
    private static final LinkedHashMap<BlockPos, LayoutTexture> CACHE = new LinkedHashMap<>(64, .75f, true);
    private static final LayoutTexture PREVIEW = new LayoutTexture();
    private static int serial;
    private final Identifier texture = Init.id("layout/" + (++serial));
    private String source;
    private DynamicTexture uploaded;
    private CompletableFuture<BufferedImage> job;
    private long next;
    private boolean visible;

    public static void clear() {
        Minecraft.getInstance().execute(() -> {
            CACHE.values().forEach(LayoutTexture::release);
            CACHE.clear();
        });
    }

    private void release() {
        if (job != null) job.cancel(false);
        if (uploaded != null) Minecraft.getInstance().getTextureManager().release(texture);
    }

    public static Identifier get(BlockPos pos, String json, int cells) {
        if (json.isEmpty()) return null;
        var entry = CACHE.computeIfAbsent(pos.immutable(), ignored -> new LayoutTexture());
        if (CACHE.size() > 64) CACHE.remove(CACHE.keySet().iterator().next()).release();
        return bake(pos,json,cells,entry);
    }

    public static Identifier preview(BlockPos pos, String json, int cells) {
        return bake(pos,json,cells,PREVIEW);
    }

    private static Identifier bake(BlockPos pos, String json, int cells, LayoutTexture entry) {
        if (!json.equals(entry.source)) {
            entry.source = json;
            entry.visible = false;
            entry.next = 0;
            if (entry.job != null) entry.job.cancel(false);
            entry.job = null;
        }
        if (entry.job != null && entry.job.isDone()) {
            BufferedImage image = entry.job.getNow(null);
            entry.job = null;
            if (image != null) entry.upload(image);
        }
        long now = System.nanoTime();
        if (entry.job == null && (entry.next == 0 || now >= entry.next)) {
            entry.next = now + 5_000_000_000L;
            if (!LayoutPacket.valid(json)) return null;
            var layout = CRTSignLayout.fromJson(json);
            if (layout == null || (layout.isBlank() && !layout.hasJsStyle())) return null;
            layout.normalizeGeometry(cells);
            layout.applyPaddingAuto();
            if (!layout.hasJsStyle() && layout.collectBindingIds().isEmpty()) entry.next = Long.MAX_VALUE;
            else if (layout.hasJsStyle()) entry.next = now + 1_000_000_000L;
            Map<String,Object> data = new HashMap<>();
            Map<Integer,String> names = new LinkedHashMap<>(), numbers = new LinkedHashMap<>();
            List<String> exits = new ArrayList<>();
            var station = RailwayData.getStation(ClientData.STATIONS, ClientData.DATA_CACHE, pos);
            if (station != null) {
                data.put("stationNames", station.name);
                ClientData.DATA_CACHE.getAllRoutesIncludingConnectingStations(station).forEach((color,route) -> {
                    names.put(color, route.name);
                    numbers.put(color, route.name.split("\\|",2)[0].replace("号线", ""));
                });
                exits.addAll(station.getGeneratedExits().keySet());
            }
            data.put("routeNames", names);
            data.put("routeNumbers", numbers);
            data.put("exitNumbers", exits);
            data.put("selectedColors", layout.jsSelectedIds.isEmpty() ? new ArrayList<>(names.keySet()) : layout.jsSelectedIds.stream().map(Long::intValue).toList());
            Map<String,Identifier> icons = new HashMap<>();
            for (var row : layout.rows) for (var el : row.elements) {
                var sign = CustomResources.CUSTOM_SIGNS.get(el.icon);
                if (sign != null) icons.put(el.icon, sign.textureId);
                if (el.bindingIds.isEmpty()) continue;
                long id = el.bindingIds.getFirst();
                String value = switch (el.binding) {
                    case ROUTE_NAME -> names.get((int)id);
                    case ROUTE_NUMBER -> numbers.get((int)id);
                    case STATION -> ClientData.DATA_CACHE.stationIdMap.containsKey(id) ? ClientData.DATA_CACHE.stationIdMap.get(id).name : null;
                    case PLATFORM -> ClientData.DATA_CACHE.platformIdMap.containsKey(id) ? ClientData.DATA_CACHE.platformIdMap.get(id).name : null;
                    default -> null;
                };
                if (value != null) {
                    var text = value.split("\\|", 2);
                    el.text = el.textZh = text[0];
                    el.textEn = text.length > 1 ? text[1] : "";
                }
                if (el.binding == CRTSignElement.DataBinding.ROUTE_LINES) {
                    el.lines.clear();
                    for (Long color : el.bindingIds) if (numbers.containsKey(color.intValue())) el.lines.add(new CRTSignElement.LineItem(numbers.get(color.intValue()), color.intValue() | 0xff000000));
                }
            }
            var resources = Minecraft.getInstance().getResourceManager();
            entry.job = CompletableFuture.supplyAsync(() -> {
                int w = 128 * cells, h = 128;
                if (layout.hasJsStyle()) return CRTJsSignLoader.render(layout.jsStyleId,w,h,data);
                BufferedImage out = new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = out.createGraphics();
                try {
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setColor(new Color(layout.backgroundColor,true));
                    g.fillRect(0,0,w,h);
                    int rowHeight = h/layout.rows.size(), y = 0;
                    for (var row : layout.rows) {
                        if (row.backgroundColor != null) {
                            g.setColor(new Color(row.backgroundColor,true));
                            g.fillRect(0,y,w,rowHeight);
                        }
                        double sum = row.elements.stream().mapToDouble(LayoutTexture::weight).sum();
                        double x = 0;
                        for (var el : row.elements) {
                            double end = x + w * weight(el)/sum;
                            int width = (int)end - (int)x;
                            Graphics2D cell = (Graphics2D)g.create((int)x,y,width,rowHeight);
                            try {
                                BufferedImage icon = null;
                                if (el.type == CRTSignElementType.ICON && icons.containsKey(el.icon)) {
                                    try (var stream = resources.open(icons.get(el.icon))) { icon = ImageIO.read(stream); }
                                    catch (java.io.IOException ignored) { }
                                }
                                draw(cell, el, width, rowHeight, icon);
                            } finally { cell.dispose(); }
                            x = end;
                        }
                        y += rowHeight;
                    }
                    if (layout.frameWidth > 0) {
                        g.setColor(new Color(layout.frameColor,true));
                        g.setStroke(new BasicStroke(Math.max(1, 2f * h * layout.frameWidth/layout.layoutHeight())));
                        g.drawRect(0,0,w-1,h-1);
                    }
                } finally { g.dispose(); }
                return out;
            },WORKER).exceptionally(error -> { Init.LOGGER.warn("CRT sign baking failed",error); return null; });
        }
        return entry.visible ? entry.texture : null;
    }

    private void upload(BufferedImage image) {
        int w=image.getWidth(), h=image.getHeight();
        var pixels = new NativeImage(NativeImage.Format.RGBA,w,h,false);
        for (int y=0;y<h;y++) for (int x=0;x<w;x++) pixels.setPixel(x,y,image.getRGB(x,y));
        if (uploaded == null || uploaded.getPixels().getWidth()!=w || uploaded.getPixels().getHeight()!=h) {
            uploaded = new DynamicTexture(texture::toString,pixels);
            Minecraft.getInstance().getTextureManager().register(texture,uploaded);
        } else {
            uploaded.setPixels(pixels);
            uploaded.upload();
        }
        visible = true;
    }

    private static double weight(CRTSignElement e) {
        return switch (e.type) {
            case SPACE -> Math.max(.1,e.widthRatio);
            case BILINGUAL_GRID -> Math.max(2,e.bilingualItems.size());
            case BILINGUAL_TEXT, SMALL_BILINGUAL_TEXT, TEXT_LINE -> Math.max(1.5, Math.max(e.textZh.length()*.65,e.textEn.length()*.22));
            case ROUTE_INFO, NUMBER_LINE -> Math.max(1,e.lines.size());
            default -> 1;
        };
    }

    private static void draw(Graphics2D g, CRTSignElement e, int w, int h, BufferedImage icon) {
        if (e.backgroundColor != null) { g.setColor(new Color(e.backgroundColor,true)); g.fillRect(0,0,w,h); }
        g.translate(h*e.paddingLeft,h*e.paddingTop);
        w -= (int)(h*(e.paddingLeft+e.paddingRight));
        h -= (int)(h*(e.paddingTop+e.paddingBottom));
        if (w<=0 || h<=0) return;
        g.setColor(new Color(e.color,true));
        // 上游 CRTSignLayoutPainter 走 CustomFontTextureCache 的 nanbin:font 字形，
        // 这里复用 CRTJsSignLoader 在资源重载时加载的同一字体，避免系统字体缺中文字形。
        g.setFont(CRTJsSignLoader.font().deriveFont(e.bold ? Font.BOLD : Font.PLAIN,64f));
        switch (e.type) {
            case SPACE -> { }
            case ARROW -> text(g,switch(e.arrowDirection) {
                case UP -> "↑"; case DOWN -> "↓"; case LEFT -> "←"; case RIGHT -> "→";
                case LEFT_UP -> "↖"; case RIGHT_UP -> "↗"; case RIGHT_DOWN -> "↘"; case LEFT_DOWN -> "↙";
            },0,0,w,h);
            case ICON -> {
                int size=Math.min(w,h);
                g.rotate(Math.toRadians(e.rotation),w/2.,h/2.);
                if (icon != null) g.drawImage(icon,(w-size)/2,(h-size)/2,size,size,null);
                else text(g,e.icon,0,0,w,h);
            }
            case ENTRANCE, EXIT -> text(g,e.code,0,0,w,h);
            case EXIT_INFO -> { text(g,e.code,0,0,w/2,h); bilingual(g,e.textZh,e.textEn,w/2,0,w/2,h); }
            case BIG_NUMBER -> text(g,e.text,0,0,w,h);
            case NUMBER_LINE, ROUTE_INFO -> {
                int n=e.lines.size()+(e.type==CRTSignElementType.ROUTE_INFO ? 1 : 0);
                if (n==0) return;
                int x=0;
                for (var line:e.lines) {
                    g.setColor(new Color(line.color,true)); g.fillRect(x,0,Math.max(1,w/n-2),h);
                    g.setColor(Color.WHITE); text(g,line.number,x,0,w/n,h); x+=w/n;
                }
                g.setColor(new Color(e.textColor,true));
                if (n>e.lines.size()) bilingual(g,e.textZh,e.textEn,x,0,w/n,h);
            }
            case BILINGUAL_GRID -> {
                int rows=Math.clamp(e.gridRows,1,2), cols=Math.max(1,Math.ceilDiv(e.bilingualItems.size(),rows));
                int i=0;
                for (var item:e.bilingualItems) { bilingual(g,item.zh,item.en,i%cols*w/cols,i/cols*h/rows,w/cols,h/rows); i++; }
            }
            default -> bilingual(g,e.textZh.isBlank()?e.text:e.textZh,e.textEn,0,0,w,h);
        }
    }

    private static void bilingual(Graphics2D g,String zh,String en,int x,int y,int w,int h) {
        int top=en.isEmpty()?h:h*2/3;
        text(g,zh,x,y,w,top); text(g,en,x,y+top,w,h-top);
    }

    private static void text(Graphics2D g,String text,int x,int y,int w,int h) {
        if (text.isBlank() || w<=0 || h<=0) return;
        var metrics=g.getFontMetrics();
        double scale=Math.min((double)w/Math.max(1,metrics.stringWidth(text)),(double)h/metrics.getHeight());
        var old=g.getTransform();
        g.translate(x+(w-metrics.stringWidth(text)*scale)/2,y+(h-metrics.getHeight()*scale)/2);
        g.scale(scale,scale); g.drawString(text,0,metrics.getAscent()); g.setTransform(old);
    }
}
