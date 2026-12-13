package rolano.fgmcpm.legacy.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rolano.fgmcpm.legacy.ImmediatePixelConsumer;

@Mixin(targets = "com.wildfire.render.GenderLayer")
abstract class GenderLayerMixin {
    @Inject(method = "getBreastTexture", at = @At("RETURN"), cancellable = true)
    private void fgmcpm$useModelSkin(LivingEntity entity, CallbackInfoReturnable<ResourceLocation> result) {
        if (result.getReturnValue() == null) return;
        var id = fgmcpm$cpmSkin(entity);
        if (id != null) result.setReturnValue(id);
    }

    @Redirect(method = "renderBreast", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private VertexConsumer fgmcpm$preservePixels(MultiBufferSource buffers, RenderType type, LivingEntity entity,
                                                  ItemStack armor, PoseStack stack, MultiBufferSource source,
                                                  RenderType skinType, int light, int overlay, float alpha,
                                                  boolean left, boolean uniboob) {
        var original = buffers.getBuffer(type);
        var id = fgmcpm$cpmSkin(entity);
        if (id == null) return original;
        var texture = Minecraft.getInstance().getTextureManager().getTexture(id);
        if (!(texture instanceof DynamicTexture dynamic)) return original;
        var pixels = dynamic.getPixels();
        if (pixels == null || pixels.getWidth() == 64 && pixels.getHeight() == 64) return original;
        return new ImmediatePixelConsumer(original, pixels.getWidth(), pixels.getHeight());
    }

    @Unique
    private static ResourceLocation fgmcpm$cpmSkin(LivingEntity entity) {
        if (!(entity instanceof AbstractClientPlayer player)) return null;
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        var id = renderer.getTextureLocation(player);
        if (id.getNamespace().equals("cpm")
                || id.getNamespace().equals("minecraft") && id.getPath().startsWith("dynamic/cpm_")) {
            return id;
        }
        return null;
    }
}
