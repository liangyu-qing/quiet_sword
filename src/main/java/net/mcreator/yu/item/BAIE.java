
package net.mcreator.yu.item;

import net.mcreator.yu.api.duck.IGlintColorProvider;
import net.mcreator.yu.api.duck.IItemOutlineItem;
import net.mcreator.yu.client.compat.oculus.itemoutline.ItemOutlineData;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.ResourceLocation;

public class BAIE extends RecordItem implements IItemOutlineItem, IGlintColorProvider {
    public BAIE() {
        super(0, () -> ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("yu:hie")), new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.COMMON), 2000);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack itemstack) {
        return UseAnim.BOW;
    }

    @Override
    public float getDestroySpeed(ItemStack par1ItemStack, BlockState par2Block) {
        return 0f;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean isFoil(ItemStack itemstack) {
        return true;
    }
    @Override
    public int getGlintColor(ItemStack stack) {
        return 0xffb755ff;
    }
    @Override
    public @org.jetbrains.annotations.Nullable ItemOutlineData getItemOutline(ItemStack stack, ItemDisplayContext context) {
        return switch (context) {
            case GUI -> new ItemOutlineData(0xffb755ff, 3);
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> new ItemOutlineData(0xffb755ff, 6);
            default -> new ItemOutlineData(0xffb755ff, 4);
        };
    }
}
