package coffee.axle.suim.feature.world;

import coffee.axle.suim.feature.Feature;
import coffee.axle.suim.property.Setting;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import static coffee.axle.suim.ProjectSUIM.mc;

public class FastPlaceExtras extends Feature {

    @Setting(after = "place-fix") private boolean skipObsidian = true;
    @Setting(after = "skip-obsidian") private boolean skipEndstone = false;
    @Setting(after = "skip-endstone") private boolean skipWood = false;
    @Setting(after = "skip-wood") private boolean skipPumpkins = false;
    @Setting(after = "skip-pumpkins") private boolean skipGlass = false;
    @Setting(after = "skip-glass") private boolean skipClay = false;
    @Setting(after = "skip-clay") private boolean skipInteractable = false;

    private static FastPlaceExtras instance;

    public FastPlaceExtras() {
        super("FastPlace:Extras");
        instance = this;
    }

    @Override
    protected String targetModule() {
        return "FastPlace";
    }

    public static boolean shouldSkipFastPlace() {
        try {
            FastPlaceExtras f = instance;
            if (f == null || !f.isEnabled()) {
                return false;
            }

            if (mc.thePlayer == null || mc.theWorld == null) {
                return false;
            }

            ItemStack heldItem = mc.thePlayer.getHeldItem();

            if (heldItem != null && heldItem.getItem() instanceof ItemBlock
                    && f.skipsBlock(((ItemBlock) heldItem.getItem()).getBlock())) {
                return true;
            }

            if (f.skipInteractable && mc.objectMouseOver != null) {
                if (mc.objectMouseOver.typeOfHit == net.minecraft.util.MovingObjectPosition.MovingObjectType.BLOCK) {
                    net.minecraft.util.BlockPos pos = mc.objectMouseOver.getBlockPos();
                    Block block = mc.theWorld.getBlockState(pos).getBlock();

                    if (isInteractable(block)) {
                        return true;
                    }
                }
            }

            return false;

        } catch (Exception e) {
            return false;
        }
    }

    public boolean skipsBlock(Block block) {
        if (skipObsidian && block == Blocks.obsidian) return true;
        if (skipEndstone && block == Blocks.end_stone) return true;
        if (skipWood && (block == Blocks.planks || block == Blocks.log || block == Blocks.log2)) return true;
        if (skipPumpkins && (block == Blocks.pumpkin || block == Blocks.lit_pumpkin)) return true;
        if (skipGlass && (block == Blocks.glass || block == Blocks.stained_glass)) return true;
        if (skipClay && (block == Blocks.hardened_clay || block == Blocks.stained_hardened_clay)) return true;
        return false;
    }

    private static boolean isInteractable(Block block) {
        if (block instanceof BlockContainer)
            return true;
        if (block instanceof BlockWorkbench)
            return true;
        if (block instanceof BlockAnvil)
            return true;
        if (block instanceof BlockBed)
            return true;
        if (block instanceof BlockDoor) {
            if (block.getMaterial() != Material.iron)
                return true;
        }
        if (block instanceof BlockTrapDoor)
            return true;
        if (block instanceof BlockFenceGate)
            return true;
        if (block instanceof BlockFence)
            return true;
        if (block instanceof BlockButton)
            return true;
        if (block instanceof BlockLever)
            return true;
        return false;
    }
}





