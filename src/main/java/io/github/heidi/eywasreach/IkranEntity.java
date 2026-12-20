package io.github.heidi.eywasreach;

import net.minecraft.entity.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.*;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.*;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class IkranEntity extends MobEntity {
    private static final TrackedData<Integer> VARIANT = DataTracker.registerData(IkranEntity.class, TrackedDataHandlerRegistry.INTEGER);

    public IkranEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(VARIANT, 0);
    }

    public int getVariant() { return this.dataTracker.get(VARIANT); }
    public void setVariant(int variant) { this.dataTracker.set(VARIANT, variant); }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("IkranVariant", getVariant());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("IkranVariant")) setVariant(nbt.getInt("IkranVariant"));
    }

    public static DefaultAttributeContainer.Builder createIkranAttributes() {
        return MobEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.4)
            .add(EntityAttributes.GENERIC_FLYING_SPEED, 0.9);
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient && !this.getCommandTags().contains("eywas_ambient")) {
            player.startRiding(this, true);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    @Override
    public Vec3d getPassengerRidingPos(Entity passenger) {
        return this.getPos().add(0.0, 3.8, 0.0);
    }

    @Override
    public boolean isPushable() { return false; }

    @Override
    protected void pushAway(Entity entity) {}

    @Override
    public boolean isInvulnerableTo(DamageSource source) { return true; }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) { return false; }

    @Override
    protected void initGoals() {}
}
