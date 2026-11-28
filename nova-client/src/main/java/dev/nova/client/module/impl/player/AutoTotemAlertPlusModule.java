package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category;import dev.nova.client.module.Module;import net.minecraft.client.MinecraftClient;import net.minecraft.item.Items;import net.minecraft.text.Text;import org.lwjgl.glfw.GLFW;
/** Sends a one-time actionbar warning when the offhand totem is missing or consumed. */
public final class AutoTotemAlertPlusModule extends Module{
 private boolean warned;
 public AutoTotemAlertPlusModule(){super("Totem Status","Displays an actionbar warning when your offhand totem is missing.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null)return;boolean missing=!c.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);if(missing&&!warned){c.player.sendMessage(Text.literal("§dNOVA §7OFFHAND TOTEM MISSING"),true);warned=true;}else if(!missing)warned=false;}
}