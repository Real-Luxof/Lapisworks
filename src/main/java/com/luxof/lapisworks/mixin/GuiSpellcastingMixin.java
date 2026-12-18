package com.luxof.lapisworks.mixin;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.client.gui.GuiSpellcasting;
import at.petrak.hexcasting.common.msgs.IMessage;
import at.petrak.hexcasting.common.msgs.MsgNewSpellPatternC2S;
import at.petrak.hexcasting.xplat.IClientXplatAbstractions;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.luxof.lapisworks.Lapisworks;
import com.luxof.lapisworks.client.screens.GuiSpellcastingInterface;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import javax.annotation.Nullable;
import java.util.function.BiConsumer;

import static com.luxof.lapisworks.init.ModItems.AMEL_RING;
import static com.luxof.lapisworks.init.ModItems.AMEL_RING2;

@Mixin(value = GuiSpellcasting.class)
public class GuiSpellcastingMixin implements GuiSpellcastingInterface {
    @Redirect(
        method = "tick()V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;isIn(Lnet/minecraft/registry/tag/TagKey;)Z"
        )
    )
    private boolean lapisworks$IsHoldingCastingRing(ItemStack heldItem, TagKey<Item> tag) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        return heldItem.isIn(tag) ||
            Lapisworks.trinketEquipped(player, AMEL_RING) ||
            Lapisworks.trinketEquipped(player, AMEL_RING2);
    }

    // https://github.com/object-Object/HexDebug/blob/main/Common/src/main/java/gay/object/hexdebug/mixin/MixinGuiSpellcasting.java
    @Nullable
    @Unique
    private BiConsumer<HexPattern, Integer> lapisworks$OnPatternDrawn = null;

    @WrapWithCondition(
            method = "drawEnd",
            at = @At(
                    value = "INVOKE",
                    target = "Lat/petrak/hexcasting/xplat/IClientXplatAbstractions;sendPacketToServer(Lat/petrak/hexcasting/common/msgs/IMessage;)V",
                    remap = false
            ),
            remap = false
    )
    private boolean lapisworks$RedirectPatternPacket(IClientXplatAbstractions instance, IMessage iMessage) {
        if (lapisworks$OnPatternDrawn != null && iMessage instanceof MsgNewSpellPatternC2S msgNewSpellPatternC2S) {
            lapisworks$OnPatternDrawn.accept(msgNewSpellPatternC2S.pattern(), msgNewSpellPatternC2S.resolvedPatterns().size() - 1);
            return false;
        }
        return true;
    }

    @Override
    public void lapisworks$SetOnPatternDrawn(BiConsumer<HexPattern, Integer> onPatternDrawn) {
        lapisworks$OnPatternDrawn = onPatternDrawn;
    }
}
