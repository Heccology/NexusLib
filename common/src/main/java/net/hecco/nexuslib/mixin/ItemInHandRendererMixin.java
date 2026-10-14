package net.hecco.nexuslib.mixin;

import net.hecco.nexuslib.registry.NLTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.function.Supplier;


@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow private ItemStack mainHandItem;

    @Shadow private ItemStack offHandItem;

    @Unique
    private static final Supplier<Optional<HolderSet.Named<DataComponentType<?>>>> nexuslib$tag = () -> BuiltInRegistries.DATA_COMPONENT_TYPE.getTag(NLTags.DataComponentTags.HAND_ANIMATION_IGNORED);

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getOffhandItem()Lnet/minecraft/world/item/ItemStack;", shift = At.Shift.AFTER))
    private void subterrous$ignoreTransponderData(CallbackInfo ci) {
        LocalPlayer localplayer = minecraft.player;
        ItemStack itemstack = localplayer.getMainHandItem();
        ItemStack itemstack1 = localplayer.getOffhandItem();
        if (subterrous$transponderCompassesMatch(mainHandItem, itemstack)) {
            this.mainHandItem = itemstack;
        }
        if (subterrous$transponderCompassesMatch(offHandItem, itemstack1)) {
            this.offHandItem = itemstack1;
        }
    }

    @Unique
    private static boolean subterrous$transponderCompassesMatch(ItemStack oldStack, ItemStack newStack) {
        ItemStack oldCopy = oldStack.copy();
        ItemStack newCopy = newStack.copy();
        nexuslib$tag.get().ifPresent(tag -> {
            for (TypedDataComponent<?> component : oldCopy.getComponents()) {
                if (newCopy.has(component.type()) && tag.contains(BuiltInRegistries.DATA_COMPONENT_TYPE.wrapAsHolder(component.type()))) {
                    oldCopy.remove(component.type());
                    newCopy.remove(component.type());
                }
            }
        });

        return ItemStack.matches(oldCopy, newCopy);
    }
}
