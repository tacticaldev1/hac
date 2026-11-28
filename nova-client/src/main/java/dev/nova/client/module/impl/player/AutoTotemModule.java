package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category;import dev.nova.client.module.Module;import net.minecraft.client.MinecraftClient;import net.minecraft.item.Items;import net.minecraft.screen.slot.SlotActionType;import org.lwjgl.glfw.GLFW;
/** Moves a totem from the inventory into the offhand using the normal inventory swap action. */
public final class AutoTotemModule extends Module{
 public AutoTotemModule(){super("Auto Totem","Swaps a totem into the offhand when one is available.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.interactionManager==null||c.currentScreen!=null||c.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING))return;
 for(int i=0;i<36;i++)if(c.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)){int slot=i<9?36+i:i;c.interactionManager.clickSlot(c.player.playerScreenHandler.syncId,slot,40,SlotActionType.SWAP,c.player);return;}}
}