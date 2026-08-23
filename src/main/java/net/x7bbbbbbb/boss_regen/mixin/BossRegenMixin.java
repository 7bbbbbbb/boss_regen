package net.x7bbbbbbb.boss_regen.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.x7bbbbbbb.boss_regen.compat.HardcoreRevivalCompat;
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
    private static final TagKey<EntityType<?>> HAS_REGEN = TagKey.of(
            RegistryKeys.ENTITY_TYPE,
            Identifier.of("boss_regen", "has_regen")
    );

    @Unique
    private static final float REGEN_TICKS = 100.0f;

    @Unique
    private boolean bossRegen$isHealingToFull = false;

    @Unique
    private float bossRegen$healPerTick = 0.0f;

    @Inject(method = "tick", at = @At("TAIL"))
    private void restoreBossHealthIfNoPlayersNearby(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (entity.getWorld().isClient() || !entity.isAlive() || !entity.getType().isIn(HAS_REGEN)) {
            return;
        }

        if (this.bossRegen$isHealingToFull) {
            float currentHealth = entity.getHealth();
            float maxHealth = entity.getMaxHealth();

            if (currentHealth >= maxHealth) {
                entity.setHealth(maxHealth);
                this.bossRegen$isHealingToFull = false;
            } else {
                entity.setHealth(Math.min(maxHealth, currentHealth + this.bossRegen$healPerTick));
            }
            return;
        }

        if (entity.getHealth() < entity.getMaxHealth()) {
            Box searchBox = entity.getBoundingBox().expand(ConfigManager.getConfig().detectionRadius);

            List<? extends PlayerEntity> nearbyActivePlayers = entity.getWorld().getEntitiesByClass(
                    PlayerEntity.class,
                    searchBox,
                    player -> player.isAlive() && !HardcoreRevivalCompat.isPlayerKnockedOut(player)
            );

            if (nearbyActivePlayers.isEmpty()) {
                this.bossRegen$isHealingToFull = true;

                float missingHealth = entity.getMaxHealth() - entity.getHealth();
                this.bossRegen$healPerTick = missingHealth / REGEN_TICKS;

                if (entity instanceof MobEntity mob) {
                    mob.setTarget(null);
                }
            }
        }
    }
}