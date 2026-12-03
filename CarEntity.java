package com.gtamod.entity;

import com.gtamod.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;

public class CarEntity extends LivingEntity {
    private static final TrackedData<Integer> VARIANT =
            DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.INTEGER);

    /** Макс. скорость (блоков/тик) для: седан, спорткар, пикап, маслкар. */
    public static final double[] MAX = {0.75, 1.15, 0.6, 0.95};

    private float speed = 0f;
    private boolean pendingHop = false;
    private Vec3d lastPos = Vec3d.ZERO;

    public CarEntity(EntityType<? extends CarEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(VARIANT, 0);
    }

    public int getVariant() {
        return Math.floorMod(this.dataTracker.get(VARIANT), MAX.length);
    }

    public void setVariant(int v) {
        this.dataTracker.set(VARIANT, v);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Variant", getVariant());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        setVariant(nbt.getInt("Variant"));
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.isSneaking()) {
            if (!getWorld().isClient && !hasPassengers()) {
                dropStack(new ItemStack(ModItems.CARS[getVariant()]));
                discard();
            }
            return ActionResult.SUCCESS;
        }
        if (!getWorld().isClient) {
            player.startRiding(this);
        }
        return ActionResult.SUCCESS;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity e = getFirstPassenger();
        return e instanceof LivingEntity l ? l : null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengerList().isEmpty();
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        Entity attacker = source.getAttacker();
        if (attacker != null && hasPassenger(attacker)) return false;
        return super.damage(source, amount);
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient) {
            Vec3d now = getPos();
            double dx = now.x - lastPos.x;
            double dz = now.z - lastPos.z;
            double sp = Math.sqrt(dx * dx + dz * dz);
            lastPos = now;
            if (getFirstPassenger() instanceof PlayerEntity driver && sp > 0.35 && sp < 3.0) {
                runOver(driver, sp);
            }
        }
        if (!hasPassengers()) speed = 0f;
    }

    private void runOver(PlayerEntity driver, double sp) {
        for (Entity e : getWorld().getOtherEntities(this, getBoundingBox().expand(0.4, 0.1, 0.4),
                x -> x instanceof LivingEntity && !(x instanceof CarEntity) && x != driver && !x.isSpectator())) {
            e.damage(getDamageSources().playerAttack(driver), (float) (sp * 14));
            Vec3d push = Vec3d.fromPolar(0, getYaw()).multiply(sp * 1.2);
            e.addVelocity(push.x, 0.3, push.z);
            e.velocityModified = true;
        }
    }

    @Override
    public void travel(Vec3d input) {
        LivingEntity driver = getControllingPassenger();
        if (driver instanceof PlayerEntity pl && isAlive()) {
            double max = MAX[getVariant()];
            StatusEffectInstance spd = pl.getStatusEffect(StatusEffects.SPEED);
            if (spd != null) max *= 1.0 + 0.2 * (spd.getAmplifier() + 1);

            float fwd = pl.forwardSpeed;
            float side = pl.sidewaysSpeed;
            if (fwd > 0) {
                speed = (float) Math.min(max, speed + 0.025f);
            } else if (fwd < 0) {
                speed = speed > 0 ? Math.max(0f, speed - 0.06f) : Math.max(-0.25f, speed - 0.02f);
            } else {
                speed *= 0.98f;
            }
            if (speed > max) speed = (float) max;
            if (Math.abs(speed) < 0.005f) speed = 0f;

            float turn = side * 4.0f * Math.min(1f, Math.abs(speed) / 0.35f) * (speed >= 0 ? 1f : -1f);
            float yaw = getYaw() - turn;
            setYaw(yaw);
            setBodyYaw(yaw);
            setHeadYaw(yaw);

            Vec3d dir = Vec3d.fromPolar(0, yaw);
            double vy;
            if (pendingHop) {
                vy = 0.45;
                pendingHop = false;
            } else {
                vy = isOnGround() ? -0.05 : (getVelocity().y - 0.08) * 0.98;
            }
            setVelocity(dir.x * speed, vy, dir.z * speed);
            move(MovementType.SELF, getVelocity());

            if (horizontalCollision) {
                if (Math.abs(speed) > 0.55f) {
                    if (!getWorld().isClient) {
                        driver.damage(getDamageSources().flyIntoWall(), Math.min(8f, Math.abs(speed) * 6f));
                    }
                    speed *= -0.15f;
                } else if (isOnGround()) {
                    pendingHop = true;
                }
            }
        } else {
            speed = 0f;
            super.travel(Vec3d.ZERO);
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!getWorld().isClient) {
            getWorld().createExplosion(this, getX(), getY() + 0.5, getZ(), 2.0f, World.ExplosionSourceType.MOB);
            discard();
        }
    }

    @Override
    public Iterable<ItemStack> getArmorItems() {
        return Collections.emptyList();
    }

    @Override
    public ItemStack getEquippedStack(EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void equipStack(EquipmentSlot slot, ItemStack stack) {
    }

    @Override
    public Arm getMainArm() {
        return Arm.RIGHT;
    }
}
