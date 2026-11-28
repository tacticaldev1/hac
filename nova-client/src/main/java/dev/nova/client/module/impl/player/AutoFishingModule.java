package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category;import dev.nova.client.module.Module;import net.minecraft.client.MinecraftClient;import net.minecraft.entity.projectile.FishingBobberEntity;import org.lwjgl.glfw.GLFW;
/** Reels in when the fishing bobber reports a caught fish; casting remains manual. */
public final class AutoFishingModule extends Module{
 public AutoFishingModule(){super("Auto Fishing","Reels in when your fishing bobber catches something.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.interactionManager==null||c.currentScreen!=null)return;FishingBobberEntity bobber=c.player.fishHook;if(bobber!=null&&bobber.getHookedEntity()!=null){c.interactionManager.interactItem(c.player,net.minecraft.util.Hand.MAIN_HAND);c.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);}}
}