package io.github.heidi.eywasreach;

import net.minecraft.entity.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.*;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class TulkunEntity extends WaterCreatureEntity {
    private static final TrackedData<Integer> VARIANT = DataTracker.registerData(TulkunEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> BABY = DataTracker.registerData(TulkunEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public TulkunEntity(EntityType<? extends WaterCreatureEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.setPersistent();
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(VARIANT, 0);
        builder.add(BABY, false);
    }

    public int getVariant() { return this.dataTracker.get(VARIANT); }
    public void setVariant(int variant) { this.dataTracker.set(VARIANT, variant); }
    public boolean isTulkunBaby() { return this.dataTracker.get(BABY); }
    public void setTulkunBaby(boolean baby) { this.dataTracker.set(BABY, baby); }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("TulkunVariant", getVariant());
        nbt.putBoolean("TulkunBaby", isTulkunBaby());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("TulkunVariant")) setVariant(nbt.getInt("TulkunVariant"));
        if (nbt.contains("TulkunBaby")) setTulkunBaby(nbt.getBoolean("TulkunBaby"));
    }

    public static DefaultAttributeContainer.Builder createTulkunAttributes() {
        return WaterCreatureEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 300.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.35);
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient) {
            this.playSound(SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT, 0.8f, isTulkunBaby() ? 1.15f : 0.55f);
            if (this.getWorld() instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.HEART, this.getX(), this.getY() + (isTulkunBaby() ? 1.5 : 3.2), this.getZ(), 8, 1.2, 0.6, 1.2, 0.05);
            }
            if (!player.isSneaking() && !isTulkunBaby()) player.startRiding(this, true);
            else player.sendMessage(Text.literal(isTulkunBaby() ? "§dThe baby Tulkun calf chirps happily!" : "§bYour Spirit Brother Tulkun hums happily!"), true);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    @Override
    public Vec3d getPassengerRidingPos(Entity passenger) { return this.getPos().add(0.0, 4.9, 0.0); }
    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) { return false; }
    @Override
    public boolean isPersistent() { return true; }
    @Override
    public boolean isPushable() { return false; }
    @Override
    protected void pushAway(Entity entity) {}
    @Override
    public boolean isInvulnerableTo(DamageSource source) { return true; }
    @Override
    protected void initGoals() {}
}
