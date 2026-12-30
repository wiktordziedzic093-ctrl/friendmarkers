package pl.friendmarkers;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.List;

public class FriendsScreen extends Screen {
    private final Config cfg = Config.INSTANCE;
    private EditBox input;
    private String typed = "";
    private int friendPage, onlinePage;

    public FriendsScreen() {
        super(Component.literal("Znajomi"));
    }

    private int rows() {
        return Math.max(1, (height - 140) / 22);
    }

    @Override
    protected void init() {
        int cx = width / 2;

        input = new EditBox(font, cx - 155, 28, 220, 20, Component.literal("Nick"));
        input.setMaxLength(17);
        input.setHint(Component.literal("Wpisz nick..."));
        input.setValue(typed);
        input.setResponder(s -> typed = s);
        addRenderableWidget(input);
        button("Dodaj", cx + 70, 28, 85, () -> {
            cfg.add(typed.trim());
            typed = "";
        });

        List<String> online = minecraft.getConnection() == null ? List.of()
                : minecraft.getConnection().getOnlinePlayers().stream()
                .map((PlayerInfo i) -> i.getProfile().name())
                .filter(n -> !cfg.isFriend(n) && !n.equalsIgnoreCase(minecraft.getUser().getName()))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        onlinePage = column(online, onlinePage, cx - 155, "+ ", cfg::add, d -> onlinePage += d);
        friendPage = column(List.copyOf(cfg.friends), friendPage, cx + 5, "✖ ", cfg::remove, d -> friendPage += d);

        int y = height - 28;
        button("Znaczniki: " + onOff(cfg.markers), cx - 155, y, 100, () -> { cfg.markers = !cfg.markers; cfg.save(); });
        button("HP/zbroja: " + onOff(cfg.stats), cx - 50, y, 100, () -> { cfg.stats = !cfg.stats; cfg.save(); });
        button("Krawędź: " + onOff(cfg.edge), cx + 55, y, 100, () -> { cfg.edge = !cfg.edge; cfg.save(); });
    }

    private int column(List<String> names, int page, int x, String prefix,
                       java.util.function.Consumer<String> action, java.util.function.IntConsumer turn) {
        int rows = rows();
        int last = Math.max(0, (names.size() - 1) / rows);
        page = Math.max(0, Math.min(page, last));
        for (int i = 0; i < rows && page * rows + i < names.size(); i++) {
            String name = names.get(page * rows + i);
            button(prefix + name, x, 70 + i * 22, 150, () -> action.accept(name));
        }
        int y = height - 54;
        button("<", x, y, 30, () -> turn.accept(-1)).active = page > 0;
        button(">", x + 120, y, 30, () -> turn.accept(1)).active = page < last;
        return page;
    }

    private Button button(String label, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> {
            action.run();
            rebuildWidgets();
        }).bounds(x, y, w, 20).build());
    }

    private static String onOff(boolean b) {
        return b ? "TAK" : "NIE";
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 10, 0xFFFFFFFF);
        g.drawCenteredString(font, "Online na serwerze", width / 2 - 80, 56, 0xFFAAAAAA);
        g.drawCenteredString(font, "Twoi znajomi (" + cfg.friends.size() + ")", width / 2 + 80, 56, 0xFF55FFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
