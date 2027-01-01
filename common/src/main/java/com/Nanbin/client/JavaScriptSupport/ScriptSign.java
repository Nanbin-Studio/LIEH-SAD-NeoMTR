package com.Nanbin.client.JavaScriptSupport;

import com.google.gson.Gson;
import vendor.cn.zbx1425.mtrsteamloco.org.mozilla.javascript.*;

import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import com.Nanbin.Init;

/** One isolated Rhino scope per bake. Resource-pack JS receives primitives, not Java objects. */
public final class ScriptSign {
    private static final Gson GSON = new Gson();
    private static final System.Logger LOG = System.getLogger("Nanbin CRT JS");
    private static final String API = """
        var ctx = {}, state = {}, sign = {
            getWidth: function(){return input.width}, getHeight: function(){return input.height},
            getSelectedColors: function(){return input.data.selectedColors || []},
            getStationNames: function(){return input.data.stationNames || ''},
            getExitNumbers: function(){return input.data.exitNumbers || []},
            getRouteName: function(c,en){var n=(input.data.routeNames || {})[c] || '';return en ? (n.split('|')[1] || '') : n},
            getRouteNumber: function(c){return String((input.data.routeNumbers || {})[c] || '')},
            getFormattedTime: function(pattern){return paint('time',String(pattern))}
        };
        function builder(kind) {
            var x=0,y=0,w=input.width,h=input.height,color=0,scale=1,bold=false,center=false,value='';
            return {
                pos:function(a,b){x=a;y=b;return this},size:function(a,b){w=a;h=b;return this},
                color:function(a){color=a;return this},scale:function(a){scale=a;return this},
                bold:function(a){bold=a!==false;return this},centered:function(a){center=a!==false;return this},
                text:function(a){value=String(a);return this},texture:function(a){value=String(a);return this},
                draw:function(){paint(kind,value,x,y,w,h,color,scale,bold,center)}
            };
        }
        var Rect={create:function(){return builder('rect')}}, Texture={create:function(){return builder('image')}},
            Text={create:function(){return builder('text')},measure:function(t,h){return paint('measure',String(t),h)}};
        """;
    private static final String RUN = """
        if (typeof create === 'function') create(ctx,state,sign);
        try {render(ctx,state,sign)} finally {if(typeof dispose === 'function') dispose(ctx,state,sign)}
        """;

    private final String id;
    private final Font font;
    private final Map<String, BufferedImage> textures;
    private final AtomicBoolean failed = new AtomicBoolean();
    private final Script script;

    public ScriptSign(String id, String source, Font font, Map<String, BufferedImage> textures) {
        this.id = id;
        this.font = font;
        this.textures = textures;
        script = new LimitedContext().call(cx -> cx.compileString(API + "\n" + source + "\n" + RUN, id, 1, null));
    }

    private static final class LimitedContext extends ContextFactory {
        private int remaining = 1_000_000;
        @Override protected Context makeContext() {
            Context context = super.makeContext();
            context.setLanguageVersion(Context.VERSION_ES6);
            context.setOptimizationLevel(-1);
            context.setMaximumInterpreterStackDepth(128);
            context.setClassShutter(name -> false);
            context.setInstructionObserverThreshold(10000);
            return context;
        }
        @Override protected void observeInstructionCount(Context cx, int count) {
            if ((remaining -= count) <= 0) throw new BudgetExceeded();
        }
    }

    private static final class BudgetExceeded extends Error {}

    public BufferedImage render(int width, int height, Map<String, Object> data) {
        if (width < 1 || height < 1 || (long) width * height > 8388608 || failed.get() || Context.getCurrentContext() != null) return null;
        var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            return new LimitedContext().call(cx -> {
                var scope = cx.initSafeStandardObjects();
                String json = GSON.toJson(Map.of("width", width, "height", height, "data", data));
                scope.put("payload", scope, json);
                cx.evaluateString(scope, "var input = JSON.parse(payload);", "sign-data", 1, null);
                scope.put("paint", scope, new Painter(g));
                script.exec(cx, scope);
                return image;
            });
        } catch (RuntimeException | BudgetExceeded | StackOverflowError e) {
            if (failed.compareAndSet(false, true)) LOG.log(System.Logger.Level.WARNING, "CRT sign disabled until reload: " + id, e);
            return null;
        } finally {
            g.dispose();
        }
    }

    private final class Painter extends BaseFunction {
        private final Graphics2D g;
        private final LocalDateTime now = LocalDateTime.now();
        private int calls;

        public Painter(Graphics2D g) { this.g = g; }

        @Override public Object call(Context cx, Scriptable scope, Scriptable self, Object[] args) {
            if (++calls > 1024) throw new BudgetExceeded();
            String kind = Context.toString(args[0]);
            String value = Context.toString(args[1]);
            if (value.length() > 2048) throw new BudgetExceeded();
            if (kind.equals("time")) return now.format(DateTimeFormatter.ofPattern(value));
            if (kind.equals("measure")) return text(value, 0, 0, 0, number(args[2]), 1, false, false, true);
            double x = number(args[2]), y = number(args[3]), w = number(args[4]), h = number(args[5]);
            if (w <= 0 || h <= 0) return Undefined.instance;
            int color = (int) (long) Context.toNumber(args[6]);
            g.setColor(new Color(color, (color >>> 24) != 0));
            switch (kind) {
                case "rect" -> g.fill(new Rectangle2D.Double(x, y, w, h));
                case "image" -> {
                    var texture = textures.get(value);
                    if (texture != null) g.drawImage(texture, (int)x, (int)y, (int)w, (int)h, null);
                }
                case "text" -> text(value, x, y, w, h, number(args[7]), Context.toBoolean(args[8]), Context.toBoolean(args[9]), false);
            }
            return Undefined.instance;
        }

        private double number(Object v) {
            double n = Context.toNumber(v);
            return Double.isFinite(n) ? Math.clamp(n, -32768, 32768) : 0;
        }

        private double text(String value, double x, double y, double w, double h, double scale, boolean bold, boolean centered, boolean measure) {
            String[] lines = value.split("[|\\n]", 3);
            double max = 0;
            double lineY = y;
            for (int i = 0; i < lines.length; i++) {
                double height = h * (lines.length == 2 ? (i == 0 ? .62 : .38) : 1.0 / lines.length);
                var face = font.deriveFont(bold ? Font.BOLD : Font.PLAIN, 96f);
                double width = face.getStringBounds(lines[i], g.getFontRenderContext()).getWidth() * height / 96;
                max = Math.max(max, width);
                if (!measure && width > 0 && height > 0 && scale > 0) {
                    var draw = (Graphics2D)g.create();
                    try {
                        draw.setFont(face);
                        var ink = face.createGlyphVector(draw.getFontRenderContext(), lines[i]).getVisualBounds();
                        // The entrance layout positions single Latin glyphs using a top-aligned
                        // 0.556-em ink box, not the font's padded line metrics.
                        boolean routeId = id.equals("crt_station_entrance") && lines.length == 1 && bold && value.matches("[A-Za-z0-9]+" );
                        double ratio = routeId ? .556 : .77;
                        double factor = Math.min(Math.min(scale, 1) * height * ratio / Math.max(1, ink.getHeight()), w / Math.max(1, ink.getWidth()));
                        double anchor = routeId ? .304 : .5;
                        draw.translate(x + (centered ? (w - ink.getWidth() * factor) / 2 : 0), lineY + height * anchor);
                        draw.scale(factor, factor);
                        draw.drawString(lines[i], (float)-ink.getX(), (float)-ink.getCenterY());
                    } finally { draw.dispose(); }
                }
                lineY += height;
            }
            return max;
        }
    }
}
