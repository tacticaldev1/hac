package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.lwjgl.glfw.GLFW;
/** Attempts a water-bucket clutch on the block currently under the crosshair during a fast fall. */
public final class AutoMlgWaterModule extends Module {
 private final NumberSetting fallSpeed=addSetting(new NumberSetting("Fall Speed","Minimum downward speed before attempting a clutch.",0.75,0.4,1.5,0.05));
 private int cooldown;
 public AutoMlgWaterModule(){super("Auto MLG Water","Places water on the targeted block during a fast fall when a bucket is available.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.world==null||c.interactionManager==null||c.currentScreen!=null)return;if(cooldown>0){cooldown--;return;}if(c.player.isOnGround()||c.player.getVelocity().y>-fallSpeed.get()||!(c.crosshairTarget instanceof BlockHitResult hit))return;
 int slot=-1;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.WATER_BUCKET)){slot=i;break;}if(slot<0)return;
 int old=c.player.getInventory().selectedSlot;c.player.getInventory().selectedSlot=slot;c.interactionManager.interactBlock(c.player,Hand.MAIN_HAND,hit);c.player.swingHand(Hand.MAIN_HAND);c.player.getInventory().selectedSlot=old;cooldown=12;
 }
 @Override public void onDisable(){cooldown=0;}
}