package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category;import dev.nova.client.module.Module;import net.minecraft.client.MinecraftClient;import net.minecraft.item.PickaxeItem;import net.minecraft.util.hit.BlockHitResult;import org.lwjgl.glfw.GLFW;
/** Selects the first hotbar pickaxe while the crosshair points at a block. */
public final class AutoPickaxeModule extends Module{
 public AutoPickaxeModule(){super("Auto Pickaxe","Selects a pickaxe when aiming at a block.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.currentScreen!=null||!(c.crosshairTarget instanceof BlockHitResult))return;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).getItem() instanceof PickaxeItem){c.player.getInventory().selectedSlot=i;return;}}
}