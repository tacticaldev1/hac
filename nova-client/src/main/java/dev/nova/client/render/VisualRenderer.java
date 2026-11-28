
package dev.nova.client.render;

import dev.nova.client.NovaClient;
import dev.nova.client.module.impl.visual.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class VisualRenderer {
    private static final long STORAGE_RESCAN_TICKS = 10L;
    private static final int STORAGE_RADIUS_CAP = 16;
    private static Object storageWorld;
    private static long storageScanTick = Long.MIN_VALUE;
    private static java.util.List<BlockPos> storageCache = java.util.List.of();
    private VisualRenderer() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(VisualRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null || mc.world == null
                || context.matrixStack() == null
                || context.consumers() == null
                || context.camera() == null) {
            return;
        }

        Vec3d camera = context.camera().getPos();
        if (camera == null || !Double.isFinite(camera.x) || !Double.isFinite(camera.y) || !Double.isFinite(camera.z)) return;
        var matrices = context.matrixStack();
        PlayerEspModule playerEsp = find(PlayerEspModule.class);
        MobEspModule mobEsp = find(MobEspModule.class);
        ItemEspModule itemEsp = find(ItemEspModule.class);
        StorageEspModule storageEsp = find(StorageEspModule.class);
        ProjectileEspModule projectileEsp = find(ProjectileEspModule.class);
        if (!active(playerEsp) && !active(mobEsp) && !active(itemEsp) && !active(storageEsp) && !active(projectileEsp)) return;

        VertexConsumer lines;
        try {
            lines = context.consumers().getBuffer(RenderLayer.getLines());
        } catch (IllegalStateException ex) {
            return;
        }

        try {
            if (playerEsp != null && playerEsp.enabled()) {
                for (PlayerEntity entity : mc.world.getPlayers()) {
                    if (entity != null && entity != mc.player && entity.isAlive()
                            && mc.player.squaredDistanceTo(entity) <= 64.0 * 64.0) {
                        drawLiving(matrices, lines, context, entity,
                                camera, playerEsp);
                    }
                }
            }

            if (mobEsp != null && mobEsp.enabled()) {
                double range = Math.min(64.0, clampRange(mobEsp.range.get()));
                Box area = mc.player.getBoundingBox().expand(range);

                for (LivingEntity entity : mc.world.getEntitiesByClass(
                        LivingEntity.class, area,
                        e -> !(e instanceof PlayerEntity) && e.isAlive())) {
                    drawLiving(matrices, lines, context, entity,
                            camera, mobEsp);
                }
            }

            if (itemEsp != null && itemEsp.enabled()) {
                double range = Math.min(64.0, clampRange(itemEsp.range.get()));
                Box area = mc.player.getBoundingBox().expand(range);

                for (ItemEntity entity : mc.world.getEntitiesByClass(
                        ItemEntity.class, area, Entity::isAlive)) {
                    if (mc.player.squaredDistanceTo(entity) <= range * range) {
                        safeDrawBox(matrices, lines, entity.getBoundingBox(),
                                camera,
                                (float) (itemEsp.red.get() / 255.0),
                                (float) (itemEsp.green.get() / 255.0),
                                (float) (itemEsp.blue.get() / 255.0),
                                0.95f);
                    }
                }
            }

            if (storageEsp != null && storageEsp.enabled()) {
                drawStorage(matrices, lines, camera, storageEsp, mc);
            }

            if (projectileEsp != null && projectileEsp.enabled()) {
                double range = Math.min(64.0, clampRange(projectileEsp.range.get()));
                Box area = mc.player.getBoundingBox().expand(range);

                for (ProjectileEntity entity : mc.world.getEntitiesByClass(
                        ProjectileEntity.class, area, Entity::isAlive)) {
                    if (mc.player.squaredDistanceTo(entity) <= range * range) {
                        safeDrawBox(matrices, lines, entity.getBoundingBox(),
                                camera, projectileEsp.r(),
                                projectileEsp.g(), projectileEsp.b(), 0.95f);
                    }
                }
            }
        } catch (RuntimeException ex) {
            // Stale render buffers/entity state are skipped rather than crashing the client.
        }
    }

    private static boolean active(EntityEspModule module) {
        return module != null && module.enabled();
    }

    private static void drawLiving(
            net.minecraft.client.util.math.MatrixStack matrices,
            VertexConsumer lines,
            WorldRenderContext context,
            LivingEntity entity,
            Vec3d camera,
            EntityEspModule module
    ) {
        MinecraftClient mc = MinecraftClient.getInstance();
        double range = Math.min(64.0, clampRange(module.range.get()));

        if (!entity.isAlive()
                || mc.player.squaredDistanceTo(entity) > range * range) {
            return;
        }

        boolean friend = entity instanceof PlayerEntity player
                && dev.nova.client.friend.FriendManager.isFriend(player);
        boolean enemy = entity instanceof PlayerEntity player
                && dev.nova.client.friend.EnemyManager.isEnemy(player);
        if (friend && module.hideFriends.get()) return;
        if (enemy && module.hideEnemies.get()) return;
        float red = enemy && module.enemyHighlight.get() ? 1.0f
                : friend && module.friendHighlight.get() ? 0.20f : module.r();
        float green = enemy && module.enemyHighlight.get() ? 0.16f
                : friend && module.friendHighlight.get() ? 1.0f : module.g();
        float blue = enemy && module.enemyHighlight.get() ? 0.16f
                : friend && module.friendHighlight.get() ? 0.35f : module.b();

        if (module.box.get()) {
            safeDrawBox(matrices, lines, entity.getBoundingBox(), camera,
                    red, green, blue, 0.95f);
        }

        if (module.tracers.get()) {
            drawTracer(matrices, lines, camera, entity, module, red, green, blue);
        }

        String displayName = (enemy && module.enemyHighlight.get() ? "§c[Enemy] "
                : friend && module.friendHighlight.get() ? "§a[Friend] " : "")
                + entity.getName().getString();
        drawLabel(matrices, context, entity, displayName, module, camera);

        if (module.health.get()) {
            float ratio = Math.max(0.0f, Math.min(1.0f,
                    entity.getHealth()
                            / Math.max(1.0f, entity.getMaxHealth())));

            double barWidth = 0.72 * ratio;
            double y = entity.getBoundingBox().maxY + 0.18;

            Box healthBar = new Box(
                    entity.getX() - 0.36, y, entity.getZ() - 0.012,
                    entity.getX() - 0.36 + barWidth,
                    y + 0.035,
                    entity.getZ() + 0.012
            );

            safeDrawBox(matrices, lines, healthBar, camera,
                    1.0f - ratio, ratio, 0.12f, 1.0f);
        }
    }

    /**
     * Draws a lightweight dotted tracer. Small camera-relative boxes avoid
     * depending on version-specific raw line vertex APIs.
     */
    private static void drawTracer(
            net.minecraft.client.util.math.MatrixStack matrices,
            VertexConsumer lines,
            Vec3d camera,
            LivingEntity entity,
            EntityEspModule module,
            float red, float green, float blue
    ) {
        Vec3d target = entity.getBoundingBox().getCenter();
        Vec3d delta = target.subtract(camera);
        double length = delta.length();
        if (length < 0.5) {
            return;
        }

        // Bound work even if a setting or world entity reports an extreme distance.
        int steps = Math.min(256, Math.max(1, (int) Math.ceil(length / 0.75)));
        double half = 0.025;
        for (int i = 1; i <= steps; i++) {
            Vec3d point = camera.add(delta.multiply((double) i / steps));
            Box dot = new Box(
                    point.x - half, point.y - half, point.z - half,
                    point.x + half, point.y + half, point.z + half
            );
            safeDrawBox(matrices, lines, dot, camera,
                    red, green, blue, 0.95f);
        }
    }

    private static void drawLabel(
            net.minecraft.client.util.math.MatrixStack matrices,
            WorldRenderContext context,
            LivingEntity entity,
            String name,
            EntityEspModule module,
            Vec3d camera
    ) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (!module.name.get() && !module.distance.get() && !module.health.get()) {
            return;
        }

        StringBuilder label = new StringBuilder();
        if (module.name.get()) {
            label.append(name);
        }

        if (module.health.get()) {
            if (!label.isEmpty()) label.append(" ");
            label.append("\u00a7c")
                    .append(String.format(java.util.Locale.ROOT, "%.1f",
                            entity.getHealth()));
        }

        if (module.distance.get()) {
            if (!label.isEmpty()) label.append(" ");
            label.append("\u00a77")
                    .append(String.format(java.util.Locale.ROOT, "%.1f",
                            Math.sqrt(mc.player.squaredDistanceTo(entity))))
                    .append("m");
        }

        matrices.push();

        try {
            Vec3d pos = entity.getLerpedPos(
                    mc.getRenderTickCounter().getTickDelta(true))
                    .add(0, entity.getHeight() + 0.35, 0)
                    .subtract(camera);

            matrices.translate(pos.x, pos.y, pos.z);
            matrices.multiply(context.camera().getRotation());
            matrices.scale(-0.025f, -0.025f, 0.025f);

            float width = mc.textRenderer.getWidth(label.toString());

            mc.textRenderer.draw(
                    label.toString(),
                    -width / 2.0f,
                    0,
                    0xFFFFFFFF,
                    true,
                    matrices.peek().getPositionMatrix(),
                    context.consumers(),
                    net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL,
                    0x66000000,
                    0xF000F0
            );
        } catch (IllegalStateException ex) {
            // Text is optional; skip it if the buffer is unavailable.
        } finally {
            matrices.pop();
        }
    }

    private static void safeDrawBox(
            net.minecraft.client.util.math.MatrixStack matrices,
            VertexConsumer lines,
            Box box,
            Vec3d camera,
            float r,
            float g,
            float b,
            float a
    ) {
        if (box == null || !Double.isFinite(box.minX) || !Double.isFinite(box.minY) || !Double.isFinite(box.minZ) || !Double.isFinite(box.maxX) || !Double.isFinite(box.maxY) || !Double.isFinite(box.maxZ)) return;
        Box relative = box.offset(-camera.x, -camera.y, -camera.z);

        try {
            VertexRendering.drawBox(
                    matrices, lines, relative, r, g, b, a);
        } catch (IllegalStateException ex) {
            // Skip the affected box if the buffer is not building.
        }
    }

    private static void drawStorage(net.minecraft.client.util.math.MatrixStack matrices, VertexConsumer lines, Vec3d camera, StorageEspModule module, MinecraftClient mc) {
        double range = Math.min(STORAGE_RADIUS_CAP, clampRange(module.range.get())); int radius = (int)Math.ceil(range);
        long tick = mc.world.getTime();
        if (storageWorld != mc.world || tick < storageScanTick || tick-storageScanTick >= STORAGE_RESCAN_TICKS) {
            java.util.ArrayList<BlockPos> found = new java.util.ArrayList<>(); BlockPos center = mc.player.getBlockPos();
            int minY=Math.max(mc.world.getBottomY(),center.getY()-radius), maxY=Math.min(mc.world.getTopY(),center.getY()+radius); double r2=range*range;
            for(int x=center.getX()-radius;x<=center.getX()+radius;x++) for(int z=center.getZ()-radius;z<=center.getZ()+radius;z++){
                if(!mc.world.isChunkLoaded(x>>4,z>>4)) continue;
                for(int y=minY;y<=maxY;y++){BlockPos pos=new BlockPos(x,y,z); if(mc.player.squaredDistanceTo(Vec3d.ofCenter(pos))<=r2 && isStorage(mc.world.getBlockState(pos))) found.add(pos.toImmutable());}
            }
            storageCache=java.util.List.copyOf(found); storageWorld=mc.world; storageScanTick=tick;
        }
        for(BlockPos pos:storageCache) if(mc.world.isChunkLoaded(pos)) safeDrawBox(matrices,lines,new Box(pos).expand(0.002),camera,(float)(module.red.get()/255.0),(float)(module.green.get()/255.0),(float)(module.blue.get()/255.0),0.95f);
    }
    private static boolean isStorage(BlockState state) {
        return state.isOf(Blocks.CHEST)
                || state.isOf(Blocks.TRAPPED_CHEST)
                || state.isOf(Blocks.ENDER_CHEST)
                || state.isOf(Blocks.BARREL)
                || state.getBlock()
                        instanceof net.minecraft.block.ShulkerBoxBlock;
    }

    private static double clampRange(double range) {
        if (!Double.isFinite(range)) {
            return 0.0;
        }

        return Math.max(0.0, Math.min(range, 64.0));
    }

    private static <T> T find(Class<T> type) {
        return NovaClient.MODULES.all().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .findFirst()
                .orElse(null);
    }
}
