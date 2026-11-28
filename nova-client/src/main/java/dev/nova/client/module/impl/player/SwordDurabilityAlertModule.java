package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category;import dev.nova.client.module.Module;import dev.nova.client.setting.NumberSetting;import net.minecraft.client.MinecraftClient;import net.minecraft.item.SwordItem;import net.minecraft.text.Text;import org.lwjgl.glfw.GLFW;
public final class SwordDurabilityAlertModule extends Module {
 private final NumberSetting threshold=addSetting(new NumberSetting("Threshold","Remaining durability percentage.",15,1,100,1));private boolean warned;
 public SwordDurabilityAlertModule(){super("Sword Durability Alert","Warns when the held sword is nearly broken.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null){warned=false;return;}var s=c.player.getMainHandStack();boolean low=s.getItem() instanceof SwordItem&&s.isDamageable()&&100.0*(s.getMaxDamage()-s.getDamage())/s.getMaxDamage()<=threshold.get();if(low&&!warned)c.player.sendMessage(Text.literal("§dNOVA §7Held sword durability is low."),true);warned=low;}
 @Override public void onDisable(){warned=false;}
}