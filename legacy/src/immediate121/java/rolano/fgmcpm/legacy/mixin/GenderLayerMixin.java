package rolano.fgmcpm.legacy.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import rolano.fgmcpm.legacy.ImmediatePixelConsumer;
import rolano.fgmcpm.legacy.RenderTexture;

@Mixin(targets = "com.wildfire.render.GenderLayer")
abstract class GenderLayerMixin {
    @Redirect(method = "renderBreast", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private VertexConsumer fgmcpm$preservePixels(MultiBufferSource buffers, RenderType type) {
        var original = buffers.getBuffer(type);
        var id = RenderTexture.of(type);
        if (id == null || !(id.getNamespace().equals("cpm")
                || id.getNamespace().equals("minecraft") && id.getPath().startsWith("dynamic/cpm_"))) return original;
        var texture = Minecraft.getInstance().getTextureManager().getTexture(id);
        if (!(texture instanceof DynamicTexture dynamic)) return original;
        var pixels = dynamic.getPixels();
        if (pixels == null || pixels.getWidth() == 64 && pixels.getHeight() == 64) return original;
        return new ImmediatePixelConsumer(original, pixels.getWidth(), pixels.getHeight());
    }
}
