package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.lwjgl.glfw.GLFW;
/** Adds glowstone to a targeted respawn anchor only while it has fewer than four charges. */
public final class AutoAnchorChargeModule extends Module {
 private int lastUse=-1000;
 public AutoAnchorChargeModule(){super("Auto Anchor Charge","Uses glowstone on a targeted respawn anchor while it has charge capacity.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.world==null||c.interactionManager==null||c.currentScreen!=null||!(c.crosshairTarget instanceof BlockHitResult hit)||c.player.age-lastUse<4)return;
 var state=c.world.getBlockState(hit.getBlockPos());if(!state.isOf(Blocks.RESPAWN_ANCHOR)||state.get(RespawnAnchorBlock.CHARGES)>=4||!c.player.getMainHandStack().isOf(Items.GLOWSTONE))return;
 c.interactionManager.interactBlock(c.player,Hand.MAIN_HAND,hit);c.player.swingHand(Hand.MAIN_HAND);lastUse=c.player.age;
 }
}