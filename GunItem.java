package com.gtamod.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.util.hit.BlockHitResult;

import java.util.function.Supplier;

public class GunItem extends Item {
    private final float damage;
    private final int cooldown;
    private final int pellets;
    private final float spread;
    private final double range;
    private final boolean explosive;
    private final Supplier<Item> ammo;

    public GunItem(Settings settings, float damage, int cooldown, int pellets, float spread,
                   double range, boolean explosive, Supplier<Item> ammo) {
        super(settings);
        this.damage = damage;
        this.cooldown = cooldown;
        this.pellets = pellets;
        this.spread = spread;
        this.range = range;
        this.explosive = explosive;
        this.ammo = ammo;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (world.isClient || !(world instanceof ServerWorld sw)) {
            return TypedActionResult.success(stack, world.isClient);
        }
        if (!consumeAmmo(player)) {
            player.sendMessage(Text.literal("Нет патронов!"), true);
            return TypedActionResult.fail(stack);
        }
        player.getItemCooldownManager().set(this, cooldown);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                explosive ? SoundEvents.ENTITY_GENERIC_EXPLODE : SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST,
                SoundCategory.PLAYERS, explosive ? 0.6f : 1.5f, explosive ? 1.4f : 1.6f);

        Vec3d eye = player.getEyePos();
        for (int i = 0; i < pellets; i++) {
            Vec3d dir = player.getRotationVec(1.0f);
            if (spread > 0) {
                dir = dir.add(player.getRandom().nextGaussian() * spread,
                        player.getRandom().nextGaussian() * spread,
                        player.getRandom().nextGaussian() * spread).normalize();
            }
            Vec3d end = eye.add(dir.multiply(range));
            BlockHitResult bhr = sw.raycast(new RaycastContext(eye, end,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
            double maxDistSq = bhr.getType() == HitResult.Type.MISS ? range * range
                    : eye.squaredDistanceTo(bhr.getPos());
            Box box = player.getBoundingBox().stretch(dir.multiply(range)).expand(1.0);
            EntityHitResult ehr = ProjectileUtil.raycast(player, eye, end, box,
                    e -> !e.isSpectator() && e.canHit() && e != player.getVehicle(), maxDistSq);

            Vec3d hitPos;
            if (ehr != null) {
                hitPos = ehr.getPos();
                Entity target = ehr.getEntity();
                if (!explosive) {
                    target.damage(sw.getDamageSources().playerAttack(player), damage);
                }
            } else {
                hitPos = bhr.getType() == HitResult.Type.MISS ? end : bhr.getPos();
            }

            if (explosive) {
                sw.createExplosion(player, hitPos.x, hitPos.y, hitPos.z, 3.5f, World.ExplosionSourceType.MOB);
            } else {
                sw.spawnParticles(ParticleTypes.CRIT, hitPos.x, hitPos.y, hitPos.z, 3, 0.05, 0.05, 0.05, 0.02);
            }
            if (i == 0 && pellets == 1) {
                double dist = Math.sqrt(eye.squaredDistanceTo(hitPos));
                for (double d = 1.5; d < dist; d += 2.0) {
                    Vec3d p = eye.add(dir.multiply(d));
                    sw.spawnParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                }
            }
        }
        return TypedActionResult.success(stack, false);
    }

    private boolean consumeAmmo(PlayerEntity p) {
        if (p.isCreative()) return true;
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(ammo.get())) {
                s.decrement(1);
                return true;
            }
        }
        return false;
    }
}
