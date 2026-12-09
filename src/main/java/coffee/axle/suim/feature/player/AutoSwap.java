package coffee.axle.suim.feature.player;

import coffee.axle.suim.feature.Feature;
import coffee.axle.suim.feature.GuiCategory;
import coffee.axle.suim.property.Setting;
import coffee.axle.suim.util.Utils;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import static coffee.axle.suim.ProjectSUIM.mc;

/**
 * Swaps to another block stack once the one you are placing with runs low.
 */
public class AutoSwap extends Feature {

    @Setting(min = 1, max = 64) private int swapAt = 1;
    @Setting(after = "swap-at") private boolean skipEndstone = false;
    @Setting(after = "skip-endstone") private boolean skipWood = false;
    @Setting(after = "skip-wood") private boolean skipPumpkins = true;
    @Setting(after = "skip-pumpkins") private boolean skipGlass = false;
    @Setting(after = "skip-glass") private boolean skipClay = false;
    @Setting private boolean lookingDown = false;
    @Setting private boolean movingBackwards = false;

    private boolean lastHeldBlocks;
    private int lastSlot = -1;

    public AutoSwap() {
        super("AutoSwap", GuiCategory.PLAYER);
    }

    @Override
    protected void onEnable() {
        reset();
    }

    @Override
    protected void onDisable() {
        reset();
    }

    private void reset() {
        lastHeldBlocks = false;
        lastSlot = -1;
    }


    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.START) return;

        if (!isEnabled() || !Utils.nullCheck()
                || mc.currentScreen != null) {
            reset();
            return;
        }

        int slot = mc.thePlayer.inventory.currentItem;
        ItemStack held = mc.thePlayer.getHeldItem();
        boolean blocks = isFullBlock(held);

        if (slot == lastSlot && lastHeldBlocks
                && mc.gameSettings.keyBindUseItem.isKeyDown()
                && (!blocks || held.stackSize <= swapAt)
                && conditionsMet()) {
            swapToBest();
            blocks = isFullBlock(mc.thePlayer.getHeldItem());
        }

        lastSlot = mc.thePlayer.inventory.currentItem;
        lastHeldBlocks = blocks;
    }

    private boolean conditionsMet() {
        if (lookingDown
                && mc.thePlayer.rotationPitch < 70.0f) {
            return false;
        }
        return !movingBackwards
                || mc.gameSettings.keyBindBack.isKeyDown();
    }

    private void swapToBest() {
        int current = mc.thePlayer.inventory.currentItem;
        int best = -1;
        int bestCount = 1;

        for (int i = 0; i < 9; i++) {
            if (i == current) continue;
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(i);
            if (!isFullBlock(stack) || stack.stackSize <= bestCount) continue;
            if (isSkipped(((ItemBlock) stack.getItem()).getBlock())) continue;
            best = i;
            bestCount = stack.stackSize;
        }

        if (best != -1) {
            mc.thePlayer.inventory.currentItem = best;
        }
    }

    private boolean isSkipped(Block block) {
        // idk this might be #wise
        if (block == Blocks.obsidian) return true;
        if (skipEndstone && block == Blocks.end_stone) return true;
        if (skipWood && (block == Blocks.planks || block == Blocks.log || block == Blocks.log2)) return true;
        // GOD I FUCKING HATE HYPIXEL HALLOWEEN GENUINELY PMO
        if (skipPumpkins && (block == Blocks.pumpkin || block == Blocks.lit_pumpkin)) return true;
        if (skipGlass && (block == Blocks.glass || block == Blocks.stained_glass)) return true;
        return skipClay && (block == Blocks.hardened_clay || block == Blocks.stained_hardened_clay);
    }

    private static boolean isFullBlock(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemBlock)) return false;
        Block block = ((ItemBlock) stack.getItem()).getBlock();
        return block != null && block.isFullBlock();
    }
}