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

/** Buffered world-space outlines for NOVA's visual modules. */
public final class VisualRenderer {
    private VisualRenderer() {}
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(VisualRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || context.matrixStack() == null || context.consumers() == null) return;
        Vec3d camera = context.camera().getPos();
        var matrices = context.matrixStack();
        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());

        PlayerEspModule playerEsp = find(PlayerEspModule.class);
        MobEspModule mobEsp = find(MobEspModule.class);
        ItemEspModule itemEsp = find(ItemEspModule.class);
        StorageEspModule storageEsp = find(StorageEspModule.class);
        ProjectileEspModule projectileEsp = find(ProjectileEspModule.class);

        if (playerEsp != null && playerEsp.enabled()) {
            for (PlayerEntity entity : mc.world.getPlayers()) {
                if (entity != mc.player) drawLiving(matrices, lines, context, entity, camera, playerEsp);
            }
        }
        if (mobEsp != null && mobEsp.enabled()) {
            double range = mobEsp.range.get();
            Box area = mc.player.getBoundingBox().expand(range);
            for (LivingEntity entity : mc.world.getEntitiesByClass(LivingEntity.class, area,
                    e -> !(e instanceof PlayerEntity) && e.isAlive())) {
                drawLiving(matrices, lines, context, entity, camera, mobEsp);
            }
        }
        if (itemEsp != null && itemEsp.enabled()) {
            double range = itemEsp.range.get();
            Box area = mc.player.getBoundingBox().expand(range);
            for (ItemEntity entity : mc.world.getEntitiesByClass(ItemEntity.class, area, Entity::isAlive)) {
                if (mc.player.squaredDistanceTo(entity) <= range * range) {
                    drawBox(matrices, lines, entity.getBoundingBox(), camera,
                            (float)(itemEsp.red.get()/255.0), (float)(itemEsp.green.get()/255.0),
                            (float)(itemEsp.blue.get()/255.0), 0.95f);
                }
            }
        }
        if (storageEsp != null && storageEsp.enabled()) {
            drawStorage(matrices, lines, camera, storageEsp, mc);
        }
        if (projectileEsp != null && projectileEsp.enabled()) {
            double range = projectileEsp.range.get();
            Box area = mc.player.getBoundingBox().expand(range);
            for (ProjectileEntity entity : mc.world.getEntitiesByClass(ProjectileEntity.class, area, Entity::isAlive)) {
                if (mc.player.squaredDistanceTo(entity) <= range * range) {
                    drawBox(matrices, lines, entity.getBoundingBox(), camera,
                            projectileEsp.r(), projectileEsp.g(), projectileEsp.b(), 0.95f);
                }
            }
        }
    }

    private static void drawLiving(net.minecraft.client.util.math.MatrixStack matrices, VertexConsumer lines,
                                   WorldRenderContext context, LivingEntity entity, Vec3d camera, EntityEspModule module) {
        MinecraftClient mc = MinecraftClient.getInstance();
        double range = module.range.get();
        if (mc.player.squaredDistanceTo(entity) > range * range || !entity.isAlive()) return;
        drawBox(matrices, lines, entity.getBoundingBox(), camera, module.r(), module.g(), module.b(), 0.95f);
        drawLabel(matrices, context, entity, entity.getName().getString(), module, camera);
        if (module.health.get()) {
            float ratio = Math.max(0.0f, Math.min(1.0f, entity.getHealth() / Math.max(1.0f, entity.getMaxHealth())));
            double barWidth = 0.72 * ratio;
            double y = entity.getBoundingBox().maxY + 0.18;
            Box healthBar = new Box(entity.getX() - 0.36, y, entity.getZ() - 0.012,
                    entity.getX() - 0.36 + barWidth, y + 0.035, entity.getZ() + 0.012);
            drawBox(matrices, lines, healthBar, camera, 1.0f - ratio, ratio, 0.12f, 1.0f);
        }
    }

    private static void drawLabel(net.minecraft.client.util.math.MatrixStack matrices, WorldRenderContext context,
                                  LivingEntity entity, String name, EntityEspModule module, Vec3d camera) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!module.distance.get() && !module.health.get()) return;
        StringBuilder label = new StringBuilder(name);
        if (module.health.get()) {
            label.append(" \\u00a7c").append(String.format(java.util.Locale.ROOT, "%.1f", entity.getHealth()));
        }
        if (module.distance.get()) {
            label.append(" \\u00a77").append(String.format(java.util.Locale.ROOT, "%.1f",
                    Math.sqrt(mc.player.squaredDistanceTo(entity)))).append("m");
        }
        matrices.push();
        Vec3d pos = entity.getLerpedPos(mc.getRenderTickCounter().getTickDelta(true))
                .add(0, entity.getHeight() + 0.35, 0).subtract(camera);
        matrices.translate(pos.x, pos.y, pos.z);
        matrices.multiply(context.camera().getRotation());
        matrices.scale(-0.025f, -0.025f, 0.025f);
        float width = mc.textRenderer.getWidth(label.toString());
        mc.textRenderer.draw(label.toString(), -width / 2.0f, 0, 0xFFFFFFFF, true,
                matrices.peek().getPositionMatrix(), context.consumers(),
                net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL, 0x66000000, 0xF000F0);
        matrices.pop();
    }

    private static void drawBox(net.minecraft.client.util.math.MatrixStack matrices, VertexConsumer lines,
                                Box box, Vec3d camera, float r, float g, float b, float a) {
        Box relative = box.offset(-camera.x, -camera.y, -camera.z);
        VertexRendering.drawBox(matrices, lines, relative, r, g, b, a);
    }

    private static void drawStorage(net.minecraft.client.util.math.MatrixStack matrices, VertexConsumer lines,
                                   Vec3d camera, StorageEspModule module, MinecraftClient mc) {
        int radius = (int)Math.ceil(module.range.get());
        BlockPos center = mc.player.getBlockPos();
        int minY = Math.max(mc.world.getBottomY(), center.getY() - radius);
        int maxY = Math.min(mc.world.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, center.getX(), center.getZ()), center.getY() + radius);
        for (int x = center.getX() - radius; x <= center.getX() + radius; x++) {
            for (int z = center.getZ() - radius; z <= center.getZ() + radius; z++) {
                if (!mc.world.isChunkLoaded(x >> 4, z >> 4)) continue;
                for (int y = minY; y <= maxY; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (mc.player.squaredDistanceTo(Vec3d.ofCenter(pos)) > module.range.get() * module.range.get()) continue;
                    BlockState state = mc.world.getBlockState(pos);
                    if (isStorage(state)) {
                        drawBox(matrices, lines, new Box(pos).expand(0.002), camera,
                                (float)(module.red.get()/255.0), (float)(module.green.get()/255.0),
                                (float)(module.blue.get()/255.0), 0.95f);
                    }
                }
            }
        }
    }

    private static boolean isStorage(BlockState state) {
        return state.isOf(Blocks.CHEST) || state.isOf(Blocks.TRAPPED_CHEST)
                || state.isOf(Blocks.ENDER_CHEST) || state.isOf(Blocks.BARREL)
                || state.getBlock() instanceof net.minecraft.block.ShulkerBoxBlock;
    }

    private static <T> T find(Class<T> type) {
        return NovaClient.MODULES.all().stream().filter(type::isInstance).map(type::cast).findFirst().orElse(null);
    }
}

