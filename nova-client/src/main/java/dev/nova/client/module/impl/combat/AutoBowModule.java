package dev.nova.client.module.impl.combat;
import dev.nova.client.module.Category; import dev.nova.client.module.Module; import net.minecraft.client.MinecraftClient; import net.minecraft.item.Items; import net.minecraft.util.hit.EntityHitResult; import org.lwjgl.glfw.GLFW;
/** Selects a bow when a living entity is under the crosshair. */
public final class AutoBowModule extends Module {
 public AutoBowModule(){super("Auto Bow","Selects a bow when aiming at a living target.",Category.COMBAT,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.currentScreen!=null||!(c.crosshairTarget instanceof EntityHitResult h)||!h.getEntity().isAlive())return;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.BOW)){c.player.getInventory().selectedSlot=i;return;}}
}