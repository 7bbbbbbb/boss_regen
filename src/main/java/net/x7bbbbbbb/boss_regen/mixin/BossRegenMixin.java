package net.x7bbbbbbb.boss_regen.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.x7bbbbbbb.boss_regen.config.ConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(LivingEntity.class)
public abstract class BossRegenMixin {
    @Unique
    private static final TagKey<EntityType<?>> BOSSES_TAG = TagKey.of(
            RegistryKeys.ENTITY_TYPE,
            Identifier.of("c", "bosses")
    );

    @Inject(method = "tick", at = @At("TAIL"))
    private void restoreBossHealthIfNoPlayersNearby(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (entity.getWorld().isClient()) {
            return;
        }

        if (entity.isAlive() && entity.getType().isIn(BOSSES_TAG) && entity.getHealth() < entity.getMaxHealth()) {
            Box searchBox = entity.getBoundingBox().expand(ConfigManager.getConfig().detectionRadius);
            List<? extends PlayerEntity> nearbyAlivePlayers = entity.getWorld().getEntitiesByClass(
                    PlayerEntity.class,
                    searchBox,
                    PlayerEntity::isAlive
            );
            if (nearbyAlivePlayers.isEmpty()) {
                entity.setHealth(entity.getMaxHealth());
                if (entity instanceof MobEntity mob) {
                    mob.setTarget(null);
                }
            }
        }
    }
}