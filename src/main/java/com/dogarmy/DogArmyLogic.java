package com.dogarmy;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Server-side logic for the dog commands. */
public final class DogArmyLogic {
    /** How far from the player dogs still hear commands. */
    private static final double DOG_RANGE = 64.0;
    /** How far the player can aim at a target. */
    private static final double TARGET_RANGE = 48.0;

    private DogArmyLogic() {}

    public static void execute(ServerPlayer player, DogCommand cmd) {
        ServerLevel level = player.serverLevel();
        AABB area = player.getBoundingBox().inflate(DOG_RANGE);
        List<Wolf> dogs = level.getEntitiesOfClass(Wolf.class, area,
                w -> w.isAlive() && w.isTame() && w.isOwnedBy(player));

        if (dogs.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.dogarmy.none"), true);
            return;
        }

        switch (cmd) {
            case SIT -> {
                for (Wolf dog : dogs) {
                    dog.setTarget(null);
                    dog.getNavigation().stop();
                    dog.setOrderedToSit(true);
                    dog.setInSittingPose(true);
                }
                player.displayClientMessage(Component.translatable("message.dogarmy.sit", dogs.size()), true);
            }
            case STAND -> {
                for (Wolf dog : dogs) {
                    dog.setOrderedToSit(false);
                    dog.setInSittingPose(false);
                }
                player.displayClientMessage(Component.translatable("message.dogarmy.stand", dogs.size()), true);
            }
            case RECALL -> {
                for (Wolf dog : dogs) {
                    dog.setOrderedToSit(false);
                    dog.setInSittingPose(false);
                    dog.setTarget(null);
                    dog.getNavigation().moveTo(player, 1.4);
                }
                player.displayClientMessage(Component.translatable("message.dogarmy.recall", dogs.size()), true);
            }
            case ATTACK -> attack(player, dogs);
        }
    }

    private static void attack(ServerPlayer player, List<Wolf> dogs) {
        LivingEntity target = findTarget(player);

        if (target != null) {
            for (Wolf dog : dogs) {
                dog.setOrderedToSit(false);
                dog.setInSittingPose(false);
                dog.setTarget(target);
            }
            player.displayClientMessage(Component.translatable("message.dogarmy.attack",
                    dogs.size(), target.getDisplayName()), true);
            return;
        }

        // Nothing to aim at: send the pack charging to the spot you're looking at.
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(TARGET_RANGE));
        BlockHitResult hit = player.level().clip(
                new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 dest = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();

        int i = 0;
        for (Wolf dog : dogs) {
            dog.setOrderedToSit(false);
            dog.setInSittingPose(false);
            dog.setTarget(null);
            // Spread the dogs out a little so they don't all stack on one block.
            double angle = (Math.PI * 2.0 / dogs.size()) * i++;
            double spread = Math.min(3.0, 0.6 + dogs.size() * 0.15);
            dog.getNavigation().moveTo(dest.x + Math.cos(angle) * spread, dest.y,
                    dest.z + Math.sin(angle) * spread, 1.5);
        }
        player.displayClientMessage(Component.translatable("message.dogarmy.charge", dogs.size()), true);
    }

    /** Exact crosshair hit first, then a forgiving cone in front of the player. */
    private static LivingEntity findTarget(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(TARGET_RANGE));
        AABB box = player.getBoundingBox().expandTowards(look.scale(TARGET_RANGE)).inflate(2.0);

        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end, box,
                e -> e instanceof LivingEntity le && isValidTarget(le, player),
                TARGET_RANGE * TARGET_RANGE);
        if (hit != null) {
            return (LivingEntity) hit.getEntity();
        }

        LivingEntity best = null;
        double bestScore = -1.0;
        for (LivingEntity le : player.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> isValidTarget(e, player))) {
            Vec3 to = le.getBoundingBox().getCenter().subtract(eye);
            double dist = to.length();
            if (dist < 1.0e-3) continue;
            double dot = to.scale(1.0 / dist).dot(look);
            if (dot < 0.93 || !player.hasLineOfSight(le)) continue;
            double score = dot + (le instanceof Enemy ? 0.05 : 0.0) - dist / 400.0;
            if (score > bestScore) {
                bestScore = score;
                best = le;
            }
        }
        return best;
    }

    private static boolean isValidTarget(LivingEntity le, ServerPlayer owner) {
        if (le == owner || !le.isAlive()) return false;
        if (le instanceof Player) return false;
        if (le instanceof TamableAnimal t && t.isTame() && t.isOwnedBy(owner)) return false;
        return true;
    }
}
