package com.github.mnesikos.husbandry.gui;


import com.github.mnesikos.husbandry.network.HusbandryPackets;
import com.github.mnesikos.husbandry.network.ServerBoundAssignAnimalPacket;
import com.github.mnesikos.husbandry.network.ServerBoundOpenAnimalHomeMenuPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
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
public class AssignAnimalsScreen extends AbstractContainerScreen<AssignAnimalsMenu> {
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
    private List<Entity> nearbyAnimals = new ArrayList<>();
    private int assignedAnimals = 0;
    private static final WidgetSprites MENU_SPRITES = new WidgetSprites(GUI_LOCATION, GUI_LOCATION);

    private final AssignAnimalButton[] assignAnimalButtons = new AssignAnimalButton[NUMBER_OF_ANIMALS];

    public AssignAnimalsScreen(AssignAnimalsMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
        this.imageWidth = 176;
        this.imageHeight = 218;
    }

    private void assignAnimalClick(int index) {
        HusbandryPackets.sendToServer(new ServerBoundAssignAnimalPacket(this.menu.blockEntity.getBlockPos(), this.nearbyAnimals.get(index).getUUID()));
        this.menu.removeFromClientMenu(index);
        nearbyAnimals = this.menu.getNearbyAnimals();
        this.assignedAnimals++;
    }

    @Override
    protected void init() {
        super.init();
        int leftPos = this.getGuiLeft();
        int topPos = this.getGuiTop();
        nearbyAnimals = this.menu.getNearbyAnimals();
        assignedAnimals = this.menu.getAssignedAnimals();
        ImageButton backButton = new ImageButton(leftPos + 10, topPos + 25, 17, 15, MENU_SPRITES, (button) -> {
            HusbandryPackets.sendToServer(new ServerBoundOpenAnimalHomeMenuPacket(this.menu.blockEntity.getBlockPos()));
        }) {
            @Override
            public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
                guiGraphics.blit(GUI_LOCATION, this.getX(), this.getY(), 224, this.isHoveredOrFocused() ? 112 + 16 : 112, this.width, this.height, 256, 256);
                this.setTooltip(Tooltip.create(Component.translatable("gui.husbandry.assign_animals.back")));
            }
        };
        this.addRenderableWidget(backButton);
        // Card buttons
        int offset = topPos + 44;
        for (int l = 0; l < NUMBER_OF_ANIMALS; ++l) {
            final int slotIndex = l;
            this.assignAnimalButtons[l] = this.addRenderableWidget(new AssignAnimalButton(leftPos + 150, offset, l, 15, 15, MENU_SPRITES, (button) -> {
                int itemIndex = this.menu.getNearbyAnimals().size() > 4 ? this.scrollOff + slotIndex : slotIndex;
                if (itemIndex < this.menu.getNearbyAnimals().size() && this.assignedAnimals < MAX_ASSIGNED_ANIMALS) {
                    this.assignAnimalClick(itemIndex);
                }
            }));
            offset += CARD_HEIGHT;
        }
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int pMouseX, int pMouseY) {

    }

    @Override
    protected void renderBg(GuiGraphics gfx, float pPartialTick, int pMouseX, int pMouseY) {
        int left = this.getGuiLeft();
        int top = this.getGuiTop();
        gfx.blit(GUI_LOCATION, left, top, 0, 0.0F, 0.0F, this.imageWidth, this.imageHeight, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        gfx.drawString(this.font, Component.literal(this.assignedAnimals + "/" + MAX_ASSIGNED_ANIMALS), left + 28, top + 30, 0x181425, false);
        gfx.drawString(this.font, Component.literal(this.menu.getName()), left + 66, top + 30, 0x181425, false);

        for (AssignAnimalButton AssignAnimalsScreen$assignAnimalButton : this.assignAnimalButtons) {
            if (AssignAnimalsScreen$assignAnimalButton.isHoveredOrFocused()) {
                AssignAnimalsScreen$assignAnimalButton.renderToolTip(gfx, pMouseX, pMouseY);
            }
            AssignAnimalsScreen$assignAnimalButton.visible = AssignAnimalsScreen$assignAnimalButton.index < this.nearbyAnimals.size();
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
        if (!this.nearbyAnimals.isEmpty()) {
            for (Entity entity : this.nearbyAnimals) {
                if (!this.canScroll(this.nearbyAnimals.size()) || i1 >= this.scrollOff && i1 < NUMBER_OF_ANIMALS + this.scrollOff) {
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
            Component lineOne = Component.translatable("gui.husbandry.assign_animals.none_nearby");
            pGuiGraphics.drawString(this.font, lineOne, (int) Math.floor(-((double) this.font.width(lineOne) / 2) + left + (this.imageWidth / 2.0f)), topLine, 0x756350, false);
        }

    }

    /*
     *  SCROLL LOGIC QUARANTINE ZONE
     */
    @Override
    public boolean mouseScrolled(double pMouseX, double pMouseY, double pScrollX, double pScrollY) {
        int i = this.nearbyAnimals.size();
        if (this.canScroll(i)) {
            int j = i - NUMBER_OF_ANIMALS;
            this.scrollOff = Mth.clamp((int) ((double) this.scrollOff - pScrollY), 0, j);
        }

        return true;
    }

    public boolean mouseDragged(double pMouseX, double pMouseY, int pButton, double pDragX, double pDragY) {
        int i = this.nearbyAnimals.size();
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
        if (this.canScroll(this.nearbyAnimals.size()) && pMouseX > (double) (i + SCROLL_BAR_START_X) && pMouseX < (double) (i + SCROLL_BAR_START_X + 6) && pMouseY > (double) (j + SCROLL_BAR_TOP_POS_Y) && pMouseY <= (double) (j + SCROLL_BAR_TOP_POS_Y + SCROLL_BAR_HEIGHT + 1)) {
            this.isDragging = true;
        }
        return super.mouseClicked(pMouseX, pMouseY, pButton);
    }

    private void renderScroller(GuiGraphics pGuiGraphics) {
        int pPosX = this.getGuiLeft();
        int pPosY = this.getGuiTop();
        int i = this.nearbyAnimals.size() + 1 - NUMBER_OF_ANIMALS;
        if (i > 1) {
            int j = SCROLL_BAR_HEIGHT - (SCROLLER_HEIGHT + (i - 1) * SCROLL_BAR_HEIGHT / i);
            int k = j / i + SCROLL_BAR_HEIGHT / i;
            int l = SCROLL_BAR_HEIGHT - SCROLLER_HEIGHT;
            int i1 = Math.min(l, this.scrollOff * k);
            if (this.scrollOff == i - 1) {
                i1 = l;
            }
            pGuiGraphics.blit(GUI_LOCATION, pPosX + SCROLL_BAR_START_X, pPosY + SCROLL_BAR_TOP_POS_Y + i1, 0, 176.0F, 0.0F, 6, SCROLLER_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        } else if (!this.nearbyAnimals.isEmpty()) {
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
    class AssignAnimalButton extends ImageButton {
        final int index;

        public AssignAnimalButton(int pX, int pY, int pIndex, int pWidth, int pHeight, WidgetSprites pWidgetSprites, Button.OnPress pOnPress) {
            super(pX, pY, pWidth, pHeight, pWidgetSprites, pOnPress);
            this.index = pIndex;
            this.visible = false;
        }

        public int getIndex() {
            return this.index;
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            int u = 176;
            int v = 112;

            if (!this.active) {
                v += 16;

            } else if (this.isHoveredOrFocused()) {
                v += 16;
            }

            guiGraphics.blit(GUI_LOCATION, this.getX(), this.getY(), u, v, this.width, this.height, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }

        public void renderToolTip(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY) {
            if (this.isHovered && AssignAnimalsScreen.this.nearbyAnimals.size() > this.index + AssignAnimalsScreen.this.scrollOff) {
                // TODO: determine if needed
            }

        }
    }
}