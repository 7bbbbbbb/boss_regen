package net.x7bbbbbbb.boss_regen.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.x7bbbbbbb.boss_regen.config.ConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class BossArmorScalerMixin {

    @Shadow public abstract EntityAttributeInstance getAttributeInstance(net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.attribute.EntityAttribute> attribute);
    @Unique
    private static final TagKey<EntityType<?>> HAS_ARMOR_SCALING = TagKey.of(
            RegistryKeys.ENTITY_TYPE,
            Identifier.of("boss_regen", "has_armor_scaling")
    );
    @Unique
    private static final Identifier ARMOR_MODIFIER_ID = Identifier.of("boss_regen", "boss_armor_scaling");
    @Unique
    private static final Identifier TOUGHNESS_MODIFIER_ID = Identifier.of("boss_regen", "boss_toughness_scaling");

    @Inject(method = "tick", at = @At("HEAD"))
    private void scaleBossArmor(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (!entity.getWorld().isClient() && entity.age % 20 == 0 && entity.getType().isIn(HAS_ARMOR_SCALING)) {
            if (entity.getWorld().getServer() != null) {
                int playerCount = entity.getWorld().getServer().getPlayerManager().getCurrentPlayerCount();
                double armorPerExtraPlayer = ConfigManager.getConfig().armorBonusPerExtraPlayer;
                double toughnessPerExtraPlayer = ConfigManager.getConfig().toughnessBonusPerExtraPlayer;
                double totalBonusArmor = (playerCount - 1) * armorPerExtraPlayer; // 0 bonus if solo
                double totalBonusToughness = (playerCount - 1) * toughnessPerExtraPlayer; // 0 bonus if solo
                EntityAttributeInstance armorAttribute = this.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
                EntityAttributeInstance toughnessAttribute = this.getAttributeInstance(EntityAttributes.GENERIC_ARMOR_TOUGHNESS);

                if (armorAttribute != null && toughnessAttribute != null) {
                    armorAttribute.removeModifier(ARMOR_MODIFIER_ID);
                    toughnessAttribute.removeModifier(TOUGHNESS_MODIFIER_ID);
                    if (totalBonusArmor > 0) {
                        EntityAttributeModifier modifier = new EntityAttributeModifier(
                                ARMOR_MODIFIER_ID,
                                totalBonusArmor,
                                EntityAttributeModifier.Operation.ADD_VALUE
                        );
                        armorAttribute.addPersistentModifier(modifier);
                    }
                    if (totalBonusToughness > 0) {
                        EntityAttributeModifier modifier = new EntityAttributeModifier(
                                TOUGHNESS_MODIFIER_ID,
                                totalBonusToughness,
                                EntityAttributeModifier.Operation.ADD_VALUE
                        );
                        toughnessAttribute.addPersistentModifier(modifier);
                    }
                }
            }
        }
    }
}