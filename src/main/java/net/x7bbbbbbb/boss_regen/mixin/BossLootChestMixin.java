package net.x7bbbbbbb.boss_regen.mixin;

import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class BossLootChestMixin {

    @Unique
    private static final TagKey<EntityType<?>> HAS_LOOT_CHEST = TagKey.of(
            RegistryKeys.ENTITY_TYPE,
            Identifier.of("boss_regen", "has_loot_chest")
    );

    @Shadow
    public abstract RegistryKey<LootTable> getLootTable();

    @Inject(method = "dropLoot", at = @At("HEAD"), cancellable = true)
    private void replaceLootWithChest(DamageSource damageSource, boolean causedByPlayer, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (!(entity.getWorld() instanceof ServerWorld world)) {
            return;
        }

        if (entity.getType().isIn(HAS_LOOT_CHEST)) {
            RegistryKey<LootTable> lootTableKey = this.getLootTable();

            if (lootTableKey == null || lootTableKey.equals(LootTables.EMPTY)) {
                return;
            }

            ci.cancel();

            BlockPos chestPos = entity.getBlockPos();

            while (!world.getBlockState(chestPos).isReplaceable() && chestPos.getY() < world.getTopY()) {
                chestPos = chestPos.up();
            }

            BlockPos belowPos = chestPos.down();
            if (world.getBlockState(belowPos).isReplaceable()) {
                world.setBlockState(belowPos, Blocks.COBBLESTONE.getDefaultState());
            }

            world.setBlockState(chestPos, Blocks.CHEST.getDefaultState());

            if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
                if (lootTableKey != null) {
                    chest.setLootTable(lootTableKey, world.getRandom().nextLong());
                }
            }
        }
    }
}