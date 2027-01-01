/*
 * Copyright 2024, 2025 Cosmetica
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cc.cosmetica.cosmetica.mixin.button;

import cc.cosmetica.core.impl.Logging;
import cc.cosmetica.cosmetica.Cosmetica;
import cc.cosmetica.cosmetica.gui.OutfitSelectAnvilScreen;
import cc.cosmetica.cosmetica.gui.widget.VanillaInjectedButton;
import cc.cosmetica.cosmetica.settings.CosmeticaSettings;
import cc.cosmetica.cosmetica.util.CosmeticaLogCategory;
import cc.cosmetica.kupe.api.Canvas;
import cc.cosmetica.kupe.api.ResourceKey;
import cc.cosmetica.kupe.api.Screens;
import cc.cosmetica.kupe.api.Text;
import cc.cosmetica.kupe.impl.PoseCanvas;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin extends ItemCombinerScreen<AnvilMenu> implements OutfitSelectAnvilScreen.NametaggableAnvil {
    @Shadow
    private EditBox name;

    public AnvilScreenMixin(AnvilMenu menu, Inventory inventory, Component component, Identifier resourceLocation) {
        super(menu, inventory, component, resourceLocation);
    }

    @Unique
    private Button cosmetica$button;

    @Inject(at = @At("RETURN"), method = "subInit")
    private void onSubInit(CallbackInfo ci) {
        int originX = (this.width - this.imageWidth) / 2;
        int originY = (this.height - this.imageHeight) / 2;

        this.cosmetica$button = this.addRenderableWidget(new VanillaInjectedButton(
                originX - 27,
                originY + 46,
                20,
                20,
                Text.literal("").toMinecraftComponent(),
                bn -> Screens.setScreen(new OutfitSelectAnvilScreen(this), OutfitSelectAnvilScreen.ID.translationKey("screens")),
                Supplier::get
        )
        {
            @Override
            public void extractContents(GuiGraphicsExtractor stack) {
                final float partialTick = stack.partialTicks();

                if (this.visible) {
                    Canvas canvas = new PoseCanvas(stack, Minecraft.getInstance(), null, partialTick);

                    ResourceKey texture = new ResourceKey("cosmetica", this.isHovered ? "textures/button/anvil_outfits_highlighted.png" : "textures/button/anvil_outfits.png");
                    canvas.drawTexture(this.getX(), this.getY(), this.width, this.height, 0, texture);
                }
                else {
                    // don't use pointer cursor
                    this.isHovered = false;
                }
            }
        });

        Item item = this.menu.getSlot(0).getItem().getItem();
        this.cosmetica$button.setVisible(item == Items.NAME_TAG || item == Items.ARMOR_STAND);
        this.cosmetica$button.active = !Cosmetica.OWN_OUTFITS.peek().isEmpty();
    }

    @Inject(at = @At("RETURN"), method = "slotChanged")
    private void onSlotChanged(AbstractContainerMenu menu, int i, ItemStack itemStack, CallbackInfo ci) {
        if (i == 0 && CosmeticaSettings.SHOW_ANVIL_BUTTON.peek()) {
            this.cosmetica$button.setVisible(itemStack.getItem() == Items.NAME_TAG || itemStack.getItem() == Items.ARMOR_STAND);
            this.cosmetica$button.active = !Cosmetica.OWN_OUTFITS.peek().isEmpty();
        }
    }

    @Override
    public void cosmetica$setNewName(String name) {
        if (name != null) {
            Minecraft.getInstance().schedule(() -> {
                Logging.getInstance().debug(CosmeticaLogCategory.GUI, "New name: {}", name);
                this.name.setValue(name);
            });
        }
    }
}
