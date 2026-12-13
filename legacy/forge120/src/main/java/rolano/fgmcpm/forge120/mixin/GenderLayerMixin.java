package rolano.fgmcpm.forge120.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import rolano.fgmcpm.forge120.PixelConsumer;

@Mixin(targets = "com.wildfire.render.GenderLayer")
abstract class GenderLayerMixin {
    @Redirect(method = "render", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/AbstractClientPlayer;getSkinTextureLocation()Lnet/minecraft/resources/ResourceLocation;"))
    private ResourceLocation fgmcpm$useModelSkin(AbstractClientPlayer player) {
        var id = fgmcpm$cpmSkin(player);
        return id != null ? id : player.getSkinTextureLocation();
    }

    @Redirect(method = "renderBreast", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private VertexConsumer fgmcpm$preservePixels(MultiBufferSource buffers, RenderType type, AbstractClientPlayer player,
                                                  ItemStack armor, PoseStack stack, MultiBufferSource source,
                                                  RenderType skinType, int light, int overlay, float alpha, boolean left) {
        var original = buffers.getBuffer(type);
        var id = fgmcpm$cpmSkin(player);
        if (id == null) return original;
        var texture = Minecraft.getInstance().getTextureManager().getTexture(id);
        if (!(texture instanceof DynamicTexture dynamic)) return original;
        var pixels = dynamic.getPixels();
        if (pixels == null || pixels.getWidth() == 64 && pixels.getHeight() == 64) return original;
        return new PixelConsumer(original, pixels.getWidth(), pixels.getHeight());
    }

    @Unique
    private static ResourceLocation fgmcpm$cpmSkin(AbstractClientPlayer player) {
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        var id = renderer.getTextureLocation(player);
        if (id.getNamespace().equals("cpm")
                || id.getNamespace().equals("minecraft") && id.getPath().startsWith("dynamic/cpm_")) {
            return id;
        }
        return null;
    }
}
