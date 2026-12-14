package com.skd.enchantersbench.client.gui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.skd.enchantersbench.EnchantersBench;
import com.skd.enchantersbench.EnchantmentLogic;
import com.skd.enchantersbench.ModObjects;
import com.skd.enchantersbench.api.event.InfoBoxEvent;
import com.skd.enchantersbench.inventory.AdvancedTableMenu;
import com.skd.enchantersbench.network.EnchantMessage;
import com.skd.enchantersbench.network.SliderUpdateMessage;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.network.PacketDistributor;

import com.skd.enchantersbench.network.ModNetwork;

/**
 * The screen of the advanced enchanting table. It shows a list of every valid enchantment, where each entry has a
 * slider to pick the level, plus an enchant button.
 */
public class AdvancedTableScreen extends AbstractContainerScreen<AdvancedTableMenu> {

    static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EnchantersBench.MODID, "textures/gui/enchant.png");

    static final int LABEL_WIDTH = 143;
    static final int LABEL_HEIGHT = 18;
    static final int VISIBLE_LABELS = 4;

    private final List<EnchantmentLabel> labels = new ArrayList<>();
    private final List<EnchantmentLabel> visibleLabels = new ArrayList<>();

    private EnchantmentLabel selected;

    private int listOffset;
    private boolean isSliding;

    private final EnchantButton enchantButton;
    private final InfoButton infoButton;
    private final ScrollButton scrollbar;

    private final String[] tips = { "description", "books", "treasure", "curse", "storage", "inventory", "armor" };

    public AdvancedTableScreen(AdvancedTableMenu menu, Inventory inventory, Component title) {

        super(menu, inventory, title, 235, 182);

        this.titleLabelX = 32;
        this.titleLabelY = 5;
        this.inventoryLabelX = 43;
        // The inventory label is hidden: it overlapped the slots and was unreadable at small GUI scales.
        this.inventoryLabelY = -1000;

        this.enchantButton = new EnchantButton();
        this.infoButton = new InfoButton();
        this.scrollbar = new ScrollButton(0);
    }

    /**
     * Gets the menu of the screen, for the widgets which need access to the logic.
     */
    public AdvancedTableMenu getTableMenu() {

        return this.menu;
    }

    @Override
    protected void init() {

        super.init();

        this.isSliding = false;

        this.enchantButton.setPosition(this.leftPos + 35, this.topPos + 38);
        this.scrollbar.setPosition(this.leftPos + 206, this.topPos + 16);

        this.infoButton.setPosition(this.leftPos + 36, this.topPos + 62);

        this.addRenderableWidget(this.enchantButton);
        this.addRenderableWidget(this.infoButton);
        this.addRenderableWidget(this.scrollbar);

        this.populateLabels();
        this.updateVisibleLabels();
    }

    @Override
    protected void containerTick() {

        super.containerTick();

        this.populateLabels();
        this.updateVisibleLabels();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {

        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

        for (EnchantmentLabel label : this.visibleLabels) {

            label.draw(graphics, this.font);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        this.enchantButton.renderTooltip(graphics, mouseX, mouseY);
    }

    /**
     * Rebuilds the list of enchantment labels. The list is sorted alphabetically to keep the order stable.
     */
    private void populateLabels() {

        final List<Holder<Enchantment>> valid = new ArrayList<>(this.menu.logic.getValidEnchantments());

        valid.sort(Comparator.comparing(AdvancedTableScreen::sortName));

        this.labels.clear();

        for (Holder<Enchantment> enchantment : valid) {

            final int level = this.menu.logic.getCurrentLevel(enchantment);
            final int x = this.leftPos + 61;
            final int y = this.topPos + 15 + this.labels.size() * (LABEL_HEIGHT + 1);

            this.labels.add(new EnchantmentLabel(this, enchantment, level, x, y));
        }

        this.lockLabels();
    }

    private static String sortName(Holder<Enchantment> enchantment) {

        final var key = EnchantmentLogic.enchantmentKey(enchantment);

        return key == null ? "" : key.toString();
    }

    /**
     * Updates which labels are visible, based on the current scroll position.
     */
    private void updateVisibleLabels() {

        this.visibleLabels.clear();

        this.listOffset = Math.max(0, Math.min(this.listOffset, Math.max(0, this.labels.size() - VISIBLE_LABELS)));

        for (int i = this.listOffset; i < Math.min(this.labels.size(), this.listOffset + VISIBLE_LABELS); i++) {

            final EnchantmentLabel label = this.labels.get(i);

            label.setyPos(this.topPos + 15 + this.visibleLabels.size() * (LABEL_HEIGHT + 1));
            this.visibleLabels.add(label);
        }

        this.lockLabels();
    }

    /**
     * Locks every label which can not be changed, either because it is already maxed out or because it is not
     * compatible with one of the enchantments already on the item.
     */
    private void lockLabels() {

        for (EnchantmentLabel label : this.labels) {

            label.setLocked(false);

            final Holder<Enchantment> holder = label.getHolder();

            for (var data : this.menu.logic.getCurrentEnchantments().entrySet()) {

                final boolean same = data.getKey().equals(holder);
                final boolean isIncompatible = !same && data.getValue() > 0 && !Enchantment.areCompatible(data.getKey(), holder);
                final boolean isOverLeveled = same && data.getValue() > label.getEnchantment().getMaxLevel();

                if (isOverLeveled || isIncompatible) {

                    label.setLocked(true);
                    break;
                }
            }
        }
    }

    private EnchantmentLabel getLabelUnderMouse(double mouseX, double mouseY) {

        for (EnchantmentLabel label : this.visibleLabels) {

            if (label.isMouseOver(mouseX, mouseY)) {

                return label;
            }
        }

        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {

        final double mouseX = event.x();
        final double mouseY = event.y();

        super.mouseClicked(event, doubleClick);

        this.selected = this.getLabelUnderMouse(mouseX, mouseY);

        if (this.selected != null && !this.selected.isLocked()) {

            this.selected.setDragging(true);
            this.selected.updateSlider((int) mouseX - this.selected.getxPos());
            this.lockLabels();
        }

        else {

            this.selected = null;
        }

        if (this.labels.size() > VISIBLE_LABELS && this.scrollbar.isActive() && this.scrollbar.isMouseOver(mouseX, mouseY)) {

            this.isSliding = true;
        }

        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {

        final boolean result = super.mouseReleased(event);

        if (this.selected != null) {

            this.selected.setDragging(false);
            this.selected = null;
            this.lockLabels();
        }

        this.isSliding = false;

        return result;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {

        final double mouseX = event.x();
        final double mouseY = event.y();

        final boolean result = super.mouseDragged(event, dragX, dragY);

        if (this.isSliding && this.scrollbar.isActive()) {

            this.scrollbar.onSliderDragged(mouseY);
            this.updateVisibleLabels();
        }

        if (this.selected != null) {

            if (mouseX < this.selected.getxPos() || mouseX > this.selected.getxPos() + this.selected.getWidth()) {

                this.selected.setDragging(false);
                this.selected = null;

                return result;
            }

            this.selected.updateSlider((int) mouseX - this.selected.getxPos());
            this.lockLabels();
        }

        return result;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {

        if (this.labels.size() <= VISIBLE_LABELS) {

            return false;
        }

        final int previous = this.listOffset;

        if (scrollY > 0) {

            this.listOffset--;
        }

        else if (scrollY < 0) {

            this.listOffset++;
        }

        this.listOffset = Math.max(0, Math.min(this.listOffset, this.labels.size() - VISIBLE_LABELS));

        if (this.listOffset != previous) {

            this.scrollbar.updateSliderPosition(this.listOffset, this.labels.size() - VISIBLE_LABELS);
        }

        return true;
    }

    /**
     * Applies the enchantment to the item, telling the server to do the same.
     */
    public void enchantItem() {

        if (this.canAfford() && this.menu.logic.getCost() > 0) {

            ModNetwork.CHANNEL.send(new EnchantMessage(), PacketDistributor.SERVER.noArg());
            this.menu.logic.enchantItem();
        }
    }

    public boolean canAfford() {

        return this.menu.logic.getCost() <= EnchantmentLogic.getExperience(this.menu.logic.getPlayer()) || this.menu.logic.getPlayer().isCreative();
    }

    public EnchantmentLabel getSelected() {

        return this.selected;
    }

    public boolean isSliding() {

        return this.isSliding;
    }

    public int getListOffset() {

        return this.listOffset;
    }

    public int getLabelCount() {

        return this.labels.size();
    }

    public ScrollButton getScrollbar() {

        return this.scrollbar;
    }

    /**
     * Sets the scroll offset of the label list. Used by the scrollbar while dragging.
     */
    public void setListOffset(int sliderY) {

        final int maxOffset = Math.max(0, this.labels.size() - VISIBLE_LABELS);

        if (maxOffset <= 0) {

            this.listOffset = 0;
        }

        else {

            this.listOffset = Math.round((float) (sliderY - 1) / 56F * maxOffset);
            this.listOffset = Math.max(0, Math.min(this.listOffset, maxOffset));
        }
    }

    /**
     * Sends a slider update message to the server.
     */
    public void sendSliderUpdate(Holder<Enchantment> enchantment, int level) {

        ModNetwork.CHANNEL.send(new SliderUpdateMessage(enchantment, level), PacketDistributor.SERVER.noArg());
    }

    /**
     * Renders the info box and the description of the label under the mouse.
     */
    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {

        final List<Component> info = new ArrayList<>();

        if (this.menu.logic.getInventory().getEnchantingStack().isEmpty()) {

            info.add(Component.translatable("gui." + EnchantersBench.MODID + ".info.noitem"));
        }

        else if (this.labels.isEmpty()) {

            info.add(Component.translatable("gui." + EnchantersBench.MODID + ".info.noench"));
        }

        else {

            final boolean isCreative = this.menu.logic.getPlayer().isCreative();
            final int playerXP = isCreative ? Integer.MAX_VALUE : EnchantmentLogic.getExperience(this.menu.logic.getPlayer());
            final int cost = this.menu.logic.getCost();

            if (isCreative) {

                info.add(Component.translatable(EnchantersBench.MODID + ".info.infinity"));
            }

            else {

                info.add(Component.translatable(EnchantersBench.MODID + ".info.playerxp", playerXP));
            }

            info.add(Component.translatable(EnchantersBench.MODID + ".info.costxp", cost));
            info.add(Component.translatable(EnchantersBench.MODID + ".info.power", String.format("%.2f", this.menu.logic.getEnchantmentPower())));

            if (cost > playerXP) {

                info.add(CommonComponents.EMPTY);
                info.add(Component.translatable("gui." + EnchantersBench.MODID + ".info.tooexpensive").withStyle(ChatFormatting.RED));
            }
        }

        info.add(CommonComponents.EMPTY);
        info.add(Component.translatable(EnchantersBench.MODID + ".info.tip.prefix").withStyle(ChatFormatting.YELLOW)
                .append(Component.translatable(EnchantersBench.MODID + ".info.tip." + this.tips[0], this.minecraft.options.keyShift.getTranslatedKeyMessage())));

        final InfoBoxEvent event = new InfoBoxEvent(this, info);
        InfoBoxEvent.BUS.post(event);

        final List<Component> infoText = event.getInfo();

        if (!infoText.isEmpty()) {

            // The info box is only shown while hovering the info button; lines are wrapped so long translations fit.
            if (this.infoButton.isHovered()) {

                final int wrapWidth = Math.max(120, Math.min(260, this.width / 2));
                final List<FormattedCharSequence> wrapped = new ArrayList<>();

                for (Component line : infoText) {

                    if (line.getString().isEmpty()) {

                        wrapped.add(FormattedCharSequence.EMPTY);
                        continue;
                    }

                    wrapped.addAll(this.font.split(line, wrapWidth));
                }

                graphics.setTooltipForNextFrame(this.font, wrapped, mouseX, mouseY);
            }
        }

        super.extractTooltip(graphics, mouseX, mouseY);

        if (this.minecraft.options.keyShift.isDown()) {

            final EnchantmentLabel label = this.getLabelUnderMouse(mouseX, mouseY);

            if (label != null) {

                graphics.setTooltipForNextFrame(this.font, List.of(label.getDescription()), java.util.Optional.empty(), mouseX, mouseY);
            }
        }
    }

    /**
     * A button which renders an item stack.
     */
    public static class ItemStackButton extends AbstractWidget {

        protected ItemStack stack = ItemStack.EMPTY;

        public ItemStackButton(int x, int y, int width, int height, Component message) {

            super(x, y, width, height, message);
        }

        public void setStack(ItemStack stack) {

            this.stack = stack;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {

            if (!this.stack.isEmpty()) {

                graphics.item(this.stack, this.getX() + 1, this.getY() + 1);
            }

            if (this.isHovered()) {

                graphics.fill(this.getX(), this.getY(), this.getX() + 16, this.getY() + 16, -2130706433);
            }
        }

        @Override
        protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {

            output.add(net.minecraft.client.gui.narration.NarratedElementType.TITLE, this.getMessage());
        }
    }

    /**
     * A small "i" button. It does nothing when clicked; hovering it shows the info box of the table.
     */
    public static class InfoButton extends AbstractWidget {

        public InfoButton() {

            super(0, 0, 16, 16, Component.translatable("gui." + EnchantersBench.MODID + ".info.button"));
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {

            final int x = this.getX();
            final int y = this.getY();

            graphics.fill(x, y, x + 16, y + 16, 0xFF373737);
            graphics.fill(x + 1, y + 1, x + 16, y + 16, 0xFFFFFFFF);
            graphics.fill(x + 1, y + 1, x + 15, y + 15, this.isHovered() ? 0xFFA9C7F5 : 0xFF8B8B8B);

            final Component symbol = Component.literal("i").withStyle(ChatFormatting.BOLD, ChatFormatting.DARK_BLUE);
            graphics.text(Minecraft.getInstance().font, symbol, x + 8 - Minecraft.getInstance().font.width(symbol) / 2, y + 4, 0xFFFFFFFF, false);
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {

        }

        @Override
        protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {

            output.add(net.minecraft.client.gui.narration.NarratedElementType.TITLE, this.getMessage());
        }
    }

    /**
     * The button which applies the selected enchantments.
     */
    public class EnchantButton extends ItemStackButton {

        public EnchantButton() {

            super(0, 0, 18, 18, Component.empty());

            this.setStack(this.getDisplayStack());
        }

        private ItemStack getDisplayStack() {

            return EnchantmentLogic.isWikedNight(AdvancedTableScreen.this.menu.logic.getWorld())
                    ? new ItemStack(Items.BONE)
                    : new ItemStack(Items.ENCHANTED_BOOK);
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {

            AdvancedTableScreen.this.enchantItem();
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {

            this.setStack(this.getDisplayStack());

            super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
        }

        public void renderTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {

            if (!this.isHovered()) {

                return;
            }

            final List<Component> text = new ArrayList<>();

            if (!AdvancedTableScreen.this.canAfford()) {

                text.add(Component.translatable("gui." + EnchantersBench.MODID + ".tooltip.tooexpensive"));
            }

            else if (AdvancedTableScreen.this.menu.logic.getCost() == 0) {

                text.add(Component.translatable("gui." + EnchantersBench.MODID + ".tooltip.nochange"));
            }

            else {

                text.add(Component.translatable("gui." + EnchantersBench.MODID + ".tooltip.enchant"));
            }

            graphics.setTooltipForNextFrame(AdvancedTableScreen.this.font, text, java.util.Optional.empty(), mouseX, mouseY);
        }
    }

    /**
     * The scrollbar of the enchantment list.
     */
    public class ScrollButton extends AbstractWidget {

        public int sliderY = 1;

        public ScrollButton(int unused) {

            super(0, 0, 12, 15, Component.empty());
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {

            if (!this.visible) {

                return;
            }

            if (AdvancedTableScreen.this.getLabelCount() <= VISIBLE_LABELS) {

                return;
            }

            final int centered = AdvancedTableScreen.this.isSliding() ? this.width : 0;

            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.getX(), this.getY() + this.sliderY, (float) centered, 182.0F, this.width, this.height, 256, 256);
        }

        /**
         * Positions the slider based on the scroll position. Used when the list is scrolled with the mouse wheel.
         */
        public void updateSliderPosition(int offset, int maxOffset) {

            final int range = this.height - 7;

            this.sliderY = maxOffset <= 0 ? 1 : 1 + (int) ((float) offset / (float) maxOffset * range);
        }

        /**
         * Handles the dragging of the slider.
         */
        public void onSliderDragged(double mouseY) {

            this.sliderY = (int) (mouseY - this.getY() - 7);
            this.sliderY = Math.max(1, this.sliderY);
            this.sliderY = Math.min(56, this.sliderY);

            AdvancedTableScreen.this.setListOffset(this.sliderY);
        }

        @Override
        protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {

            output.add(net.minecraft.client.gui.narration.NarratedElementType.TITLE, this.getMessage());
        }
    }
}
