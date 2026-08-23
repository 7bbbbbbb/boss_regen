package net.x7bbbbbbb.boss_regen.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEntity.class)
public abstract class BossPersistenceMixin {
    @Unique
    private static final TagKey<EntityType<?>> HAS_PERSISTENCE = TagKey.of(
            RegistryKeys.ENTITY_TYPE,
            Identifier.of("boss_regen", "has_persistence")
    );

    @Inject(method = "cannotDespawn", at = @At("HEAD"), cancellable = true)
    private void makeBossesPersistent(CallbackInfoReturnable<Boolean> cir) {
        MobEntity entity = (MobEntity) (Object) this;
        if (entity.getType().isIn(HAS_PERSISTENCE)) {
            cir.setReturnValue(true);
        }
    }
}