package dev.nova.client.module.impl.combat;
import dev.nova.client.module.Category; import dev.nova.client.module.Module; import net.minecraft.client.MinecraftClient; import net.minecraft.item.Items; import org.lwjgl.glfw.GLFW;
/** Selects a trident when swimming or submerged. */
public final class AutoTridentModule extends Module {
 public AutoTridentModule(){super("Auto Trident","Selects a trident while swimming or underwater.",Category.COMBAT,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.currentScreen!=null||(!c.player.isTouchingWater()&&!c.player.isSubmergedInWater()))return;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.TRIDENT)){c.player.getInventory().selectedSlot=i;return;}}
}