package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category;import dev.nova.client.module.Module;import net.minecraft.client.MinecraftClient;import net.minecraft.item.Items;import net.minecraft.util.hit.EntityHitResult;import org.lwjgl.glfw.GLFW;
/** Selects a lava bucket when aiming at a living entity; placement remains manual. */
public final class AutoLavaSelectModule extends Module{
 public AutoLavaSelectModule(){super("Auto Lava Select","Selects a lava bucket while aiming at a living entity.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.currentScreen!=null||!(c.crosshairTarget instanceof EntityHitResult h)||!h.getEntity().isAlive())return;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.LAVA_BUCKET)){c.player.getInventory().selectedSlot=i;return;}}
}