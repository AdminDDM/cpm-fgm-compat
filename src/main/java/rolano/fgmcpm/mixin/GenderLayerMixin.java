package rolano.fgmcpm.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.wildfire.client.render.BreastModel;
import com.wildfire.client.render.GenderLayer;
import com.wildfire.client.render.WildfireModelRenderer.ModelBox;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import rolano.fgmcpm.client.PixelBreast;
import rolano.fgmcpm.client.TextureSize;

@Mixin(GenderLayer.class)
abstract class GenderLayerMixin {
    @WrapOperation(method = "renderBreast", at = @At(value = "NEW", target = "(Lcom/wildfire/client/render/WildfireModelRenderer$ModelBox;)Lcom/wildfire/client/render/BreastModel;"), require = 2)
    private BreastModel fgmcpm$preservePixels(ModelBox box, Operation<BreastModel> original, @Local RenderType type) {
        var setup = ((RenderTypeAccess) type).fgmcpm$state();
        var binding = ((RenderSetupAccess) (Object) setup).fgmcpm$textures().get("Sampler0");
        var result = original.call(box);
        if (binding instanceof TextureBindingAccess slot && slot.fgmcpm$location().getNamespace().equals("cpm")) {
            long size = TextureSize.of(slot.fgmcpm$location());
            int width = (int) (size >>> 32);
            int height = (int) size;
            if (width > 0 && height > 0 && (width != 64 || height != 64)) {
                ((PixelBreast) result).fgmcpm$dimensions(width, height);
            }
        }
        return result;
    }
}
