package dev.nova.client.module.impl.combat;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import org.lwjgl.glfw.GLFW;

/** Places an end crystal on a valid, clear obsidian/bedrock base under the crosshair. */
public final class AutoCrystalPlaceModule extends Module {
    private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Minimum ticks between placement attempts.", 2, 1, 10, 1));
    private int lastUse = -1000;
    public AutoCrystalPlaceModule() { super("Auto Crystal Place", "Places crystals on a valid base under your crosshair.", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN); }
    @Override public void onTick() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.world == null || c.interactionManager == null || c.currentScreen != null
                || !(c.crosshairTarget instanceof BlockHitResult hit) || c.player.age - lastUse < delay.get()) return;
        if (!c.player.getMainHandStack().isOf(Items.END_CRYSTAL)) return;
        BlockPos base = hit.getBlockPos();
        if (!c.world.getBlockState(base).isOf(Blocks.OBSIDIAN) && !c.world.getBlockState(base).isOf(Blocks.BEDROCK)) return;
        BlockPos air = base.up();
        if (!c.world.getBlockState(air).isAir() || !c.world.getBlockState(air.up()).isAir()) return;
        Box space = new Box(air);
        if (!c.world.getOtherEntities(c.player, space).isEmpty()) return;
        c.interactionManager.interactBlock(c.player, Hand.MAIN_HAND, hit);
        c.player.swingHand(Hand.MAIN_HAND);
        lastUse = c.player.age;
    }
}