package com.otavi.mobmod.client.taming;

import com.otavi.mobmod.taming.AmuletTaming;
import com.otavi.mobmod.taming.RenamePetPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;

/**
 * Where the owner of a tamed animal picks its name and the color of its name tag.
 */
public class PetNameScreen extends Screen {
    public static final String TITLE = "screen.mobmod.pet_name.title";
    public static final String NAME_FIELD = "screen.mobmod.pet_name.name";
    public static final String COLOR_LABEL = "screen.mobmod.pet_name.color";

    private static final int FIELD_WIDTH = 200;
    private static final int SWATCH = 20;
    private static final int SWATCH_STEP = 24;
    private static final int SWATCHES_PER_ROW = 8;
    private static final int WHITE = 0xFFFFFFFF;

    private final int entityId;
    private final String currentName;
    private DyeColor color;
    private EditBox nameField;
    private final Button[] swatches = new Button[DyeColor.values().length];

    public PetNameScreen(int entityId, String currentName, DyeColor color) {
        super(Component.translatable(TITLE));
        this.entityId = entityId;
        this.currentName = currentName;
        this.color = color;
    }

    @Override
    protected void init() {
        int left = this.width / 2 - FIELD_WIDTH / 2;
        int top = this.height / 2 - 70;

        // Kept across a window resize, which runs this again
        String typed = this.nameField == null ? this.currentName : this.nameField.getValue();
        this.nameField = new EditBox(this.font, left, top + 20, FIELD_WIDTH, 20, Component.translatable(NAME_FIELD));
        this.nameField.setMaxLength(AmuletTaming.MAX_NAME_LENGTH);
        this.nameField.setValue(typed);
        this.addRenderableWidget(this.nameField);

        int swatchLeft = this.width / 2 - (SWATCHES_PER_ROW * SWATCH_STEP - (SWATCH_STEP - SWATCH)) / 2;
        for (DyeColor dye : DyeColor.values()) {
            int index = dye.getId();
            var label = Component.literal("██").withColor(AmuletTaming.rgb(dye));
            this.swatches[index] = this.addRenderableWidget(Button.builder(label, button -> this.color = dye)
                    .bounds(swatchLeft + index % SWATCHES_PER_ROW * SWATCH_STEP,
                            top + 62 + index / SWATCHES_PER_ROW * SWATCH_STEP, SWATCH, SWATCH)
                    .build());
        }

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.confirm())
                .bounds(left, top + 138, 98, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose())
                .bounds(left + 102, top + 138, 98, 20).build());
        this.setInitialFocus(this.nameField);
    }

    private void confirm() {
        ClientPlayNetworking.send(new RenamePetPayload(this.entityId, this.nameField.getValue(), this.color.getId()));
        this.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int top = this.height / 2 - 70;
        graphics.centeredText(this.font, this.title, this.width / 2, top, WHITE);
        graphics.centeredText(this.font, Component.translatable(COLOR_LABEL), this.width / 2, top + 48, WHITE);
        Button selected = this.swatches[this.color.getId()];
        graphics.outline(selected.getX() - 1, selected.getY() - 1, SWATCH + 2, SWATCH + 2, WHITE);
        // Preview of the name in the chosen color
        graphics.centeredText(this.font, Component.literal(this.nameField.getValue()).withColor(AmuletTaming.rgb(this.color)),
                this.width / 2, top + 118, WHITE);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
