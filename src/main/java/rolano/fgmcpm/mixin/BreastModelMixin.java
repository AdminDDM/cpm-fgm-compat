package rolano.fgmcpm.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wildfire.client.render.BreastModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import rolano.fgmcpm.client.PixelBreast;

@Mixin(BreastModel.class)
abstract class BreastModelMixin implements PixelBreast {
    @Unique private int fgmcpm$width = 64;
    @Unique private int fgmcpm$height = 64;

    @Override
    public void fgmcpm$dimensions(int width, int height) {
        fgmcpm$width = width;
        fgmcpm$height = height;
    }

    @ModifyVariable(method = "renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V", at = @At("HEAD"), argsOnly = true)
    private VertexConsumer fgmcpm$mapUv(VertexConsumer consumer) {
        return fgmcpm$width == 64 && fgmcpm$height == 64 ?
                consumer : PixelBreast.remap(consumer, fgmcpm$width, fgmcpm$height);
    }
}
