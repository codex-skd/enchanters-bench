package com.skd.enchantersbench.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import org.lwjgl.glfw.GLFW;

/**
 * A simple book style screen which explains the mod. The content is split into sections, and each section is wrapped to
 * the width of the panel and paginated, so long translations never overflow the book.
 */
public class GuideBookScreen extends Screen {

    private static final int PANEL_WIDTH = 250;
    private static final int PANEL_HEIGHT = 190;
    private static final int CONTENT_WIDTH = 214;
    private static final int MAX_LINES = 12;
    private static final int LINE_HEIGHT = 9;

    private static final int BORDER_COLOR = 0xFF4A2F18;
    private static final int PAPER_COLOR = 0xFFF1E0BE;
    private static final int TEXT_COLOR = 0xFF2A1E12;

    /**
     * The content of the book. The first entry of each section is the title, the rest are paragraphs.
     */
    private static final String[][] SECTIONS = {
            { "gui.enchanters_bench.guide.intro.title", "gui.enchanters_bench.guide.intro.text" },
            { "gui.enchanters_bench.guide.table.title", "gui.enchanters_bench.guide.table.text" },
            { "gui.enchanters_bench.guide.cost.title", "gui.enchanters_bench.guide.cost.text" },
            { "gui.enchanters_bench.guide.special.title", "gui.enchanters_bench.guide.special.text" },
            { "gui.enchanters_bench.guide.storage.title", "gui.enchanters_bench.guide.storage.text" },
            { "gui.enchanters_bench.guide.upgrade.title", "gui.enchanters_bench.guide.upgrade.text" },
            { "gui.enchanters_bench.guide.books.title", "gui.enchanters_bench.guide.books.text" },
            { "gui.enchanters_bench.guide.recipes.title", "gui.enchanters_bench.guide.recipes.text", "gui.enchanters_bench.guide.recipes.text2" }
    };

    private final List<List<FormattedCharSequence>> pages = new ArrayList<>();

    private int page;
    private int leftPos;
    private int topPos;

    private Button previousButton;
    private Button nextButton;

    public GuideBookScreen() {

        super(Component.translatable("gui.enchanters_bench.guide.title"));
    }

    @Override
    protected void init() {

        super.init();

        this.leftPos = (this.width - PANEL_WIDTH) / 2;
        this.topPos = (this.height - PANEL_HEIGHT) / 2;

        this.rebuildPages();
        this.page = Math.max(0, Math.min(this.page, this.pages.size() - 1));

        this.previousButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.enchanters_bench.guide.button.prev"),
                button -> this.changePage(-1)).bounds(this.leftPos + 8, this.topPos + PANEL_HEIGHT - 30, 56, 20).build());

        this.nextButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.enchanters_bench.guide.button.next"),
                button -> this.changePage(1)).bounds(this.leftPos + PANEL_WIDTH - 64, this.topPos + PANEL_HEIGHT - 30, 56, 20).build());

        this.updateButtons();
    }

    /**
     * Wraps every section to the content width and splits the resulting lines into pages.
     */
    private void rebuildPages() {

        this.pages.clear();

        List<FormattedCharSequence> current = new ArrayList<>();
        boolean firstSection = true;

        for (String[] section : SECTIONS) {

            if (!firstSection && !current.isEmpty()) {

                if (current.size() >= MAX_LINES) {

                    this.pages.add(current);
                    current = new ArrayList<>();
                }

                else {

                    current.add(FormattedCharSequence.EMPTY);
                }
            }

            for (int index = 0; index < section.length; index++) {

                Component text = Component.translatable(section[index]);

                if (index == 0) {

                    text = text.copy().withStyle(ChatFormatting.DARK_RED);
                }

                for (FormattedCharSequence line : this.font.split(text, CONTENT_WIDTH)) {

                    if (current.size() >= MAX_LINES) {

                        this.pages.add(current);
                        current = new ArrayList<>();
                    }

                    current.add(line);
                }
            }

            firstSection = false;
        }

        if (!current.isEmpty() || this.pages.isEmpty()) {

            this.pages.add(current);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {

        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        graphics.fill(this.leftPos, this.topPos, this.leftPos + PANEL_WIDTH, this.topPos + PANEL_HEIGHT, BORDER_COLOR);
        graphics.fill(this.leftPos + 2, this.topPos + 2, this.leftPos + PANEL_WIDTH - 2, this.topPos + PANEL_HEIGHT - 2, PAPER_COLOR);
        graphics.fill(this.leftPos + 2, this.topPos + 19, this.leftPos + PANEL_WIDTH - 2, this.topPos + 20, BORDER_COLOR);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.text(this.font, this.title, (this.width - this.font.width(this.title)) / 2, this.topPos + 6, TEXT_COLOR, false);

        if (this.page < this.pages.size()) {

            final List<FormattedCharSequence> lines = this.pages.get(this.page);

            for (int index = 0; index < lines.size(); index++) {

                graphics.text(this.font, lines.get(index), this.leftPos + 18, this.topPos + 24 + index * LINE_HEIGHT, TEXT_COLOR, false);
            }
        }

        final Component counter = Component.translatable("gui.enchanters_bench.guide.page", this.page + 1, this.pages.size());
        graphics.text(this.font, counter, (this.width - this.font.width(counter)) / 2, this.topPos + PANEL_HEIGHT - 24, TEXT_COLOR, false);
    }

    private void changePage(int delta) {

        final int next = this.page + delta;

        if (next < 0 || next >= this.pages.size()) {

            return;
        }

        this.page = next;
        this.updateButtons();
    }

    private void updateButtons() {

        if (this.previousButton != null) {

            this.previousButton.active = this.page > 0;
        }

        if (this.nextButton != null) {

            this.nextButton.active = this.page < this.pages.size() - 1;
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {

        if (event.key() == GLFW.GLFW_KEY_LEFT) {

            this.changePage(-1);
            return true;
        }

        if (event.key() == GLFW.GLFW_KEY_RIGHT) {

            this.changePage(1);
            return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {

        if (scrollY > 0) {

            this.changePage(-1);
            return true;
        }

        if (scrollY < 0) {

            this.changePage(1);
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}
