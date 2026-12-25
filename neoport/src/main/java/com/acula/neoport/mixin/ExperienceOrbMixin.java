package com.acula.neoport.mixin;

import com.acula.neoport.neoforge.common.NeoForge;
import com.acula.neoport.neoforge.event.entity.player.PlayerXpEvent;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
    /** Right before the player starts to take the orb. */
    @Inject(method = "playerTouch", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;takeXpDelay:I", opcode = Opcodes.PUTFIELD), cancellable = true)
    private void neoport$onPickup(Player player, CallbackInfo ci) {
        if (NeoForge.EVENT_BUS.post(new PlayerXpEvent.PickupXp(player, (ExperienceOrb) (Object) this)).isCanceled()) ci.cancel();
    }
}
