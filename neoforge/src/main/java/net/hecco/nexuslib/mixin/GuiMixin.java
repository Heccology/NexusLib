package net.hecco.nexuslib.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.hecco.nexuslib.lib.selectedItemNametagRegistry.NLSelectedItemNametagRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.List;
import java.util.Map;

@Mixin(Gui.class)
public abstract class GuiMixin {

    @Shadow private ItemStack lastToolHighlight;

    @Shadow @Final private Minecraft minecraft;

    @Shadow public abstract Font getFont();

    @Shadow private int toolHighlightTimer;

    @Inject(method = "renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawStringWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)I", ordinal = 0), locals = LocalCapture.CAPTURE_FAILEXCEPTION, cancellable = true)
    private void nexuslib$CustomSelectedItemNametags(GuiGraphics guiGraphics, int yShift, CallbackInfo ci, MutableComponent mutablecomponent, Component highlightTip, int i, int j, int k, int l, Font font) {
        if (NLSelectedItemNametagRegistry.getValues().containsKey(lastToolHighlight.getItem())) {
            List<Component> strings = NLSelectedItemNametagRegistry.getValues().get(lastToolHighlight.getItem()).components().apply(lastToolHighlight, mutablecomponent);
            int size = strings.size();
            for (int line = 0; line < size; line++) {
                int offset = size > 1 && line == 0 ? 2 : 0;
                Component component = strings.get(line);
                int xOffset = this.getFont().width(component)/2;
                guiGraphics.drawStringWithBackdrop(getFont(), component, j + (i/2) - xOffset, k - ((size-line-1)*getFont().lineHeight) - offset, i, FastColor.ARGB32.color(l, -1));
            }
            ci.cancel();
            minecraft.getProfiler().pop();
        }
    }

    @Inject(method = "tick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getSelected()Lnet/minecraft/world/item/ItemStack;"))
    private void nexuslib$persistentItemNametags(CallbackInfo ci) {
        ItemStack itemStack = this.minecraft.player.getInventory().getSelected();
        Map<Item, NLSelectedItemNametagRegistry.CustomItemNametag> customNametags = NLSelectedItemNametagRegistry.getValues();
        if (customNametags.containsKey(itemStack.getItem())) {
            NLSelectedItemNametagRegistry.CustomItemNametag nametag = customNametags.get(itemStack.getItem());
            if (nametag.persistent().apply(itemStack, itemStack.getHoverName())) {
                this.toolHighlightTimer = (int)(40 * this.minecraft.options.notificationDisplayTime().get());
            }
        }
    }

    @ModifyExpressionValue(method = "tick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;equals(Ljava/lang/Object;)Z", ordinal = 0))
    private boolean nexuslib$CorrectlyUpdateCustomItemNametags(boolean original, @Local(ordinal = 0) ItemStack itemstack) {
        boolean condition = true;
        if (NLSelectedItemNametagRegistry.getValues().containsKey(lastToolHighlight.getItem())) {
            List<Component> strings = NLSelectedItemNametagRegistry.getValues().get(lastToolHighlight.getItem()).components().apply(lastToolHighlight, lastToolHighlight.getHoverName());
            if (NLSelectedItemNametagRegistry.getValues().containsKey(itemstack.getItem())) {
                List<Component> strings2 = NLSelectedItemNametagRegistry.getValues().get(itemstack.getItem()).components().apply(itemstack, itemstack.getHoverName());
                condition = strings.equals(strings2);
            }
        }
        return original && condition;
    }
}
