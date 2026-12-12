package org.commonmods.sounddimmer;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;

public final class DimmerScreen extends MixerBackground {
    private enum Tab {
        RECENT("recent"), SOUNDS("sounds"), MODS("mods");

        final Component label;

        Tab(String key) {
            label = text(key);
        }
    }

    private static final int GAP = 4;
    private static final int ROW = 24;
    private final Screen parent;
    private final List<String> recent = Dimmer.RECENT.snapshot();
    private final List<MixerRow> rows = new ArrayList<>();
    private final Map<String, Integer> beforeMute = new HashMap<>();
    private final Map<Tab, Button> tabs = new EnumMap<>(Tab.class);
    private final Map<String, SoundEntry> sounds = new TreeMap<>();
    private final Map<String, SoundEntry> mods = new TreeMap<>();
    private List<SoundEntry> results = List.of();
    private Tab selected = recent.isEmpty() ? Tab.SOUNDS : Tab.RECENT;
    private boolean temporary = Dimmer.sessionOnly;
    private int page;
    private int previewTicks;
    private String query = "";
    private StringWidget status;
    private StringWidget pageLabel;
    private StringWidget empty;
    private Button next;
    private Button previous;

    private DimmerScreen(Screen parent) {
        super(text("title"));
        this.parent = parent;
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("sound_dimmer." + key, args);
    }

    public static Button opener(Screen parent, int x, int y) {
        return Button.builder(text("title"), button -> Navigation.open(new DimmerScreen(parent)))
                .bounds(x, y, 150, 20).build();
    }

    private void indexSounds() {
        sounds.clear();
        mods.clear();
        var manager = minecraft.getSoundManager();
        for (var id : manager.getAvailableSounds()) {
            var event = manager.getSoundEvent(id);
            var subtitle = event == null ? null : event.getSubtitle();
            String label = subtitle == null ? SoundEntry.displayPath(id.getPath()) : subtitle.getString();
            sounds.put(id.toString(), new SoundEntry(id.toString(), label));
            mods.putIfAbsent(id.getNamespace(), new SoundEntry(id.getNamespace(), id.getNamespace()));
        }
    }

    @Override
    protected void init() {
        indexSounds();
        rows.clear();
        tabs.clear();
        int w = Math.min(width - 12, 450);
        int x = (width - w) / 2;
        int scopeWidth = Math.min(w / 2, Math.max(font.width(text("session")), font.width(text("saved"))) + 24);
        status = label(title, x, 7, w);
        if (Dimmer.sessionOnly) center(status, text("read_error"), x, w);
        EditBox search = addRenderableWidget(new EditBox(font, x + 1, 24, w - scopeWidth - 6, 18, text("search")));
        search.setHint(text("search"));
        search.setMaxLength(128);
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            page = 0;
            refresh();
        });

        Button scope = button(x + w - scopeWidth, 23, scopeWidth, scopeLabel(), b -> {
            temporary = !temporary;
            b.setMessage(scopeLabel());
            refresh();
        });
        scope.active = !Dimmer.sessionOnly;
        scope.setTooltip(Tooltip.create(text("scope_hint")));

        int tabWidth = (w - 2 * GAP) / 3;
        for (Tab tab : Tab.values()) {
            int offset = (tabWidth + GAP) * tab.ordinal();
            tabs.put(tab, button(x + offset, 47, tab == Tab.MODS ? w - offset : tabWidth, tab.label, b -> {
                selected = tab;
                page = 0;
                refresh();
            }));
        }

        int count = Math.max(1, (height - 101) / ROW);
        empty = label(text("empty"), x, 76, w);
        for (int i = 0; i < count; i++) rows.add(new MixerRow(x, 72 + ROW * i, w));

        int bottom = height - 26;
        int doneWidth = Math.min(w / 3, 120);
        previous = button(x, bottom, 30, Component.literal("<"), b -> {
            page--;
            refreshPage();
        });
        previous.setTooltip(Tooltip.create(text("previous")));
        int end = x + w - doneWidth - GAP;
        next = button(end - 30, bottom, 30, Component.literal(">"), b -> {
            page++;
            refreshPage();
        });
        next.setTooltip(Tooltip.create(text("next")));
        pageLabel = label(Component.empty(), x + 30, bottom + 5, end - x - 60);
        button(x + w - doneWidth, bottom, doneWidth, CommonComponents.GUI_DONE, b -> onClose());
        refresh();
    }

    private Component scopeLabel() {
        return text(temporary ? "session" : "saved");
    }

    private Button button(int x, int y, int w, Component label, Button.OnPress action) {
        return addRenderableWidget(Button.builder(label, action).bounds(x, y, w, 20).build());
    }

    private StringWidget label(Component message, int x, int y, int w) {
        StringWidget label = addRenderableWidget(new StringWidget(x, y, w, 10, message, font));
        center(label, message, x, w);
        return label;
    }

    // Newer StringWidget versions draw at the left edge of the widget.
    private void center(StringWidget label, Component message, int left, int span) {
        int measured = Math.min(span, font.width(message));
        label.setMessage(message);
        label.setWidth(measured);
        label.setX(left + (span - measured) / 2);
    }

    private void refresh() {
        tabs.forEach((tab, button) -> button.active = tab != selected);
        var source = switch (selected) {
            case RECENT -> {
                Map<String, SoundEntry> entries = new LinkedHashMap<>();
                for (String id : recent) entries.put(id, sounds.getOrDefault(id, new SoundEntry(id, id)));
                yield entries.values();
            }
            case SOUNDS -> sounds.values();
            case MODS -> mods.values();
        };
        results = source.stream().filter(entry -> entry.matches(query)).toList();
        refreshPage();
    }

    private void refreshPage() {
        int pages = Math.max(1, (results.size() + rows.size() - 1) / rows.size());
        page = Math.max(0, Math.min(page, pages - 1));
        previous.active = page > 0;
        next.active = page + 1 < pages;
        int left = previous.getX() + previous.getWidth();
        center(pageLabel, Component.literal((page + 1) + " / " + pages), left, next.getX() - left);
        Visibility.set(empty, results.isEmpty());
        for (int i = 0; i < rows.size(); i++) {
            int index = page * rows.size() + i;
            rows.get(i).bind(index < results.size() ? results.get(index) : null);
        }
    }

    private void preview(String key) {
        stopPreview();
        var manager = minecraft.getSoundManager();
        for (var id : manager.getAvailableSounds()) {
            if (id.toString().equals(key)) {
                Dimmer.preview = Preview.create(SoundEvent.createVariableRangeEvent(id));
                manager.play(Dimmer.preview);
                previewTicks = 40;
                return;
            }
        }
    }

    private void stopPreview() {
        if (Dimmer.preview != null) {
            minecraft.getSoundManager().stop(Dimmer.preview);
            Dimmer.preview = null;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (previewTicks > 0 && --previewTicks == 0) stopPreview();
    }

    @Override
    public void removed() {
        stopPreview();
        super.removed();
    }

    @Override
    public void onClose() {
        if (Dimmer.save()) Navigation.open(parent);
        else {
            center(status, text("write_error"), 6, width - 12);
            Dimmer.sessionOnly = true;
        }
    }

    private final class MixerRow {
        private final Button name;
        private final VolumeSlider slider;
        private final Button mute;
        private final Button reset;
        private SoundEntry sound;

        MixerRow(int x, int y, int w) {
            int sliderWidth = Math.min(96, w / 4);
            int muteWidth = Math.min(86, Math.max(font.width(text("mute")), font.width(text("unmute"))) + 12);
            int resetWidth = Math.min(78, font.width(text("reset")) + 12);
            int nameWidth = w - sliderWidth - muteWidth - resetWidth - 3 * GAP;
            name = button(x, y, nameWidth, Component.empty(), b -> preview(sound.id()));
            slider = addRenderableWidget(new VolumeSlider(x + nameWidth + GAP, y, sliderWidth));
            mute = button(x + w - muteWidth - resetWidth - GAP, y, muteWidth, Component.empty(), b -> {
                int current = Dimmer.RULES.percent(sound.id());
                if (current != 0) beforeMute.put(sound.id(), current);
                Dimmer.RULES.set(sound.id(), current == 0 ? beforeMute.getOrDefault(sound.id(), 100) : 0, temporary);
                bind(sound);
            });
            reset = button(x + w - resetWidth, y, resetWidth, text("reset"), b -> {
                Dimmer.RULES.reset(sound.id(), temporary);
                bind(sound);
            });
        }

        void bind(SoundEntry entry) {
            sound = entry;
            Visibility.set(name, entry != null);
            Visibility.set(slider, entry != null);
            Visibility.set(mute, entry != null);
            Visibility.set(reset, entry != null);
            if (entry == null) return;
            name.active = selected != Tab.MODS && sounds.containsKey(entry.id());
            name.setMessage(Component.literal(entry.name()));
            Component tip = name.active ? text("preview", entry.id()) : Component.literal(entry.id());
            name.setTooltip(Tooltip.create(tip));
            slider.sync();
            updateActions();
        }

        private void updateActions() {
            int percent = Dimmer.RULES.percent(sound.id());
            mute.setMessage(text(percent == 0 ? "unmute" : "mute"));
            reset.active = Dimmer.RULES.temporary(sound.id()) || (!temporary && percent != 100);
            slider.setTooltip(Tooltip.create(text(Dimmer.RULES.temporary(sound.id()) ? "session" : "saved")));
        }

        private final class VolumeSlider extends AbstractSliderButton {
            VolumeSlider(int x, int y, int width) {
                super(x, y, width, 20, Component.empty(), 1.0);
            }

            void sync() {
                value = Dimmer.RULES.percent(sound.id()) / 100.0;
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.literal(Math.round(100 * value) + "%"));
            }

            @Override
            protected void applyValue() {
                Dimmer.RULES.set(sound.id(), (int) Math.round(100 * value), temporary);
                updateActions();
            }
        }
    }
}
