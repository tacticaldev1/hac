package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category;import dev.nova.client.module.Module;import net.minecraft.client.MinecraftClient;import net.minecraft.item.BlockItem;import net.minecraft.util.hit.BlockHitResult;import org.lwjgl.glfw.GLFW;
/** Selects the first placeable block from the hotbar when aiming at a block face. */
public final class AutoBlockSelectModule extends Module{
 public AutoBlockSelectModule(){super("Auto Block Select","Selects a block item when aiming at a block face.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.currentScreen!=null||!(c.crosshairTarget instanceof BlockHitResult))return;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).getItem() instanceof BlockItem){c.player.getInventory().selectedSlot=i;return;}}
}