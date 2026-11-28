package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category;import dev.nova.client.module.Module;import net.minecraft.client.MinecraftClient;import net.minecraft.item.Items;import net.minecraft.util.hit.BlockHitResult;import org.lwjgl.glfw.GLFW;
/** Selects shears when aiming at a block, leaving the interaction to the player. */
public final class AutoShearsModule extends Module{
 public AutoShearsModule(){super("Auto Shears","Selects shears when aiming at a block.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.currentScreen!=null||!(c.crosshairTarget instanceof BlockHitResult))return;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.SHEARS)){c.player.getInventory().selectedSlot=i;return;}}
}