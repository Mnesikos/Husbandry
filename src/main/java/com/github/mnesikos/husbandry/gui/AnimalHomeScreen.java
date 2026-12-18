package com.github.mnesikos.husbandry.gui;


import com.github.mnesikos.husbandry.network.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

import static com.github.mnesikos.husbandry.Husbandry.loc;
import static com.github.mnesikos.husbandry.blockentities.AnimalHomeBlockEntity.MAX_ASSIGNED_ANIMALS;
import static com.github.mnesikos.husbandry.gui.GuiComponents.husbandryCard;


@OnlyIn(Dist.CLIENT)
public class AnimalHomeScreen extends AbstractContainerScreen<AnimalHomeMenu> {

    private static final ResourceLocation GUI_LOCATION = loc("textures/gui/animal_home.png");
    private static final int TEXTURE_WIDTH = 256;
    private static final int TEXTURE_HEIGHT = 256;
    private static final int NUMBER_OF_ANIMALS = 4;
    private static final int CARD_HEIGHT = 41;
    private static final int SCROLLER_HEIGHT = 27;
    private static final int SCROLL_BAR_HEIGHT = CARD_HEIGHT * NUMBER_OF_ANIMALS;
    private static final int SCROLL_BAR_TOP_POS_Y = 46;
    private static final int SCROLL_BAR_START_X = 166;

    int scrollOff;
    private boolean isDragging;
    private List<Entity> assignedAnimals = new ArrayList<>();
    private final int errorDisplayTicks = 0;
    private EditBox nameField;
    private boolean isNameEditing = false;
    private static final WidgetSprites MENU_SPRITES = new WidgetSprites(GUI_LOCATION, GUI_LOCATION);

    private final AnimalHomeScreen.UnassignAnimalButton[] unassignAnimalButtons = new AnimalHomeScreen.UnassignAnimalButton[NUMBER_OF_ANIMALS];
    private final AnimalHomeScreen.RecallAnimalButton[] recallAnimalButtons = new AnimalHomeScreen.RecallAnimalButton[NUMBER_OF_ANIMALS];

    public AnimalHomeScreen(AnimalHomeMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
        this.imageWidth = 176;
        this.imageHeight = 218;
    }

    private void recallAnimalClick(int index) {
        HusbandryPackets.sendToServer(new ServerBoundRecallAnimalPacket(this.menu.blockEntity.getBlockPos(), this.assignedAnimals.get(index).getUUID()));
        this.onClose();
    }

    private void unassignAnimalClick(int index) {
        HusbandryPackets.sendToServer(new ServerBoundUnassignAnimalPacket(this.menu.blockEntity.getBlockPos(), this.assignedAnimals.get(index).getUUID()));
        this.menu.removeFromClientMenu(index);
        assignedAnimals = this.menu.getAssignedAnimals();
    }

    @Override
    protected void init() {
        super.init();
        int leftPos = this.getGuiLeft();
        int topPos = this.getGuiTop();
        assignedAnimals = this.menu.getAssignedAnimals();

        ImageButton assignAnimalsButton = new ImageButton(leftPos + 10, topPos + 25, 17, 15, MENU_SPRITES, (button) -> {
            HusbandryPackets.sendToServer(new ServerBoundOpenAssignAnimalsMenuPacket(this.menu.blockEntity.getBlockPos()));
        }) {
            @Override
            public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
                guiGraphics.blit(GUI_LOCATION, this.getX(), this.getY(), 192, this.isHoveredOrFocused() ? 80 + 16 : 80, this.width, this.height, 256, 256);
                this.setTooltip(Tooltip.create(Component.translatable("gui.husbandry.animal_home.assign_animals")));
            }
        };
        this.addRenderableWidget(assignAnimalsButton);

        this.nameField = new EditBox(this.font, leftPos + 62, topPos + 24, 90, 16, Component.empty());
        this.nameField.setMaxLength(30);
        this.nameField.setEditable(false);
        this.nameField.setVisible(false);
        this.addRenderableWidget(this.nameField);

        ImageButton toggleEditButton = new ImageButton(leftPos + 153, topPos + 26, 15, 15, MENU_SPRITES, (button) -> {
            this.isNameEditing = !this.isNameEditing;
            this.nameField.setEditable(this.isNameEditing);
            this.nameField.setVisible(this.isNameEditing);

            if (!this.isNameEditing) {
                HusbandryPackets.sendToServer(new ServerBoundRenameAnimalHomePacket(this.menu.blockEntity.getBlockPos(), this.nameField.getValue()));
            } else {
                this.nameField.setValue(this.menu.getName());
                this.nameField.setFocused(true);
            }
        }) {
            @Override
            public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
                guiGraphics.blit(GUI_LOCATION, this.getX(), this.getY(), 176, this.isHoveredOrFocused() ? 80 + 16 : 80, this.width, this.height, 256, 256);
            }
        };
        toggleEditButton.setTooltip(Tooltip.create(Component.translatable("gui.husbandry.animal_home.edit_name")));
        this.addRenderableWidget(toggleEditButton);

        // Card buttons
        int offset = topPos + 44;
        for (int l = 0; l < NUMBER_OF_ANIMALS; ++l) {
            final int slotIndex = l;
            this.recallAnimalButtons[l] = this.addRenderableWidget(new AnimalHomeScreen.RecallAnimalButton(leftPos + 150, offset, l, 15, 15, MENU_SPRITES, (button) -> {
                int itemIndex = this.menu.getAssignedAnimals().size() > 4 ? this.scrollOff + slotIndex : slotIndex;
                if (itemIndex < this.menu.getAssignedAnimals().size()) {
                    this.recallAnimalClick(itemIndex);
                }
            }));

            this.unassignAnimalButtons[l] = this.addRenderableWidget(new AnimalHomeScreen.UnassignAnimalButton(leftPos + 150, offset + 20, l, 15, 15, MENU_SPRITES, (button) -> {
                int itemIndex = this.menu.getAssignedAnimals().size() > 4 ? this.scrollOff + slotIndex : slotIndex;
                if (itemIndex < this.menu.getAssignedAnimals().size()) {
                    this.unassignAnimalClick(itemIndex);
                }
            }));
            offset += CARD_HEIGHT;
        }
    }


    @Override
    public boolean keyPressed(int pKeyCode, int pScanCode, int pModifiers) {
        if (this.nameField.isFocused()) {
            if (pKeyCode == 256 || pKeyCode == 257) {
                this.isNameEditing = false;
                this.nameField.setEditable(false);
                this.nameField.setVisible(false);
                this.nameField.setFocused(false);
                this.menu.setName(this.nameField.getValue());
                return true;
            }

            this.nameField.keyPressed(pKeyCode, pScanCode, pModifiers);
            return true;
        }

        return super.keyPressed(pKeyCode, pScanCode, pModifiers);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int pMouseX, int pMouseY) {

    }

    @Override
    protected void renderBg(GuiGraphics gfx, float pPartialTick, int pMouseX, int pMouseY) {
        int left = this.getGuiLeft();
        int top = this.getGuiTop();
        gfx.blit(GUI_LOCATION, left, top, 0, 0.0F, 0.0F, this.imageWidth, this.imageHeight, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        gfx.drawString(this.font, Component.literal(this.assignedAnimals.size() + "/" + MAX_ASSIGNED_ANIMALS), left + 28, top + 30, 0x181425, false);
        if (!this.isNameEditing) {
            gfx.drawString(this.font, Component.literal(this.menu.getName()), left + 66, top + 30, 0x181425, false);
        }
        for (AnimalHomeScreen.RecallAnimalButton AnimalHomeScreen$recallAnimalButton : this.recallAnimalButtons) {
            if (AnimalHomeScreen$recallAnimalButton.isHoveredOrFocused()) {
                AnimalHomeScreen$recallAnimalButton.renderToolTip(gfx, pMouseX, pMouseY);
            }
            AnimalHomeScreen$recallAnimalButton.visible = AnimalHomeScreen$recallAnimalButton.index < this.assignedAnimals.size();
        }
        for (AnimalHomeScreen.UnassignAnimalButton AnimalHomeScreen$unassignAnimalButton : this.unassignAnimalButtons) {
            if (AnimalHomeScreen$unassignAnimalButton.isHoveredOrFocused()) {
                AnimalHomeScreen$unassignAnimalButton.renderToolTip(gfx, pMouseX, pMouseY);
            }
            AnimalHomeScreen$unassignAnimalButton.visible = AnimalHomeScreen$unassignAnimalButton.index < this.assignedAnimals.size();
        }

    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        this.renderTooltip(pGuiGraphics, pMouseX, pMouseY);
        int left = this.getGuiLeft();
        int top = this.getGuiTop();
        int k = top + 46;
        this.renderScroller(pGuiGraphics);
        int i1 = 0;
        if (!this.assignedAnimals.isEmpty()) {
            for (Entity entity : this.assignedAnimals) {
                if (!this.canScroll(this.assignedAnimals.size()) || i1 >= this.scrollOff && i1 < NUMBER_OF_ANIMALS + this.scrollOff) {
                    if (entity instanceof LivingEntity livingEntity) {
                        husbandryCard(GUI_LOCATION, pGuiGraphics, font, livingEntity, k, left + 8, TEXTURE_WIDTH, TEXTURE_HEIGHT);
                    }
                    k += CARD_HEIGHT;
                    ++i1;
                } else {
                    ++i1;
                }
            }
        } else {
            int topLine = top + 110;
            Component lineOne = Component.translatable("gui.husbandry.animal_home.none_assigned");
            pGuiGraphics.drawString(this.font, lineOne, (int) Math.floor(-((double) this.font.width(lineOne) / 2) + left + (this.imageWidth / 2.0f)), topLine, 0x756350, false);
            Component lineTwo = Component.translatable("gui.husbandry.animal_home.assign_there");
            pGuiGraphics.drawString(this.font, lineTwo, (int) Math.floor(-((double) this.font.width(lineTwo) / 2) + left + (this.imageWidth / 2.0f)), topLine + 14, 0x756350, false);
        }

    }

    /*
     *  SCROLL LOGIC QUARANTINE ZONE
     */
    public boolean mouseScrolled(double pMouseX, double pMouseY, double pScrollX, double pScrollY) {
        int i = this.assignedAnimals.size();
        if (this.canScroll(i)) {
            int j = i - NUMBER_OF_ANIMALS;
            this.scrollOff = Mth.clamp((int) ((double) this.scrollOff - pScrollY), 0, j);
        }

        return true;
    }

    public boolean mouseDragged(double pMouseX, double pMouseY, int pButton, double pDragX, double pDragY) {
        int i = this.assignedAnimals.size();
        if (this.isDragging) {
            int j = this.topPos + SCROLL_BAR_TOP_POS_Y;
            int k = j + SCROLL_BAR_HEIGHT;
            int l = i - NUMBER_OF_ANIMALS;
            float f = ((float) pMouseY - (float) j - 13.5F) / ((float) (k - j) - 27.0F);
            f = f * (float) l + 0.5F;
            this.scrollOff = Mth.clamp((int) f, 0, l);
            return true;
        } else {
            return super.mouseDragged(pMouseX, pMouseY, pButton, pDragX, pDragY);
        }
    }

    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        this.isDragging = false;
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        if (this.canScroll(this.assignedAnimals.size()) && pMouseX > (double) (i + SCROLL_BAR_START_X) && pMouseX < (double) (i + SCROLL_BAR_START_X + 6) && pMouseY > (double) (j + SCROLL_BAR_TOP_POS_Y) && pMouseY <= (double) (j + SCROLL_BAR_TOP_POS_Y + SCROLL_BAR_HEIGHT + 1)) {
            this.isDragging = true;
        }
        return super.mouseClicked(pMouseX, pMouseY, pButton);
    }

    private void renderScroller(GuiGraphics pGuiGraphics) {
        int pPosX = this.getGuiLeft();
        int pPosY = this.getGuiTop();
        int i = this.assignedAnimals.size() + 1 - NUMBER_OF_ANIMALS;
        if (i > 1) {
            int j = SCROLL_BAR_HEIGHT - (SCROLLER_HEIGHT + (i - 1) * SCROLL_BAR_HEIGHT / i);
            int k = j / i + SCROLL_BAR_HEIGHT / i;
            int l = SCROLL_BAR_HEIGHT - SCROLLER_HEIGHT;
            int i1 = Math.min(l, this.scrollOff * k);
            if (this.scrollOff == i - 1) {
                i1 = l;
            }
            pGuiGraphics.blit(GUI_LOCATION, pPosX + SCROLL_BAR_START_X, pPosY + SCROLL_BAR_TOP_POS_Y + i1, 0, 176.0F, 0.0F, 6, SCROLLER_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        } else if (!this.assignedAnimals.isEmpty()) {
            pGuiGraphics.blit(GUI_LOCATION, pPosX + SCROLL_BAR_START_X, pPosY + SCROLL_BAR_TOP_POS_Y, 0, 182.0F, 0.0F, 6, SCROLLER_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }

    }

    private boolean canScroll(int cards) {
        return cards > NUMBER_OF_ANIMALS;
    }
    /*
     *  END SCROLL LOGIC QUARANTINE ZONE
     */

    @OnlyIn(Dist.CLIENT)
    class RecallAnimalButton extends ImageButton {
        final int index;

        public RecallAnimalButton(int pX, int pY, int pIndex, int pWidth, int pHeight, WidgetSprites pWidgetSprites, Button.OnPress pOnPress) {
            super(pX, pY, pWidth, pHeight, pWidgetSprites, pOnPress);
            this.index = pIndex;
            this.visible = false;
        }

        public int getIndex() {
            return this.index;
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            int u = 208;
            int v = 112;

            if (!this.active) {
                v += 16;

            } else if (this.isHoveredOrFocused()) {
                v += 16;
            }

            guiGraphics.blit(GUI_LOCATION, this.getX(), this.getY(), u, v, this.width, this.height, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }

        public void renderToolTip(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY) {
            if (this.isHovered && AnimalHomeScreen.this.assignedAnimals.size() > this.index + AnimalHomeScreen.this.scrollOff) {
                // TODO: determine if needed
            }

        }
    }

    @OnlyIn(Dist.CLIENT)
    class UnassignAnimalButton extends ImageButton {
        final int index;

        public UnassignAnimalButton(int pX, int pY, int pIndex, int pWidth, int pHeight, WidgetSprites pWidgetSprites, Button.OnPress pOnPress) {
            super(pX, pY, pWidth, pHeight, pWidgetSprites, pOnPress);
            this.index = pIndex;
            this.visible = false;
        }

        public int getIndex() {
            return this.index;
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            int u = 192;
            int v = 112;

            if (!this.active) {
                v += 16;

            } else if (this.isHoveredOrFocused()) {
                v += 16;
            }

            guiGraphics.blit(GUI_LOCATION, this.getX(), this.getY(), u, v, this.width, this.height, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }

        public void renderToolTip(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY) {
            if (this.isHovered && AnimalHomeScreen.this.assignedAnimals.size() > this.index + AnimalHomeScreen.this.scrollOff) {
                // TODO: determine if needed
            }

        }
    }
}