package net.hecco.nexuslib.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.util.Pair;
import net.hecco.nexuslib.lib.capeManager.NLCapeClientManager;
import net.hecco.nexuslib.lib.capeManager.NLCapeManager;
import net.hecco.nexuslib.lib.networking.data.payloads.SetCapePacket;
import net.hecco.nexuslib.platform.NLServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.UUID;

@Mixin(SkinCustomizationScreen.class)
public abstract class SkinCustomizationScreenMixin extends OptionsSubScreen {
    // Irrelevant
    private SkinCustomizationScreenMixin(Screen screen, Options options, Component title) { super(screen, options, title); }

    @WrapOperation(method = "addOptions", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/OptionsList;addSmall(Ljava/util/List;)V"))
    private void nexuslib$addOptions(OptionsList instance, List<AbstractWidget> options, Operation<Void> original) {
        Minecraft minecraft = Minecraft.getInstance();
        UUID uuid = minecraft.getGameProfile().getId();
        if (uuid != null && NLCapeClientManager.isCapeWorthy())
        {
            String capeid = NLCapeClientManager.capeID();
            Component comp = (capeid.isEmpty()) ? NLCapeManager.OFF_CAPE : Component.translatable(NLCapeManager.getAssociatedCape(capeid).getComponentID());

            Button button = Button.builder(
                    Component.translatable("nexuslib.tooltip.cape_button", comp),
                    candidate -> {
                        String toSet = "";
                        Component name;

                        if (minecraft.player != null && minecraft.getConnection() != null) {
                            toSet = NLCapeManager.next(uuid);
                            name = NLCapeManager.getSelectedName(uuid);
                            NLServices.NETWORK.sendToServer(new SetCapePacket(toSet));
                        }
                        else {
                            Pair<String, Component> pair = NLCapeManager.getNextCapeNotInGame(NLCapeClientManager.capeID(), uuid);
                            toSet = pair.getFirst();
                            name = pair.getSecond();
                        }

                        candidate.setMessage(Component.translatable("nexuslib.tooltip.cape_button", name));
                        NLCapeClientManager.setCape(toSet);
                    }
            ).build();
            options.add(button);
        }
        original.call(instance, options);
    }
}