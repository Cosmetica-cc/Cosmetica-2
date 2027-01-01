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

package cc.cosmetica.cosmetica.mixin.gui;

import cc.cosmetica.core.render.HumanoidAccessoriesLayer;
import cc.cosmetica.cosmetica.util.NametagUtil;
import cc.cosmetica.kupe.impl.fakeplayer.GuiPlayerAvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HumanoidAccessoriesLayer.class)
public class HumanoidAccessoriesLayerMixin {
    @Inject(at = @At("HEAD"), cancellable = true, method = "createArmourEquipper")
    private static void onCreateArmourEquipper(HumanoidRenderState state, EquipmentAssetManager equipmentAssets, CallbackInfoReturnable<HumanoidAccessoriesLayer.ArmourEquipper> info) {
        if (state instanceof GuiPlayerAvatarRenderState guitar) {
            HumanoidAccessoriesLayer.HumanoidRenderEquipper base = new HumanoidAccessoriesLayer.HumanoidRenderEquipper(state, equipmentAssets);
            info.setReturnValue(new NametagUtil.GuiPlayerEquipper(base, guitar.elytraProperties != null));
        }
    }
}
