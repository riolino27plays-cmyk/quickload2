package com.quickreload.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** En el cliente, tu jugador "no tiene" ceguera: sin niebla/oscuridad (como NoBlindness / CatEyes). */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "hasStatusEffect", at = @At("HEAD"), cancellable = true)
    private void quickreload$noBlindnessHas(RegistryEntry<StatusEffect> effect, CallbackInfoReturnable<Boolean> cir) {
        if (effect == StatusEffects.BLINDNESS && (Object) this == MinecraftClient.getInstance().player) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getStatusEffect", at = @At("HEAD"), cancellable = true)
    private void quickreload$noBlindnessGet(RegistryEntry<StatusEffect> effect, CallbackInfoReturnable<StatusEffectInstance> cir) {
        if (effect == StatusEffects.BLINDNESS && (Object) this == MinecraftClient.getInstance().player) {
            cir.setReturnValue(null);
        }
    }
}
