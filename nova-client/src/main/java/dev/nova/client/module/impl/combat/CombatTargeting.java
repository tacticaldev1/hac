package dev.nova.client.module.impl.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

import java.util.Comparator;
import java.util.function.Predicate;

final class CombatTargeting {
    private CombatTargeting() {}

    static LivingEntity nearest(double range, boolean players, boolean mobs) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return null;
        var self = client.player;
        Box searchBox = self.getBoundingBox().expand(range);
        Predicate<LivingEntity> valid = entity -> entity != self
                && entity.isAlive()
                && !entity.isRemoved()
                && entity.isAttackable()
                && self.canSee(entity)
                && self.squaredDistanceTo(entity) <= range * range
                && ((entity instanceof PlayerEntity && players && !((PlayerEntity) entity).isSpectator())
                    || (!(entity instanceof PlayerEntity) && mobs));
        return client.world.getEntitiesByClass(LivingEntity.class, searchBox, valid)
                .stream().min(Comparator.comparingDouble(self::squaredDistanceTo)).orElse(null);
    }

    static void face(LivingEntity target) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || target == null) return;
        var player = client.player;
        double dx = target.getX() - player.getX();
        double dz = target.getZ() - player.getZ();
        double dy = target.getY() + target.getHeight() * 0.85 - (player.getY() + player.getStandingEyeHeight());
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
        player.setYaw(yaw);
        player.setPitch(Math.max(-90.0F, Math.min(90.0F, pitch)));
    }
}
