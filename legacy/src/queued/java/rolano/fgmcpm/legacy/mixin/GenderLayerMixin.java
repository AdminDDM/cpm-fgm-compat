package rolano.fgmcpm.legacy.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import rolano.fgmcpm.legacy.QueuedPixelConsumer;

@Mixin(targets = "com.wildfire.render.GenderLayer")
abstract class GenderLayerMixin {
    @Redirect(method = "renderBreast", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitCustomGeometry(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V"), require = 2)
    private void fgmcpm$preservePixels(SubmitNodeCollector queue, PoseStack stack, RenderType type,
                                       SubmitNodeCollector.CustomGeometryRenderer geometry) {
        var state = ((RenderTypeAccess) type).fgmcpm$state();
        var binding = ((RenderSetupAccess) (Object) state).fgmcpm$textures().get("Sampler0");
        if (binding instanceof TextureBindingAccess slot && slot.fgmcpm$location().getNamespace().equals("cpm")) {
            var texture = Minecraft.getInstance().getTextureManager().getTexture(slot.fgmcpm$location());
            if (texture instanceof DynamicTexture dynamic) {
                var pixels = dynamic.getPixels();
                if (pixels != null) {
                    int width = pixels.getWidth(), height = pixels.getHeight();
                    if (width != 64 || height != 64) {
                        queue.submitCustomGeometry(stack, type, (pose, consumer) ->
                                geometry.render(pose, new QueuedPixelConsumer(consumer, width, height)));
                        return;
                    }
                }
            }
        }
        queue.submitCustomGeometry(stack, type, geometry);
    }
}
