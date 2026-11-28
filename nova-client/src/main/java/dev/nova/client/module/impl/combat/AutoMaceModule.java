package dev.nova.client.module.impl.combat;
import dev.nova.client.module.Category; import dev.nova.client.module.Module; import net.minecraft.client.MinecraftClient; import net.minecraft.item.Items; import org.lwjgl.glfw.GLFW;
/** Selects a mace while falling, readying the player's own mace attack. */
public final class AutoMaceModule extends Module {
 public AutoMaceModule(){super("Auto Mace","Selects a mace while airborne and falling.",Category.COMBAT,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.currentScreen!=null||c.player.isOnGround()||c.player.getVelocity().y>=-0.08)return;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.MACE)){c.player.getInventory().selectedSlot=i;return;}}
}