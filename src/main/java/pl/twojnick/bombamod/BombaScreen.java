package pl.twojnick.bombamod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Random;

public class BombaScreen extends Screen {
    private static final String[] RANGES = {"192.0.2.", "198.51.100.", "203.0.113."};
    private static final String[] ISPS = {"FAKENET SP. Z O.O.", "PARODIA TELECOM S.A.", "NIEISTNIEJACY ISP"};

    private final String nick;
    private final String[] ips = new String[2];
    private final String[] isps = new String[2];
    private final int[] hits = new int[2];
    private final boolean[] online = {true, false};

    private long attackStart = -1;
    private boolean finished = false;
    private final Random shake = new Random();

    public BombaScreen(String nick) {
        super(Text.literal("Bomba"));
        this.nick = nick;
        Random r = new Random(nick.hashCode());
        for (int i = 0; i < 2; i++) {
            ips[i] = RANGES[r.nextInt(RANGES.length)] + (1 + r.nextInt(253));
            isps[i] = ISPS[r.nextInt(ISPS.length)];
            hits[i] = 5 + r.nextInt(30);
        }
    }

    @Override
    protected void init() {
        int panelX = width / 2 - 200;
        int panelY = height / 2 - 110;
        for (int i = 0; i < 2; i++) {
            addDrawableChild(ButtonWidget.builder(Text.literal("BOMBA"), b -> startAttack())
                .dimensions(panelX + 20 + i * 190 + 110, panelY + 95, 60, 20).build());
        }
    }

    private void startAttack() {
        if (attackStart != -1) return;
        attackStart = System.currentTimeMillis();
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) { }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long elapsed = attackStart == -1 ? 0 : System.currentTimeMillis() - attackStart;
        boolean running = attackStart != -1 && elapsed < 10_000;

        ctx.getMatrices().push();
        if (running) {
            ctx.getMatrices().translate(shake.nextInt(3) - 1, shake.nextInt(3) - 1, 0);
        }

        int x = width / 2 - 200, y = height / 2 - 110, w = 400, h = 220;
        ctx.fill(x, y, x + w, y + h, 0xE60A0D16);
        ctx.drawText(textRenderer, nick, x + 50, y + 14, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "Baza danych (PARODIA)", x + 50, y + 26, 0xFFCC3355, false);

        for (int i = 0; i < 2; i++) {
            int cx = x + 20 + i * 190, cy = y + 50;
            ctx.fill(cx, cy, cx + 180, cy + 120, 0xFF11141F);
            ctx.drawText(textRenderer, hits[i] + " wystąpień", cx + 8, cy + 8, 0xFF888888, false);
            ctx.drawText(textRenderer, online[i] ? "● ONLINE" : "● OFFLINE", cx + 115, cy + 8,
                online[i] ? 0xFF44DD66 : 0xFFDD4444, false);
            ctx.drawText(textRenderer, ips[i], cx + 8, cy + 24, 0xFFFFFFFF, true);
            ctx.drawText(textRenderer, isps[i], cx + 8, cy + 38, 0xFF777777, false);
        }

        if (attackStart != -1) {
            int bx = x + 20, by = y + 180;
            float p = Math.min(1f, elapsed / 10_000f);
            ctx.fill(bx, by, bx + 360, by + 8, 0xFF222222);
            ctx.fill(bx, by, bx + (int) (360 * p), by + 8, 0xFFCC2244);
            String status = running
                ? "Wysyłanie pakietów... " + (10 - elapsed / 1000) + "s"
                : "Zakończono";
            ctx.drawText(textRenderer, status, bx, by + 12, 0xFFFFFFFF, true);

            if (!running && !finished) {
                finished = true;
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.send(() -> {
                    mc.setScreen(null);
                    mc.inGameHud.getChatHud().addMessage(
                        Text.literal(nick + " left the game").formatted(Formatting.YELLOW));
                });
            }
        }

        ctx.drawText(textRenderer, "PARODIA / FAKE MOD - dane losowe", x + 8, y + h - 12, 0xFF555555, false);
        ctx.getMatrices().pop();

        super.render(ctx, mouseX, mouseY, delta);
    }
}
