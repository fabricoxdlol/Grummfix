package com.zai.grummfix.mixin.client;

import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla renders any living entity named "Dinnerbone" or "Grumm" upside down.
 * For players this is a problem: a username cannot be removed like a name tag can,
 * so the effect can never be turned off. This mixin cancels the flip check for
 * players only, so players always render exactly like everyone else.
 *
 * <p>Vanilla behavior is otherwise completely untouched: mobs renamed with a name
 * tag keep the easter egg, and nothing else in the renderer is modified.</p>
 *
 * <p>Vanilla 1.21.1 keeps the whole decision in a single static predicate
 * {@code LivingEntityRenderer#shouldFlipUpsideDown(LivingEntity)}, which is
 * consulted by both {@code render} (pitch/yaw negation) and
 * {@code setupTransforms} (the 180-degree rotation), so overriding the
 * predicate for players covers every code path.</p>
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(
            method = "shouldFlipUpsideDown(Lnet/minecraft/entity/LivingEntity;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void grummfix$uprightPlayers(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof PlayerEntity) {
            // Players never flip - nothing else in the vanilla path changes.
            // (Cost: one instanceof check. It even short-circuits the name
            // string work vanilla would otherwise do for players.)
            cir.setReturnValue(false);
        }
    }
}
