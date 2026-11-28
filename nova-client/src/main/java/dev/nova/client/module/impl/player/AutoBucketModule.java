package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category;import dev.nova.client.module.Module;import net.minecraft.client.MinecraftClient;import net.minecraft.item.Items;import org.lwjgl.glfw.GLFW;
/** Selects a water bucket during a fast fall; does not place it automatically. */
public final class AutoBucketModule extends Module{
 public AutoBucketModule(){super("Auto Bucket","Selects a water bucket when falling quickly.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.currentScreen!=null||c.player.isOnGround()||c.player.getVelocity().y>-0.65)return;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.WATER_BUCKET)){c.player.getInventory().selectedSlot=i;return;}}
}