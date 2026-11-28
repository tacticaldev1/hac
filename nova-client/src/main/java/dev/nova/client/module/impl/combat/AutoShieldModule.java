package dev.nova.client.module.impl.combat;
import dev.nova.client.module.Category; import dev.nova.client.module.Module; import net.minecraft.client.MinecraftClient; import net.minecraft.entity.LivingEntity; import net.minecraft.item.Items; import net.minecraft.util.Hand; import net.minecraft.util.hit.EntityHitResult; import org.lwjgl.glfw.GLFW;
/** Raises a shield while a visible living target is under the crosshair. */
public final class AutoShieldModule extends Module {
 private boolean pressed;
 public AutoShieldModule(){super("Auto Shield","Raises a hotbar shield while aiming at a living target.",Category.COMBAT,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.currentScreen!=null||c.interactionManager==null)return;boolean target=c.crosshairTarget instanceof EntityHitResult h&&h.getEntity() instanceof LivingEntity e&&e!=c.player&&e.isAlive();if(!target){release(c);return;}if(c.player.getOffHandStack().isOf(Items.SHIELD)){c.options.useKey.setPressed(true);pressed=true;return;}for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.SHIELD)){c.player.getInventory().selectedSlot=i;c.options.useKey.setPressed(true);pressed=true;return;}release(c);}
 private void release(MinecraftClient c){if(pressed){c.options.useKey.setPressed(false);pressed=false;}}
 @Override public void onDisable(){MinecraftClient c=MinecraftClient.getInstance();if(c!=null)release(c);}
}