package com.github.Stick404.fireworeks;

import net.minecraft.client.color.item.Firework;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class FireWorekEntity extends Entity {
    private int life;
    private int lifetime;
    private static final EntityDataAccessor<ItemStack> DATA_ID_FIREWOREKS_ITEM = SynchedEntityData.defineId(FireWorekEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> DATA_ID_LIFE_TIME = SynchedEntityData.defineId(FireWorekEntity.class, EntityDataSerializers.INT);

    public FireWorekEntity(EntityType<? extends Entity> entityType, Level level) {
        super(entityType, level);
    }

    public FireWorekEntity(Level level, double d, double e, double f, ItemStack itemStack) {
        super(Fireworeks.FIREWOREK_ROCKET, level);
        this.setPos(d, e, f);
        int i = 1;
        this.entityData.set(DATA_ID_FIREWOREKS_ITEM, itemStack.copy());
        Fireworks fireworks = itemStack.get(DataComponents.FIREWORKS);
        if (fireworks != null) {
            i += fireworks.flightDuration();
        }
        this.life = 0;
        this.setDeltaMovement(this.random.triangle(0.0, 0.002297), 0.15, this.random.triangle(0.0, 0.002297));
        this.lifetime = 40 * i + this.random.nextInt(6) + this.random.nextInt(7);
        this.entityData.set(DATA_ID_LIFE_TIME, this.lifetime);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 4096.0;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput) {
        this.life = valueInput.getIntOr("life", 0);
        this.lifetime = valueInput.getIntOr("lifetime", 50);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
        valueOutput.putInt("life", this.life);
        valueOutput.putInt("lifetime", this.lifetime);
    }

    private void explode(ServerLevel serverLevel) {
        serverLevel.broadcastEntityEvent(this, (byte)17);
        ItemStack stack = this.entityData.get(DATA_ID_FIREWOREKS_ITEM);
        var comp = stack.get(Fireworeks.FIREWOREK_COMPONANT);
        if (comp != null) {
            level().playSound(null, this.position().x, this.position().y, this.position().z, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.BLOCKS, 10, 1);
            for (ResourceLocation loc : comp.ores()){
                var z = BuiltInRegistries.BLOCK.get(loc);
                if (z.isEmpty()) continue;
                var block = z.get().value();

                ItemStack tempPick =  new ItemStack(Items.NETHERITE_PICKAXE);
                tempPick.enchant(this.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.FORTUNE).get(), comp.clumpCount()+2);
                LootParams.Builder builder = new LootParams.Builder(serverLevel).withParameter(LootContextParams.ORIGIN, this.position()).withParameter(LootContextParams.TOOL, tempPick);

                block.defaultBlockState().getDrops(builder).forEach(itemStack -> {
                    double d = EntityType.ITEM.getHeight() / 2.0;
                    double e = position().x + Mth.nextDouble(this.level().random, -0.25, 0.25);
                    double f = position().y + Mth.nextDouble(this.level().random, -0.25, 0.25) - (d+0.5);
                    double g = position().z + Mth.nextDouble(this.level().random, -0.25, 0.25);
                    ItemEntity itemEntity = new ItemEntity(this.level(), e, f, g, itemStack);
                    itemEntity.setDefaultPickUpDelay();
                    this.level().addFreshEntity(itemEntity);
                });
            }
        }
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();
        double mult = 1.05;
        var vec33 = this.getDeltaMovement().multiply(mult, mult, mult);
        this.move(MoverType.SELF, vec33);
        this.applyEffectsFromBlocks();
        this.setDeltaMovement(vec33);
        if (!this.noPhysics && this.isAlive()) {
            if (this.life == 0 && !this.isSilent()) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.AMBIENT, 3.0f, 1.0f);
            }
            ++this.life;
            if (this.level().isClientSide()) {
                this.level().addParticle(ParticleTypes.FIREWORK, this.getX(), this.getY(), this.getZ(), this.random.nextGaussian() * 0.05, -this.getDeltaMovement().y * 0.5, this.random.nextGaussian() * 0.05);
                if (this.life % 3 == 0 ) this.level().addParticle(ParticleTypes.FALLING_DRIPSTONE_LAVA, this.getX(), this.getY(), this.getZ(), this.random.nextGaussian() * 0.05, -this.getDeltaMovement().y * 0.5, this.random.nextGaussian() * 0.05);
            }
            if (this.life > this.entityData.get(DATA_ID_LIFE_TIME)) {
                if (this.level() instanceof ServerLevel sLevel) {
                    this.explode(sLevel);
                }
            }
            if (this.level() instanceof ClientLevel clientLevel && this.life > this.entityData.get(DATA_ID_LIFE_TIME) -2) {
                clientLevel.addParticle(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
                for (int i = 0; i < 10; i++) {
                    clientLevel.addParticle(ParticleTypes.COPPER_FIRE_FLAME, this.getX(), this.getY(), this.getZ(), this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian());
                }
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ID_FIREWOREKS_ITEM, new ItemStack(Fireworeks.REGISTERED_ITEM));
        builder.define(DATA_ID_LIFE_TIME, this.lifetime);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource damageSource, float f) {
        return false;
    }

    @Override
    public boolean save(ValueOutput valueOutput) {
        return true;
    }
}
