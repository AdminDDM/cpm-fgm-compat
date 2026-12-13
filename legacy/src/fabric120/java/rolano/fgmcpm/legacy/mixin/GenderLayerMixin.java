package rolano.fgmcpm.legacy.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import rolano.fgmcpm.legacy.LegacyPixelConsumer;

@Mixin(targets = "com.wildfire.render.GenderLayer")
abstract class GenderLayerMixin {
    @Redirect(method = "renderBreast", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private VertexConsumer fgmcpm$preservePixels(MultiBufferSource buffers, RenderType type, AbstractClientPlayer player,
                                                  ItemStack armor, PoseStack stack, MultiBufferSource source,
                                                  RenderType skinType, int light, int overlay, float alpha, boolean left) {
        var original = buffers.getBuffer(type);
        var minecraft = Minecraft.getInstance();
        var id = minecraft.getEntityRenderDispatcher().getRenderer(player).getTextureLocation(player);
        if (!id.getNamespace().equals("cpm")
                && !(id.getNamespace().equals("minecraft") && id.getPath().startsWith("dynamic/cpm_"))) return original;
        var texture = minecraft.getTextureManager().getTexture(id);
        if (!(texture instanceof DynamicTexture dynamic)) return original;
        var pixels = dynamic.getPixels();
        if (pixels == null || pixels.getWidth() == 64 && pixels.getHeight() == 64) return original;
        return new LegacyPixelConsumer(original, pixels.getWidth(), pixels.getHeight());
    }
}
