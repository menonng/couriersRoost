package com.courierpost.ui;

import com.courierpost.CourierPost;
import com.courierpost.chat.Localization;
import com.courierpost.config.CourierConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class ConfigDialog {
    private static final int ROWS = 3;
    private static final int SIZE = ROWS * 9;
    private static final int[] ENTRY_SLOTS = {1, 2, 3, 4, 5, 6, 7, 10, 11, 12, 13, 14, 15, 16};
    private static final int CLOSE_SLOT = 22;
    private static final int VALUE_SLOT = 13;
    private static final int BACK_SLOT = 18;
    private static final int CONFIRM_SLOT = 26;
    private static final int[] STEP_SLOTS = {10, 11, 15, 16};
    private static final int[] STEP_FACTORS = {-10, -1, 1, 10};

    private enum Kind {
        BOOL,
        INT,
        DECIMAL
    }

    private record Entry(String key, Kind kind, float min, float max, float step) {
    }

    private static final List<Entry> ENTRIES = List.of(
            new Entry("base_dimension_delay", Kind.INT, 0.0F, 120.0F, 1.0F),
            new Entry("bird_speed", Kind.DECIMAL, 0.5F, 200.0F, 0.5F),
            new Entry("nether_speed", Kind.DECIMAL, 0.5F, 200.0F, 0.5F),
            new Entry("speed_variation", Kind.DECIMAL, 0.0F, 0.95F, 0.05F),
            new Entry("rain_multiplier", Kind.DECIMAL, 0.05F, 2.0F, 0.05F),
            new Entry("thunder_multiplier", Kind.DECIMAL, 0.05F, 2.0F, 0.05F),
            new Entry("bird_death_chance", Kind.DECIMAL, 0.0F, 1.0F, 0.001F),
            new Entry("lost_chance", Kind.DECIMAL, 0.0F, 1.0F, 0.001F),
            new Entry("use_coordinate_conversion", Kind.BOOL, 0.0F, 0.0F, 0.0F),
            new Entry("deliver_offline_messages", Kind.BOOL, 0.0F, 0.0F, 0.0F),
            new Entry("save_birds", Kind.BOOL, 0.0F, 0.0F, 0.0F),
            new Entry("bird_max_lifetime", Kind.INT, 60.0F, 9600.0F, 60.0F),
            new Entry("show_bird", Kind.BOOL, 0.0F, 0.0F, 0.0F),
            new Entry("global_chat_cooldown", Kind.INT, 0.0F, 120.0F, 1.0F)
    );

    private ConfigDialog() {
    }

    public static boolean isEditable(String key) {
        return find(key) != null;
    }

    public static void open(ServerPlayer player) {
        CourierConfig config = CourierPost.config();
        Screen screen = new Screen();
        for (int i = 0; i < ENTRIES.size() && i < ENTRY_SLOTS.length; i++) {
            Entry entry = ENTRIES.get(i);
            String value = config.get(entry.key());
            MutableComponent name = label(player, entry.key()).append(Component.literal(": ")).append(valueText(player, entry, value));
            Item icon = entry.kind() == Kind.BOOL
                    ? ("true".equals(value) ? Items.DYE.lime() : Items.DYE.gray())
                    : (entry.kind() == Kind.INT ? Items.CLOCK : Items.PAPER);
            screen.set(ENTRY_SLOTS[i], item(icon, name, List.of(tooltip(player, entry))), p -> {
                if (entry.kind() == Kind.BOOL) {
                    if (toggle(entry.key())) {
                        CourierPost.saveConfig();
                    }
                    open(p);
                } else {
                    edit(p, entry.key());
                }
            });
        }
        screen.set(CLOSE_SLOT, item(Items.BARRIER, Localization.text(player, "courierpost.ui.close"), List.of()), ServerPlayer::closeContainer);
        screen.open(player, Localization.text(player, "courierpost.ui.title"));
    }

    public static void edit(ServerPlayer player, String key) {
        Entry entry = find(key);
        if (entry == null || entry.kind() == Kind.BOOL) {
            open(player);
            return;
        }
        showEdit(player, entry, current(entry));
    }

    private static void showEdit(ServerPlayer player, Entry entry, float value) {
        Screen screen = new Screen();
        String shown = normalize(entry.key(), Float.toString(value));
        screen.set(VALUE_SLOT, item(entry.kind() == Kind.INT ? Items.CLOCK : Items.PAPER,
                label(player, entry.key()).append(Component.literal(": ")).append(Component.literal(shown).withStyle(ChatFormatting.AQUA)),
                List.of(Localization.text(player, "courierpost.ui.edit_body", range(entry)).withStyle(ChatFormatting.GRAY))), null);
        for (int i = 0; i < STEP_SLOTS.length; i++) {
            float delta = entry.step() * STEP_FACTORS[i];
            float next = Math.max(entry.min(), Math.min(entry.max(), value + delta));
            String sign = delta > 0 ? "+" : "-";
            Item pane = delta > 0 ? Items.DYE.green() : Items.DYE.red();
            String amount = normalize(entry.key(), Float.toString(Math.abs(delta)));
            screen.set(STEP_SLOTS[i], item(pane, Math.abs(STEP_FACTORS[i]), Component.literal(sign + amount).withStyle(delta > 0 ? ChatFormatting.GREEN : ChatFormatting.RED), List.of()),
                    p -> showEdit(p, entry, next));
        }
        screen.set(BACK_SLOT, item(Items.ARROW, Localization.text(player, "courierpost.ui.cancel"), List.of()), ConfigDialog::open);
        screen.set(CONFIRM_SLOT, item(Items.EMERALD, Localization.text(player, "courierpost.ui.confirm").withStyle(ChatFormatting.GREEN), List.of()), p -> {
            if (CourierPost.config().set(entry.key(), shown)) {
                CourierPost.saveConfig();
            }
            open(p);
        });
        screen.open(player, label(player, entry.key()));
    }

    public static String normalize(String key, String raw) {
        Entry entry = find(key);
        if (entry == null) {
            return raw;
        }
        try {
            double parsed = Double.parseDouble(raw);
            if (entry.kind() == Kind.INT) {
                return Long.toString(Math.round(parsed));
            }
            return Double.toString(Math.round(parsed * 1000.0D) / 1000.0D);
        } catch (NumberFormatException exception) {
            return raw;
        }
    }

    public static boolean toggle(String key) {
        CourierConfig config = CourierPost.config();
        String value = config.get(key);
        if (!"true".equals(value) && !"false".equals(value)) {
            return false;
        }
        return config.set(key, "true".equals(value) ? "false" : "true");
    }

    private static ItemStack item(Item item, Component name, List<Component> lore) {
        return item(item, 1, name, lore);
    }

    private static ItemStack item(Item item, int count, Component name, List<Component> lore) {
        ItemStack stack = new ItemStack(item, count);
        stack.set(DataComponents.CUSTOM_NAME, plain(name));
        if (!lore.isEmpty()) {
            stack.set(DataComponents.LORE, new ItemLore(lore.stream().map(ConfigDialog::plain).toList()));
        }
        return stack;
    }

    private static Component plain(Component component) {
        return component.copy().withStyle(Style.EMPTY.withItalic(false).applyTo(component.getStyle()));
    }

    private static ItemStack filler() {
        ItemStack stack = new ItemStack(Items.STAINED_GLASS_PANE.black());
        stack.set(DataComponents.TOOLTIP_DISPLAY, new TooltipDisplay(true, true, new LinkedHashSet<>()));
        return stack;
    }

    private static MutableComponent label(ServerPlayer player, String key) {
        return Localization.text(player, "courierpost.config." + key);
    }

    private static Component valueText(ServerPlayer player, Entry entry, String value) {
        if (entry.kind() == Kind.BOOL) {
            boolean enabled = "true".equals(value);
            return Localization.text(player, enabled ? "courierpost.ui.on" : "courierpost.ui.off")
                    .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED);
        }
        return Component.literal(value).withStyle(ChatFormatting.AQUA);
    }

    private static Component tooltip(ServerPlayer player, Entry entry) {
        if (entry.kind() == Kind.BOOL) {
            return Localization.text(player, "courierpost.ui.tooltip_toggle").withStyle(ChatFormatting.GRAY);
        }
        return Localization.text(player, "courierpost.ui.tooltip_range", range(entry)).withStyle(ChatFormatting.GRAY);
    }

    private static String range(Entry entry) {
        if (entry.kind() == Kind.INT) {
            return Math.round(entry.min()) + " ~ " + Math.round(entry.max());
        }
        return entry.min() + " ~ " + entry.max();
    }

    private static float current(Entry entry) {
        try {
            float value = Float.parseFloat(CourierPost.config().get(entry.key()));
            return Math.max(entry.min(), Math.min(entry.max(), value));
        } catch (NumberFormatException exception) {
            return entry.min();
        }
    }

    private static Entry find(String key) {
        for (Entry entry : ENTRIES) {
            if (entry.key().equals(key)) {
                return entry;
            }
        }
        return null;
    }

    private static final class Screen {
        private final SimpleContainer container = new SimpleContainer(SIZE);
        private final Map<Integer, Consumer<ServerPlayer>> actions = new HashMap<>();

        Screen() {
            for (int i = 0; i < SIZE; i++) {
                container.setItem(i, filler());
            }
        }

        void set(int slot, ItemStack stack, Consumer<ServerPlayer> action) {
            container.setItem(slot, stack);
            if (action != null) {
                actions.put(slot, action);
            }
        }

        void open(ServerPlayer player, Component title) {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new Menu(id, inventory, container, actions), title));
        }
    }

    private static final class Menu extends ChestMenu {
        private final Map<Integer, Consumer<ServerPlayer>> actions;

        Menu(int id, Inventory inventory, SimpleContainer container, Map<Integer, Consumer<ServerPlayer>> actions) {
            super(MenuType.GENERIC_9x3, id, inventory, container, ROWS);
            this.actions = actions;
        }

        @Override
        public void clicked(int slot, int button, ContainerInput input, Player player) {
            sendAllDataToRemote();
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return;
            }
            if (input != ContainerInput.PICKUP && input != ContainerInput.QUICK_MOVE) {
                return;
            }
            Consumer<ServerPlayer> action = actions.get(slot);
            if (action != null) {
                serverPlayer.level().getServer().execute(() -> action.accept(serverPlayer));
            }
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
            return false;
        }

        @Override
        public boolean canDragTo(Slot slot) {
            return false;
        }
    }
}
