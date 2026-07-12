package net.mcreator.yu.mixin;


//import codechicken.lib.CodeChickenLib;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mcreator.yu.client.client.model.CosmicBakeModel;
import net.mcreator.yu.client.compat.oculus.ItemRenderCompatibilityContext;
import net.mcreator.yu.client.compat.oculus.itemoutline.ItemOutlineDispatcher;
import net.mcreator.yu.client.compat.oculus.itemoutline.ItemOutlinePostProcessor;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemRenderer.class)
public abstract class ItemRenderMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void onRenderItem(ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack mStack, MultiBufferSource buffers, int packedLight, int packedOverlay, BakedModel modelIn, CallbackInfo ci) {
        if (modelIn instanceof CosmicBakeModel iItemRenderer) {
            ItemRenderCompatibilityContext.beginItemRender(context);
            try {
            // 使用包装的原始模型渲染遮罩（CosmicBakeModel的自定义渲染管线无法被renderModelLists正确处理）


            ci.cancel();
            mStack.pushPose();
            
            ItemOutlineDispatcher.renderIfNeeded((ItemRenderer) (Object) this, stack, context, mStack, modelIn);
            
            final CosmicBakeModel renderer = (CosmicBakeModel) ForgeHooksClient.handleCameraTransforms(mStack, iItemRenderer, context, leftHand);
            mStack.translate(-0.5D, -0.5D, -0.5D);
            renderer.renderItem(stack, context, mStack, buffers, packedLight, packedOverlay);
            //
            //mStack.translate(255F,0F,0F);
            //mStack.scale(255F,0F,0F);
            //
            mStack.popPose();

            // 描边合成：在自定义渲染完成后合成描边效果
            if (!ItemOutlinePostProcessor.shouldDeferComposite(context)) {
                ItemOutlinePostProcessor.compositeItemMaskIfActive(context);
            }
            } finally {
                ItemRenderCompatibilityContext.endItemRender();
            }
        }
    }
}
