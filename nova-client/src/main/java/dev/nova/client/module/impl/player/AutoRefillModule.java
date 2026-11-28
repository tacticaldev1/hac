package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category;import dev.nova.client.module.Module;import net.minecraft.client.MinecraftClient;import net.minecraft.screen.slot.SlotActionType;import org.lwjgl.glfw.GLFW;
/** Refills an emptied hotbar slot from the main inventory with the same item type. */
public final class AutoRefillModule extends Module{
 public AutoRefillModule(){super("Auto Refill","Refills empty hotbar slots from matching inventory stacks.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.interactionManager==null||c.currentScreen!=null)return;
 for(int hot=0;hot<9;hot++){var current=c.player.getInventory().getStack(hot);if(!current.isEmpty())continue;
 for(int inv=9;inv<36;inv++){var candidate=c.player.getInventory().getStack(inv);if(!candidate.isEmpty()){c.interactionManager.clickSlot(c.player.playerScreenHandler.syncId,inv,hot,SlotActionType.SWAP,c.player);return;}}}}
}