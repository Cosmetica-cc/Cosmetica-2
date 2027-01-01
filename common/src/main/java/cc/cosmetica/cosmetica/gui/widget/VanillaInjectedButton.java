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

package cc.cosmetica.cosmetica.gui.widget;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public abstract class VanillaInjectedButton extends Button {
    protected VanillaInjectedButton(final int x, final int y, final int width, final int height, final Component message, final OnPress onPress, final CreateNarration createNarration) {
        super(x, y, width, height, message, onPress, createNarration);
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }
}
